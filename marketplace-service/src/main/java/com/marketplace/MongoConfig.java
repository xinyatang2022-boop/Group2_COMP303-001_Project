// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.ReactiveMongoTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
@Configuration
public class MongoConfig {
 @Bean MongoClient mongoClient(@Value("${marketplace.mongo-uri}") String uri){return MongoClients.create(uri);}
 @Bean ReactiveMongoDatabaseFactory reactiveMongoDatabaseFactory(MongoClient client){return new SimpleReactiveMongoDatabaseFactory(client,"marketplace");}
 @Bean ReactiveMongoTemplate reactiveMongoTemplate(ReactiveMongoDatabaseFactory factory){return new ReactiveMongoTemplate(factory);}
 @Bean ReactiveMongoTransactionManager transactionManager(ReactiveMongoDatabaseFactory factory){return new ReactiveMongoTransactionManager(factory);}
 @Bean TransactionalOperator transactionOperator(ReactiveMongoTransactionManager manager){return TransactionalOperator.create(manager);}
}