package com.styleguide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class ProfileController {
 public record Profile(@NotBlank @Size(max=80) String firstName,@Min(18) @Max(120) int age,@Pattern(regexp="female|male") @NotNull String sex,@Min(100) @Max(250) int height,@Min(25) @Max(400) int weight,@NotNull @DecimalMin("1") @DecimalMax("100000") BigDecimal budget,@NotEmpty @Size(max=20) List<@NotBlank @Size(max=40) String> colors,@Size(max=20) List<@NotBlank @Size(max=40) String> styles) {}
 @PostMapping("/profile/validate") public java.util.Map<String,Boolean> validate(@Valid @RequestBody Profile profile){return java.util.Map.of("valid",true);}
 @GetMapping("/health") public java.util.Map<String,String> health(){return java.util.Map.of("status","UP");}
}