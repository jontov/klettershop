package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.money.MonetaryAmount;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@WithMockUser(roles = "MITGLIED")
class CartControllerUnitTests {
      @Autowired CartController controller;
      @Autowired ShopKatalog katalog;

      @Test
      void showCartTest(){
            String returnedView = controller.showCart();
            // muss man Cart testen? ist ja aus Salespoint
            assertEquals("shop_warenkorb", returnedView);
      }

      @Test
      void addWorksForRealProdukt(){
            Cart cart = controller.initializeCart();
            int numberItemsBefore = cart.getNumberOfItems();
            MonetaryAmount priceBefore = cart.getPrice();

            Produkt produkt = katalog.findAll().iterator().next();
            controller.add(produkt, 1, cart);

            assertEquals(priceBefore.add(produkt.getPrice()), cart.getPrice(), "der Wert des Warenkorbs müsste um den Wert des Produktes ansteigen");
            assertEquals(numberItemsBefore+1, cart.getNumberOfItems(), "die Anzahl an Artikeln im Warenkorb müsste um 1 ansteigen");
      }
}
