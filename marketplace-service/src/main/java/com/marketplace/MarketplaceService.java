// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.*;
@Service
public class MarketplaceService {
 final SellerRepository sellers; final ProductRepository products; final CustomerRepository customers; final OrderRepository orders;
 public MarketplaceService(SellerRepository s,ProductRepository p,CustomerRepository c,OrderRepository o){sellers=s;products=p;customers=c;orders=o;}
 static ResponseStatusException error(HttpStatus status,String message){return new ResponseStatusException(status,message);}
 static <T> Mono<T> get(ReactiveMongoRepository<T,String> repo,String id){return repo.findById(id).switchIfEmpty(Mono.error(error(HttpStatus.NOT_FOUND,"Record not found")));}
 static <T> Mono<Void> delete(ReactiveMongoRepository<T,String> repo,String id){return get(repo,id).flatMap(repo::delete);}
 Mono<Product> saveProduct(Product p){return get(sellers,p.sellerId).flatMap(s->{if(!"Active".equals(s.status))return Mono.error(error(HttpStatus.BAD_REQUEST,"Seller is inactive")); if(!"Discontinued".equals(p.status))p.status=p.quantity==0?"Out of Stock":"Available";return products.save(p);});}
 Mono<Void> deleteSeller(String id){return get(sellers,id).flatMap(s->products.findBySellerId(id).hasElements().flatMap(has->has?Mono.error(error(HttpStatus.CONFLICT,"Seller has products")):sellers.delete(s)));}
 Mono<Void> deleteCustomer(String id){return get(customers,id).flatMap(c->orders.findByCustomerId(id).hasElements().flatMap(has->has?Mono.error(error(HttpStatus.CONFLICT,"Customer has orders")):customers.delete(c)));}
 Mono<Void> deleteProduct(String id){return get(products,id).flatMap(p->orders.findAll().any(o->o.items.stream().anyMatch(i->id.equals(i.productId))).flatMap(has->has?Mono.error(error(HttpStatus.CONFLICT,"Product has order history")):products.delete(p)));}
 Flux<Product> search(String name,String category,String sellerId){return (sellerId==null||sellerId.isBlank()?products.findAll():products.findBySellerId(sellerId)).filter(p->(name==null||p.productName.toLowerCase(java.util.Locale.ROOT).contains(name.toLowerCase(java.util.Locale.ROOT)))&&(category==null||category.isBlank()||p.category.equalsIgnoreCase(category)));}
}