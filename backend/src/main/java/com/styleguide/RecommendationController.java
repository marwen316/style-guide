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
 private final ObjectProvider<ProductSearchService> catalogs;private final OutfitRecommendationService outfits;private final JdbcTemplate db;private final ObjectMapper json;
 public RecommendationController(ObjectProvider<ProductSearchService> catalogs,OutfitRecommendationService outfits,JdbcTemplate db,ObjectMapper json){this.catalogs=catalogs;this.outfits=outfits;this.db=db;this.json=json;}
 @GetMapping public OutfitRecommendationService.Outfit recommend(Principal user)throws Exception{
 var catalog=catalogs.getIfAvailable();if(catalog==null)throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Merchant catalog not configured");
 String data=db.query("SELECT data::text FROM profiles JOIN accounts ON accounts.id=account_id WHERE email=?",(r,n)->r.getString(1),user.getName()).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 var profile=json.readValue(data,ProfileController.Profile.class);
 return outfits.compose(catalog.search(profile),profile.budget()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No complete outfit within budget"));
 }
}