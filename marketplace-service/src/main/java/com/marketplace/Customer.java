// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
package com.marketplace;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Document(collection="customers")
public class Customer {
 @Id public String id;
 @NotBlank public String firstName;
 @NotBlank public String lastName;
 @NotBlank @Email public String email;
 @NotBlank public String phoneNumber;
 @NotBlank public String shippingAddress;
 @NotBlank public String city;
  public String country;
}
