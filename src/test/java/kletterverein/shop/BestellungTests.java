package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.salespointframework.core.Currencies.EURO;

import java.time.LocalDateTime;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.CreditCard;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

class BestellungTests {

      @Test
      void KonstruktorTest() {
            BusinessTime mockBusinessTime = mock(BusinessTime.class);
            Order order = new Order(Mockito.mock(UserAccountIdentifier.class), Cash.CASH);
            Bestellung bestellung = new Bestellung(order, "userName", mockBusinessTime);
            assertEquals(order.getDateCreated(), bestellung.getLocalDateTime());
            assertEquals("userName", bestellung.getUserName());
            assertEquals(order.getTotal(), bestellung.getAmount());
            assertEquals("Bar", bestellung.getPayMethod());
      }

      @Test
      void getPaymentMethodTest() {
            // Test für Cash
            BusinessTime mockBusinessTime = mock(BusinessTime.class);
            Order order = new Order(Mockito.mock(UserAccountIdentifier.class), Cash.CASH);
            Bestellung bestellung = new Bestellung(order, "user", mockBusinessTime);
            assertEquals("Bar", bestellung.getPayMethod());
            // Test für DebitCard
            order.setPaymentMethod(new DebitCard("Sparkasse", "cardNumber", "nameOnCard", "billingAddress", //
                        LocalDateTime.now(), LocalDateTime.now(), "aaaaa", Money.of(Integer.MAX_VALUE, EURO)));
            bestellung = new Bestellung(order, "user", mockBusinessTime);
            assertEquals("IBAN: cardNumber - nameOnCard", bestellung.getPayMethod());
            // Test für anderes
            CreditCard creditCard = new CreditCard("asso", "number", "name", "address", LocalDateTime.now(), //
                        LocalDateTime.now(), "code", Money.of(1, EURO), Money.of(1, EURO));
            order.setPaymentMethod(creditCard);
            bestellung = new Bestellung(order, "user", mockBusinessTime);
      }

      @Test
      void userNameDarfNichtNullOderLeerSein() {
            Order order = new Order(Mockito.mock(UserAccountIdentifier.class), Cash.CASH);
            // Test für null
            try{
                  new Bestellung(order, null, null);
                  fail("UserName darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("UserName darf nicht null oder leer sein!", e.getMessage());
            }
            // Test für leer
            try{
                  new Bestellung(order, "", null);
                  fail("UserName darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("UserName darf nicht null oder leer sein!", e.getMessage());
            }
      }

      @Test
      void orderDarfNichtNullSein() {
            try{
                  new Bestellung(null, "userName", null);
                  fail("order darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Order darf nicht null sein!", e.getMessage());
            }
      }

      @Test
      void equalsTest() {
            BusinessTime mockBusinessTime = mock(BusinessTime.class);
            Order order1 = new Order(Mockito.mock(UserAccountIdentifier.class), Cash.CASH);
            Order order2 = new Order(Mockito.mock(UserAccountIdentifier.class), new DebitCard("asso", "num", "name",//
                        "add", LocalDateTime.now(), LocalDateTime.now(), "code", Money.of(1, EURO)));

            Bestellung bestellung1 = new Bestellung(order1, "user", mockBusinessTime);
            Bestellung bestellung2 = new Bestellung(order2, "otherUser", mockBusinessTime);
            Bestellung bestellung3 = new Bestellung(order1, "user", mockBusinessTime);
            Bestellung bestellung4 = new Bestellung(order1, "notUser", mockBusinessTime);
            order2.setPaymentMethod(Cash.CASH);
            Bestellung bestellung5 = new Bestellung(order2, "otherUser", mockBusinessTime);
            order2.addOrderLine(new Produkt(Money.of(1, EURO), "tit", "besch", "bild"), Quantity.of(3));
            Bestellung bestellung6 = new Bestellung(order2, "otherUser", mockBusinessTime);

            assertNotEquals(bestellung1, new Object());
            assertEquals(bestellung1, bestellung1);
            assertEquals(bestellung1, bestellung3, "produkt1 und produkt3 sind gleich");
            assertNotEquals(bestellung1, bestellung2, "produkt1 und produkt2 sind nicht gleich");
            assertNotEquals(bestellung3, bestellung4);
            assertNotEquals(bestellung2, bestellung5);
            assertNotEquals(bestellung5, bestellung6);
      }

      @Test
      void hashCodeTest() {
            BusinessTime mockBusinessTime = mock(BusinessTime.class);
            Order order1 = new Order(Mockito.mock(UserAccountIdentifier.class), Cash.CASH);
            Order order2 = new Order(Mockito.mock(UserAccountIdentifier.class), new DebitCard("asso", "num", "name", //
                        "add", LocalDateTime.now(), LocalDateTime.now(), "code", Money.of(1, EURO)));

            Bestellung bestellung1 = new Bestellung(order1, "user", mockBusinessTime);
            Bestellung bestellung2 = new Bestellung(order2, "otherUser", mockBusinessTime);
            Bestellung bestellung3 = new Bestellung(order1, "user", mockBusinessTime);
            Bestellung bestellung4 = new Bestellung(order2, "user", mockBusinessTime);

            assertEquals(bestellung1.hashCode(), bestellung3.hashCode(), "hashCodes müssen gleich sein");
            assertNotEquals(bestellung1.hashCode(), bestellung2.hashCode(), "hashCodes müssen unterschiedlich sein");
            assertNotEquals(bestellung3.hashCode(), bestellung4.hashCode());
      }
}
