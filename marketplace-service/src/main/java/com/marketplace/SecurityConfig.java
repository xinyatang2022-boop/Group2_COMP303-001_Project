// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.beans.factory.annotation.Value;
@Configuration @EnableWebFluxSecurity
public class SecurityConfig {
 @Bean MapReactiveUserDetailsService users(@Value("${ADMIN_PASSWORD:admin-demo-303}") String admin,@Value("${VIEWER_PASSWORD:viewer-demo-303}") String viewer,@Value("${SERVICE_PASSWORD:service-demo-303}") String service){return new MapReactiveUserDetailsService(User.withUsername("admin").password("{noop}"+admin).roles("ADMIN").build(),User.withUsername("viewer").password("{noop}"+viewer).roles("VIEWER").build(),User.withUsername("gateway").password("{noop}"+service).roles("ADMIN").build());}
 @Bean SecurityWebFilterChain security(ServerHttpSecurity http){return http.csrf(ServerHttpSecurity.CsrfSpec::disable).authorizeExchange(a->a.pathMatchers(HttpMethod.OPTIONS,"/**").permitAll().pathMatchers(HttpMethod.GET,"/api/**").hasAnyRole("ADMIN","VIEWER").pathMatchers("/api/**").hasRole("ADMIN").anyExchange().authenticated()).httpBasic(Customizer.withDefaults()).formLogin(Customizer.withDefaults()).build();}
}