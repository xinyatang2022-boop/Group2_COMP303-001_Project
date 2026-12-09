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
@Document(collection="products")
public class Product {
 @Id public String id;
 @NotBlank public String productName;
 @NotBlank public String description;
 @NotBlank public String category;
 @NotNull @DecimalMin("0.01") @Field(targetType=FieldType.DECIMAL128) public BigDecimal price;
 @NotNull @Min(0) public Integer quantity;
  public String imageUrl;
 @NotBlank public String sellerId;
 @NotBlank @Pattern(regexp="Available|Out of Stock|Discontinued") public String status;
}
