// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final MarketplaceService db; private final OrderService orderService;
 public OrderController(MarketplaceService db,OrderService orderService){this.db=db;this.orderService=orderService;}
 @GetMapping public Flux<Order> all(@RequestParam(required=false) String customerId){return customerId==null||customerId.isBlank()?db.orders.findAll():db.orders.findByCustomerId(customerId);}
 @GetMapping("/{id}") public Mono<Order> one(@PathVariable String id){return MarketplaceService.get(db.orders,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Order> create(@Valid @RequestBody Order body){body.id=null;return orderService.place(body);}
 @PutMapping("/{id}") public Mono<Order> update(@PathVariable String id,@RequestBody Order body){return one(id).flatMap(old->{body.id=id;return orderService.update(id,body);});}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable String id){return orderService.delete(id);}
 @PatchMapping("/{id}/status") public Mono<Order> status(@PathVariable String id,@RequestBody java.util.Map<String,String> body){String status=body.get("status");if(status==null||status.isBlank())return Mono.error(MarketplaceService.error(HttpStatus.BAD_REQUEST,"Status is required"));return orderService.status(id,status);}
}