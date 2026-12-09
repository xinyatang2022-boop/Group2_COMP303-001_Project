// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
public interface ProductRepository extends ReactiveMongoRepository<Product,String> { Flux<Product> findBySellerId(String sellerId); }