// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/sellers")
public class SellerController {
 private final MarketplaceService db; private final OrderService orderService;
 public SellerController(MarketplaceService db,OrderService orderService){this.db=db;this.orderService=orderService;}
 @GetMapping public Flux<Seller> all(){return db.sellers.findAll();}
 @GetMapping("/{id}") public Mono<Seller> one(@PathVariable String id){return MarketplaceService.get(db.sellers,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Seller> create(@Valid @RequestBody Seller body){body.id=null;return db.sellers.save(body);}
 @PutMapping("/{id}") public Mono<Seller> update(@PathVariable String id,@Valid @RequestBody Seller body){return one(id).flatMap(old->{body.id=id;return db.sellers.save(body);});}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable String id){return db.deleteSeller(id);}

}