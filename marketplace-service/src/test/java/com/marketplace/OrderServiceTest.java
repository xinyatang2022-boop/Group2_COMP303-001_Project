// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class OrderServiceTest {
 @Test void transitions(){assertTrue(OrderService.validTransition("Placed","Processing"));assertTrue(OrderService.validTransition("Processing","Shipped"));assertTrue(OrderService.validTransition("Shipped","Delivered"));assertTrue(OrderService.validTransition("Placed","Cancelled"));assertFalse(OrderService.validTransition("Placed","Delivered"));assertFalse(OrderService.validTransition("Delivered","Cancelled"));}
}