// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
package com.marketplace;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Document(collection="sellers")
public class Seller {
 @Id public String id;
 @NotBlank public String sellerName;
 @NotBlank public String businessName;
 @NotBlank @Email public String email;
 @NotBlank public String phoneNumber;
 @NotBlank public String businessAddress;
 @NotNull public LocalDate registrationDate;
 @NotBlank @Pattern(regexp="Active|Inactive") public String status;
}
