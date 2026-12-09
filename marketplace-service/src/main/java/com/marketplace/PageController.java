// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import reactor.core.publisher.Mono;
@Controller
public class PageController {
 private final MarketplaceService db;
 public PageController(MarketplaceService db){this.db=db;}
 @GetMapping("/") public String home(){return "redirect:/manage/products";}
 @GetMapping("/manage/{resource}") public Mono<String> page(@PathVariable String resource,Model model){model.addAttribute("resource",resource);return switch(resource){case "sellers"->db.sellers.findAll().collectList().doOnNext(v->model.addAttribute("records",v)).thenReturn("manage");case "products"->db.products.findAll().collectList().doOnNext(v->model.addAttribute("records",v)).thenReturn("manage");case "customers"->db.customers.findAll().collectList().doOnNext(v->model.addAttribute("records",v)).thenReturn("manage");case "orders"->db.orders.findAll().collectList().doOnNext(v->model.addAttribute("records",v)).thenReturn("manage");default->Mono.just("redirect:/");};}
}