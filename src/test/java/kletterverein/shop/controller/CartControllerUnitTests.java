package kletterverein.shop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import javax.money.MonetaryAmount;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.order.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.shop.CartController;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopKatalog;

@SpringBootTest
@WithMockUser(roles = "MITGLIED")
class CartControllerUnitTests {
      @Autowired CartController controller;
      @Autowired ShopKatalog katalog;
      @Autowired MitgliederManagement management;
      private Model model;

      @Test
      void showCartTest(){
            model = new ExtendedModelMap();
            String returnedView = controller.showCart(Optional.of(management.findAll().iterator().next().getUserAccount()), model);
            // muss man Cart testen? ist ja aus Salespoint
            assertEquals("shop_warenkorb", returnedView);
      }

      @Test
      void addWorksForRealProdukt(){
            Cart cart = controller.initializeCart();
            int numberItemsBefore = cart.getNumberOfItems();
            MonetaryAmount priceBefore = cart.getPrice();
            Model model = new ExtendedModelMap();
            Errors errors = Mockito.mock(Errors.class);

            Produkt produkt = katalog.findAll().iterator().next();
            controller.add(produkt, 1, cart, errors, model);

            assertEquals(priceBefore.add(produkt.getPrice()), cart.getPrice(), "der Wert des Warenkorbs müsste um den Wert des Produktes ansteigen");
            assertEquals(numberItemsBefore+1, cart.getNumberOfItems(), "die Anzahl an Artikeln im Warenkorb müsste um 1 ansteigen");
      }
}
