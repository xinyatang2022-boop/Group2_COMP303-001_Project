// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
public class OrderItem { @NotBlank public String productId; @NotNull @Min(1) public Integer quantity; @Field(targetType=FieldType.DECIMAL128) public BigDecimal unitPrice; }