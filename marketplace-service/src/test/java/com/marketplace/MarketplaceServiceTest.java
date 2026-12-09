// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import org.junit.jupiter.api.*;import static org.mockito.Mockito.*;import reactor.core.publisher.Mono;import reactor.test.StepVerifier;import org.springframework.web.server.ResponseStatusException;
class MarketplaceServiceTest {
 @Test void missingSeller(){SellerRepository repo=mock(SellerRepository.class);when(repo.findById("missing")).thenReturn(Mono.empty());StepVerifier.create(MarketplaceService.get(repo,"missing")).expectErrorMatches(e->e instanceof ResponseStatusException x && x.getStatusCode().value()==404).verify();}
 @Test void inactiveSellerCannotAddProduct(){SellerRepository repo=mock(SellerRepository.class);ProductRepository products=mock(ProductRepository.class);Seller seller=new Seller();seller.status="Inactive";when(repo.findById("s")).thenReturn(Mono.just(seller));MarketplaceService service=new MarketplaceService(repo,products,mock(CustomerRepository.class),mock(OrderRepository.class));Product p=new Product();p.sellerId="s";StepVerifier.create(service.saveProduct(p)).expectError(ResponseStatusException.class).verify();verifyNoInteractions(products);}
}