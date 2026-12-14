package com.styleguide;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.file.*;
@RestController @RequestMapping("/api/trends")
public class FashionTrendController {
 private final ObjectMapper json;private final String path;
 public FashionTrendController(ObjectMapper json,@Value("${STYLEGUIDE_TRENDS_PATH:}") String path){this.json=json;this.path=path;}
 @GetMapping public JsonNode trends(){if(path.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);try{return json.readTree(Path.of(path).toFile());}catch(java.io.IOException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);}}
}