// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.beans.factory.annotation.Value;
import reactor.core.publisher.Mono;
import java.time.Duration;
@RestController
public class GatewayController {
 private final WebClient client;
 public GatewayController(@LoadBalanced WebClient.Builder builder,@Value("${SERVICE_PASSWORD:service-demo-303}") String password){client=builder.baseUrl("http://marketplace-service").defaultHeaders(h->h.setBasicAuth("gateway",password)).build();}
 @RequestMapping(value={"/api/{resource}","/api/{resource}/{id}","/api/{resource}/{id}/status"},method={RequestMethod.GET,RequestMethod.POST,RequestMethod.PUT,RequestMethod.DELETE,RequestMethod.PATCH})
 public Mono<ResponseEntity<String>> forward(@PathVariable String resource,ServerHttpRequest request,@RequestBody(required=false) String body){
 if(!java.util.Set.of("sellers","products","customers","orders").contains(resource))return Mono.just(ResponseEntity.notFound().build());
 var call=client.method(request.getMethod()).uri(request.getURI().getRawPath()+(request.getURI().getRawQuery()==null?"":"?"+request.getURI().getRawQuery()));
 WebClient.RequestHeadersSpec<?> spec=body==null?call:call.contentType(MediaType.APPLICATION_JSON).bodyValue(body);
 return spec.exchangeToMono(response->response.bodyToMono(String.class).defaultIfEmpty("").map(value->{var result=ResponseEntity.status(response.statusCode());response.headers().contentType().ifPresent(result::contentType);return result.body(response.statusCode().value()==204?null:value);})).timeout(Duration.ofSeconds(12)).onErrorResume(e->Mono.just(ResponseEntity.status(503).contentType(MediaType.APPLICATION_JSON).body("{\"message\":\"Marketplace service unavailable\"}")));
 }
}
@Configuration class ClientConfig { @Bean @LoadBalanced WebClient.Builder loadBalancedBuilder(){return WebClient.builder();} }
