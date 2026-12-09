// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final MarketplaceService db; private final OrderService orderService;
 public ProductController(MarketplaceService db,OrderService orderService){this.db=db;this.orderService=orderService;}
 @GetMapping public Flux<Product> all(@RequestParam(required=false) String name,@RequestParam(required=false) String category,@RequestParam(required=false) String sellerId){return db.search(name,category,sellerId);}
 @GetMapping("/{id}") public Mono<Product> one(@PathVariable String id){return MarketplaceService.get(db.products,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Product> create(@Valid @RequestBody Product body){body.id=null;return db.saveProduct(body);}
 @PutMapping("/{id}") public Mono<Product> update(@PathVariable String id,@Valid @RequestBody Product body){return one(id).flatMap(old->{body.id=id;return db.saveProduct(body);});}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable String id){return db.deleteProduct(id);}

}