// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
import React, { useState, useEffect, useRef } from 'react';
import { createRoot } from 'react-dom/client';
import { schema, statuses, total } from './schema';
import './style.css';

const label = s => ({ id: 'ID', sellerId: 'Seller', customerId: 'Customer', imageUrl: 'Image URL', totalAmount: 'Total', orderDate: 'Date' }[s] || s.replace(/([A-Z])/g, ' $1').replace(/^./, c => c.toUpperCase()));
const money = v => v == null ? '—' : '$' + Number(v).toFixed(2);
const emptyForm = r => r === 'orders' ? { items: [{ productId: '', quantity: 1 }] } : {};
const icons = { sellers: 'S', products: 'P', customers: 'C', orders: 'O' };
const badgeTone = s => ['Available', 'Active', 'Delivered'].includes(s) ? 'green' : ['Processing', 'Placed'].includes(s) ? 'amber' : s === 'Shipped' ? 'blue' : ['Cancelled', 'Out of Stock'].includes(s) ? 'red' : 'gray';

// Tab-scoped authentication for the local course demo.
const SESSION_KEY = 'comp303.marketplace.session';
function readSession() {
    try {
        const saved = JSON.parse(sessionStorage.getItem(SESSION_KEY) || 'null');
        if (saved && typeof saved.auth === 'string' && saved.auth.startsWith('Basic ') && typeof saved.user === 'string' && saved.user) return saved;
    } catch { /* Storage unavailable or invalid. */ }
    return { auth: '', user: 'admin' };
}
function clearSession() {
    try { sessionStorage.removeItem(SESSION_KEY); } catch { /* Storage unavailable. */ }
}

