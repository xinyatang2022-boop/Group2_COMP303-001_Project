// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static com.marketplace.MarketplaceService.*;
@Service
public class OrderService {
 private final MarketplaceService db; private final ReactiveMongoTemplate mongo; private final TransactionalOperator tx;
 public OrderService(MarketplaceService db,ReactiveMongoTemplate mongo,TransactionalOperator tx){this.db=db;this.mongo=mongo;this.tx=tx;}
 public static boolean validTransition(String old,String next){return old!=null&&next!=null&&(Objects.equals(old,next)||switch(old){case "Placed" -> Set.of("Processing","Cancelled").contains(next);case "Processing" -> Set.of("Shipped","Cancelled").contains(next);case "Shipped" -> "Delivered".equals(next);default -> false;});}
 public Mono<Order> place(Order o){return Mono.defer(()->{
   Set<String> seen=new HashSet<>();for(OrderItem item:o.items)if(!seen.add(item.productId))return Mono.error(error(HttpStatus.BAD_REQUEST,"Duplicate product; combine quantities"));
   o.id=null;o.status="Placed";o.orderDate=LocalDate.now();
   return get(db.customers,o.customerId).thenMany(Flux.fromIterable(o.items)).concatMap(item->{
     Query q=Query.query(Criteria.where("_id").is(item.productId).and("quantity").gte(item.quantity).and("status").is("Available"));
     return mongo.findAndModify(q,new Update().inc("quantity",-item.quantity),FindAndModifyOptions.options().returnNew(true),Product.class)
       .switchIfEmpty(Mono.error(error(HttpStatus.CONFLICT,"Insufficient stock or unavailable product: "+item.productId)))
       .flatMap(p->{item.unitPrice=p.price;if(p.quantity==0){p.status="Out of Stock";return db.products.save(p).thenReturn(item);}return Mono.just(item);});
   }).collectList().flatMap(items->{o.items=items;o.totalAmount=items.stream().map(i->i.unitPrice.multiply(BigDecimal.valueOf(i.quantity))).reduce(BigDecimal.ZERO,BigDecimal::add);return db.orders.save(o);});
 }).as(tx::transactional);}
 public Mono<Order> status(String id,String next){return change(id,next,null);}
 public Mono<Order> update(String id,Order body){if(body.shippingAddress!=null&&body.shippingAddress.isBlank())return Mono.error(error(HttpStatus.BAD_REQUEST,"Shipping address cannot be blank"));return change(id,body.status,body.shippingAddress);}
 private Mono<Order> change(String id,String next,String address){return get(db.orders,id).flatMap(o->{String target=next==null||next.isBlank()?o.status:next;
   if(!validTransition(o.status,target))return Mono.error(error(HttpStatus.BAD_REQUEST,"Invalid order status transition"));
   Mono<Void> restock="Cancelled".equals(target)&&!"Cancelled".equals(o.status)?Flux.fromIterable(o.items).concatMap(i->get(db.products,i.productId).flatMap(p->{p.quantity+=i.quantity;if(!"Discontinued".equals(p.status))p.status="Available";return db.products.save(p);})).then():Mono.empty();
   return restock.then(Mono.defer(()->{o.status=target;if(address!=null&&!address.isBlank())o.shippingAddress=address;return db.orders.save(o);}));
 }).as(tx::transactional);}
 public Mono<Void> delete(String id){return get(db.orders,id).flatMap(o->"Cancelled".equals(o.status)?db.orders.delete(o):Mono.error(error(HttpStatus.CONFLICT,"Cancel order before deletion")));}
}