package com.styleguide;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
@Service
public class OutfitRecommendationService {
 public record Outfit(List<ProductSearchService.Product> products,BigDecimal total){}
 private static final org.slf4j.Logger log=org.slf4j.LoggerFactory.getLogger(OutfitRecommendationService.class);
 public Optional<Outfit> compose(List<ProductSearchService.Product> catalog,BigDecimal budget){
 var eligible=catalog.stream().filter(p->p.price()!=null&&p.price().signum()>0&&"EUR".equalsIgnoreCase(p.currency()==null?"":p.currency().trim())&&p.productUrl()!=null&&"https".equalsIgnoreCase(p.productUrl().getScheme())&&p.productUrl().getHost()!=null).toList();
 List<ProductSearchService.Product> chosen=new ArrayList<>();
 for(String category:List.of("top","bottom","shoes")){
 var item=eligible.stream().filter(p->category.equalsIgnoreCase(p.category()==null?"":p.category().trim())).min(Comparator.comparing(ProductSearchService.Product::price));
 if(item.isEmpty()){log.info("Outfit composition: missingCategory={}, eligibleCount={}, categories={}",category,eligible.size(),eligible.stream().map(ProductSearchService.Product::category).toList());return Optional.empty();}chosen.add(item.get());
 }
 BigDecimal total=chosen.stream().map(ProductSearchService.Product::price).reduce(BigDecimal.ZERO,BigDecimal::add);
 log.info("Outfit composition: minimumTotal={}, budget={}, eligibleCount={}",total,budget,eligible.size());
 return total.compareTo(budget)<=0?Optional.of(new Outfit(List.copyOf(chosen),total)):Optional.empty();
 }
}