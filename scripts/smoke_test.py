# COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
"""Run against the gateway after all servers register. Leaves sample records for demonstration."""
import urllib.request, urllib.error, json, base64, os, uuid
BASE=os.getenv('GATEWAY_URL','http://localhost:8082/api/')
def call(path,method='GET',body=None,expected=200,user='admin',password=None):
    password=password or os.getenv('ADMIN_PASSWORD' if user=='admin' else 'VIEWER_PASSWORD','admin-demo-303' if user=='admin' else 'viewer-demo-303')
    token=base64.b64encode(f'{user}:{password}'.encode()).decode()
    req=urllib.request.Request(BASE+path,data=None if body is None else json.dumps(body).encode(),headers={'Authorization':'Basic '+token,'Content-Type':'application/json'},method=method)
    try:
        with urllib.request.urlopen(req,timeout=20) as r: code=r.status; raw=r.read()
    except urllib.error.HTTPError as e: code=e.code;raw=e.read()
    assert code==expected, f'{method} {path}: expected {expected}, got {code}: {raw[:500]}'
    print(f'PASS {method} {path} -> {code}')
    return json.loads(raw) if raw and code<300 else None
suffix=uuid.uuid4().hex[:6]
seller={'sellerName':'Alex','businessName':'Campus Tech '+suffix,'email':'seller@example.com','phoneNumber':'4165550100','businessAddress':'Toronto','registrationDate':'2026-12-08','status':'Active'}
s=call('sellers','POST',seller,201);sid=s['id']
call('sellers/'+sid);call('sellers/'+sid,'PUT',{**seller,'businessName':'Campus Tech Updated '+suffix})
product={'productName':'Keyboard '+suffix,'description':'USB keyboard','category':'Electronics','price':25.50,'quantity':10,'sellerId':sid,'status':'Available'}
p=call('products','POST',product,201);pid=p['id']
call('products/'+pid);call('products/'+pid,'PUT',{**product,'quantity':10})
assert any(x['id']==pid for x in call('products?sellerId='+sid+'&category=Electronics&name=Keyboard'))
call('products','POST',{**product,'price':-1},400)
customer={'firstName':'Jamie','lastName':'Lee','email':'customer@example.com','phoneNumber':'4165550110','shippingAddress':'Toronto','city':'Toronto','country':'Canada'}
c=call('customers','POST',customer,201);cid=c['id']
call('customers/'+cid);call('customers/'+cid,'PUT',{**customer,'city':'Scarborough'});call('customers','POST',{**customer,'email':'invalid'},400)
order={'customerId':cid,'shippingAddress':'Toronto','items':[{'productId':pid,'quantity':2}]}
o=call('orders','POST',order,201);oid=o['id'];assert float(o['totalAmount'])==51 and o['status']=='Placed';assert call('products/'+pid)['quantity']==8
call('orders/'+oid);assert any(x['id']==oid for x in call('orders?customerId='+cid))
call('orders/'+oid,'PUT',{'shippingAddress':'New address'});assert call('orders/'+oid)['shippingAddress']=='New address'
call('orders','POST',{**order,'items':[{'productId':pid,'quantity':99}]},409);assert call('products/'+pid)['quantity']==8
call('orders/'+oid+'/status','PATCH',{'status':'Delivered'},400)
for status in ['Processing','Shipped','Delivered']: call('orders/'+oid+'/status','PATCH',{'status':status})
o2=call('orders','POST',order,201);call('orders/'+o2['id']+'/status','PATCH',{'status':'Cancelled'});assert call('products/'+pid)['quantity']==8
call('orders/'+o2['id'],'DELETE',expected=204)
call('products','GET',user='viewer');call('products','POST',product,403,user='viewer')
call('products/missing-id',expected=404)
# independent disposable records verify delete operations without breaking history
s2=call('sellers','POST',seller,201);p2=call('products','POST',{**product,'sellerId':s2['id']},201);c2=call('customers','POST',customer,201)
call('products/'+p2['id'],'DELETE',expected=204);call('sellers/'+s2['id'],'DELETE',expected=204);call('customers/'+c2['id'],'DELETE',expected=204)
print('All checks passed. Sample seller, product, customer and delivered order retained.')
