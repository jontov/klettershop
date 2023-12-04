package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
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
      @SuppressWarnings("unchecked")
      void showCatalogTest(){
            KatalogController controller = new KatalogController(katalog);
            String returnedView = controller.showCatalog(model);

            // Test Attribute
            // Test für "catalog"
            Streamable<Produkt> catalog = (Streamable<Produkt>) model.getAttribute("catalog");
            assertEquals(katalog.findAll().toList(), catalog.toList());

            // Test für "reihenListe"
            int i = 0;
            List<List<Produkt>> reihenListe = (List<List<Produkt>>) model.getAttribute("reihenListe");
            for (List<Produkt> reihe : reihenListe) {
                  for (Produkt produkt : reihe) {
                        i++;
                        assertNotNull(katalog.findById(produkt.getId()), "reihenListe besitzt Elemente, die es nicht haben darf");
                  }
            }
            // müssen gleich viele Argumente haben
            assertEquals(katalog.findAll().toList().size(), i, "katalog und reihenListe haben nicht gleich viele Argumente");

            // Test returnedView
            assertEquals("shop_katalog", returnedView);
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
