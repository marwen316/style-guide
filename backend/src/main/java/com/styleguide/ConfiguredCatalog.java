package com.styleguide;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.util.*;
@Service
@ConditionalOnProperty(name="styleguide.catalog.path")
public class ConfiguredCatalog implements ProductSearchService {
 private final ObjectMapper json;private final Path path;
 public ConfiguredCatalog(ObjectMapper json,@Value("${styleguide.catalog.path}") String path){this.json=json;this.path=Path.of(path);}
 public List<Product> search(ProfileController.Profile profile){
 try{var products=json.readValue(path.toFile(),Product[].class);return Arrays.stream(products).filter(p->p!=null&&p.price()!=null&&p.price().compareTo(profile.budget())<=0).toList();}
 catch(java.io.IOException e){throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);}
 }
}