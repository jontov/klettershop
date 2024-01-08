package kletterverein.shop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import kletterverein.AbstractIntegrationTests;
import kletterverein.shop.KatalogController;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;

@SpringBootTest
@WithMockUser(roles = "MITGLIED")
// nachfolgender Befehl führt dazu, dass @BeforAll ohne Probleme geht,
// braucht man nicht, wenn man von @link AbstractIntegrationTests erbt
// @TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KatalogControllerTests extends AbstractIntegrationTests{

      @Autowired private ShopKatalog katalog;
      @Autowired private ShopManagement management;
      private KatalogController controller;
      private Model model = new ExtendedModelMap();

      @BeforeAll
      public void setUp(){
            controller = new KatalogController(management);
      }

      @Test
      @SuppressWarnings("unchecked")
      void showCatalogTest(){
            String returnedView = controller.showCatalog(model);

            // Test Attribute
            // Test für "catalog"
            Streamable<Produkt> catalog = (Streamable<Produkt>) model.getAttribute("catalog");
            assertEquals(management.findAllInKatalog().toList(), catalog.toList());

            // Test für "reihenListe"
            int i = 0;
            List<List<Produkt>> reihenListe = (List<List<Produkt>>) model.getAttribute("reihenListe");
            for (List<Produkt> reihe : reihenListe) {
                  for (Produkt produkt : reihe) {
                        i++;
                        assertNotNull(katalog.findById(produkt.getId()), "reihenListe besitzt Elemente, die es nicht haben darf");
                  }
            }
            // müssen gleich viele Elemente haben
            assertEquals(katalog.findAll().toList().size(), i, "katalog und reihenListe haben nicht gleich viele Argumente");

            // Test returnedView
            assertEquals("shop_katalog", returnedView);
      }

      @Test
      void showDetailTest(){            
            Produkt produkt = katalog.findAll().iterator().next();
            String returnedView = controller.showDetail(produkt.getId(), model);

            // Test Attribut
            var other = model.getAttribute("produkt");
            assertEquals(produkt, other);       

            // Test returnedView
            assertEquals("shop_detail", returnedView);
      }

      @Test
      void showDetailIfIdWrong(){
            Produkt produkt = katalog.findAll().iterator().next();
            management.deleteProdukt(produkt.getId());
            assertEquals("redirect:/shopKatalog", controller.showDetail(produkt.getId(), model));
      }
}