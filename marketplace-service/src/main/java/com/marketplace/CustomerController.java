// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/customers")
public class CustomerController {
 private final MarketplaceService db; private final OrderService orderService;
 public CustomerController(MarketplaceService db,OrderService orderService){this.db=db;this.orderService=orderService;}
 @GetMapping public Flux<Customer> all(){return db.customers.findAll();}
 @GetMapping("/{id}") public Mono<Customer> one(@PathVariable String id){return MarketplaceService.get(db.customers,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Customer> create(@Valid @RequestBody Customer body){body.id=null;return db.customers.save(body);}
 @PutMapping("/{id}") public Mono<Customer> update(@PathVariable String id,@Valid @RequestBody Customer body){return one(id).flatMap(old->{body.id=id;return db.customers.save(body);});}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable String id){return db.deleteCustomer(id);}

}