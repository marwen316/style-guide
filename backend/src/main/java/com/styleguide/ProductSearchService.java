package com.styleguide;
import java.util.*;
import java.math.BigDecimal;
import java.net.URI;
public interface ProductSearchService {
 record Product(String id,String category,String name,String merchant,URI productUrl,URI imageUrl,BigDecimal price,String currency,Set<String> colors,Set<String> styles){}
 List<Product> search(ProfileController.Profile profile);
}