package com.styleguide;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/profile")
public class PrivateProfileController {
 private final JdbcTemplate db; private final ObjectMapper json;
 public PrivateProfileController(JdbcTemplate db,ObjectMapper json){this.db=db;this.json=json;}
 @PutMapping public void save(Principal user,@Valid @RequestBody ProfileController.Profile profile) throws Exception {
 db.update("INSERT INTO profiles(account_id,data) SELECT id,CAST(? AS jsonb) FROM accounts WHERE email=? ON CONFLICT(account_id) DO UPDATE SET data=EXCLUDED.data",json.writeValueAsString(profile),user.getName());
 }
 @GetMapping public ResponseEntity<String> get(Principal user){
 return db.query("SELECT data::text FROM profiles JOIN accounts ON accounts.id=profiles.account_id WHERE email=?",(rs,n)->rs.getString(1),user.getName()).stream().findFirst().map(s->ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(s)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
}