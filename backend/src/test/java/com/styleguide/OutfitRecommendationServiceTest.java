package com.styleguide;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.math.BigDecimal;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
class OutfitRecommendationServiceTest {
 ProductSearchService.Product item(String category,String price){return new ProductSearchService.Product(category,category,category,"Test",URI.create("https://example.com/product"),URI.create("https://example.com/image"),new BigDecimal(price),"EUR",Set.of(),Set.of());}
 @Test void respectsBudget(){var s=new OutfitRecommendationService();var items=List.of(item("top","30"),item("bottom","40"),item("shoes","50"));assertTrue(s.compose(items,new BigDecimal("119")).isEmpty());assertEquals(new BigDecimal("120"),s.compose(items,new BigDecimal("120")).orElseThrow().total());}
 @Test void rejectsIncompleteOutfit(){assertTrue(new OutfitRecommendationService().compose(List.of(item("top","30")),new BigDecimal("100")).isEmpty());}
}