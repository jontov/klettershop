package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

@SpringBootTest
class KatalogControllerTests {
      
      @Autowired ShopKatalog katalog;
      private Model model = new ExtendedModelMap();

      @Test
      @WithMockUser(username="mitglied1", roles="MITGLIED")
      void showCatalogTest(){
            KatalogController controller = new KatalogController(katalog);
            String returnedView = controller.showCatalog(model);

            // Test Attribute
            var catalog = model.getAttribute("catalog");
            System.out.println(catalog.getClass());
            if(catalog.getClass().equals(katalog.findAll().getClass()))
            assertEquals(katalog.findAll(), catalog);

            // wie testet man reihenListe? 

            // Test returnedView
            assertEquals("shop_catalog", returnedView);
      }

      @Test
      @WithMockUser(username="mitglied1", roles="MITGLIED")
      void showDetailTest(){            
            KatalogController controller = new KatalogController(katalog);
            Produkt produkt = katalog.findAll().iterator().next();
            String returnedView = controller.showDetail(produkt.getId(), model);

            // Test Attribut
            var other = model.getAttribute("produkt");
            assertEquals(produkt, other);       
            
            // Test returnedView
            assertEquals("shop_detail", returnedView);
      }

}
