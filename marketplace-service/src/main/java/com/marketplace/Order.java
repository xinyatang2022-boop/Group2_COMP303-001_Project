// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import java.time.LocalDate;
import java.util.List;
@Document(collection="orders")
public class Order {
 @Id public String id;
 @NotBlank public String customerId;
 @NotEmpty public List<@NotNull @Valid OrderItem> items;
  @Field(targetType=FieldType.DECIMAL128) public BigDecimal totalAmount;
  public LocalDate orderDate;
 @NotBlank public String shippingAddress;
  public String status;
}
