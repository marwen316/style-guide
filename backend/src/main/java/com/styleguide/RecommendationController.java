package com.styleguide;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.Principal;
@RestController @RequestMapping("/api/recommendations")
public class RecommendationController {
 private final WebCatalog web; private final ObjectProvider<ProductSearchService> catalogs;private final OutfitRecommendationService outfits;private final JdbcTemplate db;private final ObjectMapper json;
 public RecommendationController(ObjectProvider<ProductSearchService> catalogs,OutfitRecommendationService outfits,JdbcTemplate db,ObjectMapper json,WebCatalog web){this.web=web;this.catalogs=catalogs;this.outfits=outfits;this.db=db;this.json=json;}
 @PostMapping public ResponseEntity<?> recommend(Principal user)throws Exception{
 var catalog=catalogs.getIfAvailable();
 var data=db.query("SELECT data::text FROM profiles JOIN accounts ON accounts.id=account_id WHERE email=?",(r,n)->r.getString(1),user.getName()).stream().findFirst();
 if(data.isEmpty())return ResponseEntity.status(404).body(java.util.Map.of("code","PROFILE_MISSING"));
 var profile=json.readValue(data.get(),ProfileController.Profile.class);
 var products=catalog==null?web.search(profile):catalog.search(profile);
 var outfit=outfits.compose(products,profile.budget());
 if(outfit.isEmpty())return ResponseEntity.unprocessableEntity().body(java.util.Map.of("code","NO_COMPLETE_OUTFIT","candidateCount",products.size()));
 return ResponseEntity.ok(outfit.get());
 }
}