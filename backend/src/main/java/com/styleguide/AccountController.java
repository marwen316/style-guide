package com.styleguide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DuplicateKeyException;
import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
@RestController @RequestMapping("/api")
public class AccountController {
 private final JdbcTemplate db; private final PasswordEncoder encoder;
 public AccountController(JdbcTemplate db,PasswordEncoder encoder){this.db=db;this.encoder=encoder;}
 public record Registration(@NotBlank @Email @Size(max=254) String email,@NotNull @Size(min=12,max=72) String password){}
 @GetMapping("/csrf") public java.util.Map<String,String> csrf(CsrfToken token){return java.util.Map.of("token",token.getToken());}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public void register(@Valid @RequestBody Registration input){
 if(input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 try{db.update("INSERT INTO accounts(email,password_hash) VALUES (?,?)",input.email().strip().toLowerCase(Locale.ROOT),encoder.encode(input.password()));}catch(DuplicateKeyException e){throw new ResponseStatusException(HttpStatus.CONFLICT);}
 }
 @GetMapping("/account") public java.util.Map<String,String> account(Principal user){return java.util.Map.of("email",user.getName());}
 @DeleteMapping("/account") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Principal user,HttpServletRequest request){db.update("DELETE FROM accounts WHERE email=?",user.getName());request.getSession().invalidate();}
}