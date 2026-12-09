// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class OrderServiceTest {
 @Test void transitions(){assertTrue(OrderService.validTransition("Placed","Processing"));assertTrue(OrderService.validTransition("Processing","Shipped"));assertTrue(OrderService.validTransition("Shipped","Delivered"));assertTrue(OrderService.validTransition("Placed","Cancelled"));assertFalse(OrderService.validTransition("Placed","Delivered"));assertFalse(OrderService.validTransition("Delivered","Cancelled"));}
}