function App() {
    const [savedSession] = useState(readSession);
    const [auth, setAuth] = useState(savedSession.auth), [user, setUser] = useState(savedSession.user), [password, setPassword] = useState('');
    const [restoring, setRestoring] = useState(Boolean(savedSession.auth));
    const [resource, setResource] = useState('products'), [rows, setRows] = useState([]);
    const [products, setProducts] = useState([]), [sellers, setSellers] = useState([]), [customers, setCustomers] = useState([]), [orders, setOrders] = useState([]);
    const [form, setForm] = useState({}), [editing, setEditing] = useState(null), [detail, setDetail] = useState(null), [filter, setFilter] = useState({});
    const [message, setMessage] = useState(''), [loggingIn, setLoggingIn] = useState(false), [busy, setBusy] = useState(false);
    const requestId = useRef(0), sessionId = useRef(0), formRef = useRef(null);
    const admin = user === 'admin';

    const api = async (path, method = 'GET', body, credentials = auth) => {
        const res = await fetch('/api/' + path, {
            method, cache: 'no-store', headers: { Authorization: credentials, 'Content-Type': 'application/json', 'X-Requested-With': 'XMLHttpRequest' },
            ...(body === undefined ? {} : { body: JSON.stringify(body) })
        });
        if (res.status === 401) { const error = new Error('Invalid username or password.'); error.status = 401; throw error; }
        if (res.status === 403) throw new Error('Access denied. You do not have permission.');
        if (!res.ok) {
            const text = await res.text();
            let msg = text;
            try { const data = JSON.parse(text); msg = data.message || data.error || text; } catch { /* plain text */ }
            throw new Error(res.status + ': ' + msg);
        }
        return res.status === 204 ? null : res.json();
    };

    const login = async e => {
        e.preventDefault(); setMessage(''); setLoggingIn(true);
        try {
            const credentials = 'Basic ' + btoa(user + ':' + password);
            await api('products', 'GET', undefined, credentials);
            try { sessionStorage.setItem(SESSION_KEY, JSON.stringify({ auth: credentials, user })); } catch { /* Login still works without storage. */ }
            sessionId.current++; setAuth(credentials); setPassword('');
        } catch (e) { clearSession(); setAuth(''); setPassword(''); setMessage(e.message); }
        finally { setLoggingIn(false); }
    };
    const logout = () => {
        clearSession();
        sessionId.current++; requestId.current++;
        setRestoring(false);
        setAuth(''); setPassword(''); setMessage(''); setRows([]); setProducts([]); setSellers([]); setCustomers([]); setOrders([]);
        setDetail(null); setEditing(null); setFilter({}); setForm({}); setResource('products'); setBusy(false);
    };
    const load = async () => {
        const id = ++requestId.current;
        const params = new URLSearchParams(Object.entries(filter).filter(([, v]) => v));
        try {
            const [a, p, s, c, o] = await Promise.all([api(resource + '?' + params), api('products'), api('sellers'), api('customers'), api('orders')]);
            if (id !== requestId.current) return;
            setRows(a); setProducts(p); setSellers(s); setCustomers(c); setOrders(o);
        } catch (e) {
            if (id !== requestId.current) return;
            if (e.status === 401) { logout(); setMessage('Session expired. Please sign in again.'); }
            else setMessage(e.message);
        }
    };
    useEffect(() => {
        if (!restoring) return;
        let active = true;
        api('products', 'GET', undefined, auth).then(() => {
            if (active) setRestoring(false);
        }).catch(e => {
            if (!active) return;
            logout();
            setMessage(e.status === 401 ? 'Session expired. Please sign in again.' : e.message);
        });
        return () => { active = false; };
    }, [restoring, auth]);
    useEffect(() => { if (auth && !restoring) load(); return () => { requestId.current++; }; }, [auth, resource, filter, restoring]);
    const reset = () => { setEditing(null); setForm(emptyForm(resource)); };
    const selectResource = r => { setResource(r); setRows([]); setFilter({}); setEditing(null); setDetail(null); setMessage(''); setForm(emptyForm(r)); };
    const run = async fn => {
        const session = sessionId.current; setBusy(true); setMessage('');
        try { await fn(); if (session === sessionId.current) { setMessage('Success'); await load(); } }
        catch (e) { if (session === sessionId.current) { if (e.status === 401) { logout(); setMessage('Session expired. Please sign in again.'); } else setMessage(e.message); } }
        finally { if (session === sessionId.current) setBusy(false); }
    };
    const change = (name, value) => setForm(f => ({ ...f, [name]: value }));
    const itemChange = (idx, key, val) => change('items', (form.items || []).map((i, j) => j === idx ? { ...i, [key]: val } : i));
    const opts = f => f === 'sellerId' ? sellers.map(s => [s.id, s.businessName]) : f === 'customerId' ? customers.map(c => [c.id, c.firstName + ' ' + c.lastName]) : null;
    const lookup = (f, id) => opts(f)?.find(([v]) => v === id)?.[1] || id || '—';
    const startEdit = row => { setEditing(row.id); setForm({ ...row }); formRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' }); };
    const deleteRecord = row => {
        if (!window.confirm('Delete record?')) return;
        run(async () => { await api(resource + '/' + row.id, 'DELETE'); if (detail?.id === row.id) setDetail(null); if (editing === row.id) reset(); });
    };
    const saveRecord = e => {
        e.preventDefault();
        if (resource === 'orders' && !editing && !(form.items || []).length) { setMessage('Add at least one product.'); return; }
        run(async () => {
            const updated = await api(resource + (editing ? '/' + editing : ''), editing ? 'PUT' : 'POST', form);
            if (editing && detail?.id === editing) setDetail(updated || await api(resource + '/' + editing));
            reset();
        });
    };
    const updateStatus = (row, status) => run(async () => {
        const updated = await api('orders/' + row.id + '/status', 'PATCH', { status });
        if (detail?.id === row.id) setDetail(updated || await api('orders/' + row.id));
    });

    const renderValue = (key, value) => {
        if (value == null || value === '') return <span className="muted">—</span>;
        if (key === 'id') return <span className="record-id" title={value}>{value}</span>;
        if (key === 'sellerId' || key === 'customerId') return <span title={value}>{lookup(key, value)}</span>;
        if (key === 'price' || key === 'totalAmount') return <span className="money">{money(value)}</span>;
        if (key === 'status') return <span className={'status ' + badgeTone(value)}>{value}</span>;
        if (key === 'quantity' && resource === 'products') return <span className={Number(value) <= 5 ? 'stock low' : 'stock'}>{value}{Number(value) <= 5 ? ' · Low stock' : ''}</span>;
        if (key === 'items' && Array.isArray(value)) return <div className="order-items">{value.map((item, i) => <div key={i}><strong>{products.find(p => p.id === item.productId)?.productName || item.productId}</strong><small>{item.quantity} × {money(item.unitPrice)}</small></div>)}</div>;
        if (key === 'imageUrl') return <span className="image-url" title={value}>{value}</span>;
        return typeof value === 'object' ? JSON.stringify(value) : String(value);
    };
    const renderField = f => {
        if (f.type === 'items') return <fieldset key={f.name} className="items-field"><legend>Products</legend>{(form.items || []).map((item, i) => <div className="item-row" key={i}><select aria-label={'Product ' + (i + 1)} required value={item.productId} onChange={e => itemChange(i, 'productId', e.target.value)}><option value="">Choose product</option>{products.map(p => <option key={p.id} value={p.id}>{p.productName} ({money(p.price)}, stock {p.quantity})</option>)}</select><input aria-label={'Quantity ' + (i + 1)} required type="number" min="1" value={item.quantity} onChange={e => itemChange(i, 'quantity', e.target.value === '' ? '' : Number(e.target.value))} /><button type="button" className="danger" onClick={() => change('items', form.items.filter((_, j) => j !== i))}>Remove</button></div>)}<button type="button" className="secondary" onClick={() => change('items', [...(form.items || []), { productId: '', quantity: 1 }])}>+ Add item</button><p className="estimate">Estimated total: <strong>{money(total(form.items || [], products))}</strong></p></fieldset>;
        const choices = f.options?.map(v => [v, v]) || opts(f.name);
        return <label key={f.name}>{label(f.name)}{f.required && <span className="required"> *</span>}{choices ? <select required={f.required} value={form[f.name] ?? ''} onChange={e => change(f.name, e.target.value)}><option value="">Select</option>{choices.map(([v, t]) => <option key={v} value={v}>{t}</option>)}</select> : <input required={f.required} type={f.name === 'email' ? 'email' : f.type} min={f.type === 'number' ? (f.name === 'price' ? 0.01 : 0) : undefined} step={f.name === 'price' ? '0.01' : undefined} value={form[f.name] ?? ''} onChange={e => change(f.name, f.type === 'number' && e.target.value !== '' ? Number(e.target.value) : e.target.value)} />}</label>;
    };

    if (restoring) return <main className="login-page"><div className="login-card"><div className="brand-mark">M</div><h1>Marketplace management</h1><p role="status">Restoring your session...</p></div></main>;

    if (!auth) return <main className="login-page"><div className="login-card"><div className="brand-mark">M</div><p className="eyebrow">COMP303 · MARKETPLACE</p><h1>Marketplace management</h1><p className="muted">Sign in to manage your marketplace.</p><form onSubmit={login}><label>Username<input required autoComplete="username" disabled={loggingIn} value={user} onChange={e => setUser(e.target.value)} /></label><label>Password<input required autoComplete="current-password" disabled={loggingIn} type="password" value={password} onChange={e => setPassword(e.target.value)} /></label><button disabled={loggingIn}>{loggingIn ? 'Signing in...' : 'Sign in'}</button></form>{message && <p role="alert" className="notice error">{message}</p>}</div></main>;

    const counts = { sellers: sellers.length, products: products.length, customers: customers.length, orders: orders.length };
    const lowCount = products.filter(p => p.quantity <= 5).length;
    const fields = [{ name: 'id' }, ...schema[resource], ...(resource === 'orders' ? [{ name: 'totalAmount' }, { name: 'status' }, { name: 'orderDate' }] : [])];
    return <>
        <header><div className="brand"><div className="brand-mark">M</div><div><span className="eyebrow">COMP303 · ADMINISTRATION</span><h1>Marketplace management</h1></div></div><div className="account"><span>{user}</span><span className="role">{admin ? 'Administrator' : 'Read only'}</span><button className="sign-out" disabled={busy} onClick={logout}>Sign out</button></div></header>
        <nav aria-label="Management modules">{Object.keys(schema).map(r => <button key={r} disabled={busy} className={resource === r ? 'active' : ''} aria-current={resource === r ? 'page' : undefined} onClick={() => selectResource(r)}>{label(r)}</button>)}</nav>
        <main className="dashboard">
            <div className="page-heading"><div><p className="eyebrow">MANAGEMENT OVERVIEW</p><h2>{label(resource)} dashboard</h2><p className="muted">{rows.length} matching records</p></div>{admin && <button disabled={busy} onClick={() => { reset(); formRef.current?.scrollIntoView({ behavior: 'smooth' }); }}>+ Add {resource.slice(0, -1)}</button>}</div>
            <div className="stats">{Object.keys(counts).map(r => <button key={r} disabled={busy} className={'stat ' + (r === resource ? 'selected' : '')} onClick={() => selectResource(r)}><span className="stat-icon">{icons[r]}</span><span><span className="stat-label">{label(r)}</span><strong>{counts[r]}</strong></span></button>)}</div>
            {lowCount > 0 && <div className="notice inventory">Low stock: {lowCount} product{lowCount === 1 ? '' : 's'} with 5 or fewer units.</div>}
            {message && <p role="status" className={'notice ' + (message === 'Success' ? 'success' : 'error')}>{message}</p>}
            {resource === 'products' && <section className="panel filters"><h3>Search products</h3><div className="filter-fields">{['name', 'category', 'sellerId'].map(k => <label key={k}>{k === 'sellerId' ? 'Seller ID' : label(k)}<input placeholder={'Filter by ' + (k === 'sellerId' ? 'seller ID' : k)} disabled={busy} value={filter[k] || ''} onChange={e => setFilter({ ...filter, [k]: e.target.value })} /></label>)}<button className="secondary" disabled={busy} onClick={() => setFilter({})}>Clear filters</button></div></section>}
            {resource === 'orders' && <section className="panel filters"><h3>Customer history</h3><label>Customer<select disabled={busy} value={filter.customerId || ''} onChange={e => setFilter({ customerId: e.target.value })}><option value="">All customers</option>{customers.map(c => <option key={c.id} value={c.id}>{c.firstName} {c.lastName}</option>)}</select></label></section>}
            <section className="panel records"><div className="panel-heading"><h3>{label(resource)} list</h3><span className="muted">{rows.length} records</span></div><div className="table"><table><thead><tr>{fields.map(f => <th key={f.name}>{label(f.name)}</th>)}<th>Actions</th></tr></thead><tbody>{rows.map(row => <tr key={row.id}>{fields.map(f => <td key={f.name} className={'cell-' + f.name}>{renderValue(f.name, row[f.name])}</td>)}<td><div className="actions"><button className="secondary" disabled={busy} onClick={() => setDetail(row)}>View</button>{admin && <><button className="edit" disabled={busy} onClick={() => startEdit(row)}>Edit</button><button className="danger" disabled={busy} onClick={() => deleteRecord(row)}>Delete</button>{resource === 'orders' && <select aria-label="Order status" disabled={busy} value={row.status} onChange={e => updateStatus(row, e.target.value)}>{statuses.map(s => <option key={s}>{s}</option>)}</select>}</>}</div></td></tr>)}{!rows.length && <tr><td className="empty" colSpan={fields.length + 1}>No matching records.</td></tr>}</tbody></table></div></section>
            {detail && <section className="panel details"><div className="panel-heading"><h3>Record details</h3><button className="secondary" onClick={() => setDetail(null)}>Close details</button></div><dl>{fields.map(f => <div key={f.name}><dt>{label(f.name)}</dt><dd>{renderValue(f.name, detail[f.name])}</dd></div>)}</dl></section>}
            {admin && <form className="panel record-form" ref={formRef} onSubmit={saveRecord}><div className="panel-heading"><h3>{editing ? 'Edit' : 'Add'} {resource.slice(0, -1)}</h3><span className="muted">* Required fields</span></div><fieldset className="form-fields" disabled={busy}>{schema[resource].filter(f => !(editing && resource === 'orders' && f.name !== 'shippingAddress')).map(renderField)}</fieldset><div className="form-actions"><button disabled={busy}>{busy ? 'Working...' : 'Save'}</button><button type="button" className="secondary" disabled={busy} onClick={reset}>Reset</button></div></form>}
            <footer>COMP303 · Online Marketplace Management Service</footer>
        </main>
    </>;
}
createRoot(document.getElementById('root')).render(<App />);
