package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.salespointframework.quantity.Quantity;

class UniqueShopInventarItemTests {
      
      @Test
      void KonstruktorTest(){
            Produkt produkt = new Produkt(Money.of(1, EURO), "titel1", "beschreibung1", "bild1");
            UniqueShopInventarItem item = new UniqueShopInventarItem(produkt, Quantity.of(1));
            assertEquals(produkt, item.getProduct());
            assertEquals(Quantity.of(1), item.getQuantity());
      }

      @Test
      void equalsTest(){
            Produkt produkt1 = new Produkt(Money.of(1, EURO), "titel1", "beschreibung1", "bild1");
            Produkt produkt2 = new Produkt(Money.of(2, EURO), "titel2", "beschreibung2", "bild2");
            UniqueShopInventarItem item1 = new UniqueShopInventarItem(produkt1, Quantity.of(1));
            UniqueShopInventarItem item2 = new UniqueShopInventarItem(produkt2, Quantity.of(2));
            UniqueShopInventarItem item3 = new UniqueShopInventarItem(produkt1, Quantity.of(1));
            UniqueShopInventarItem item4 = new UniqueShopInventarItem(produkt1, Quantity.of(2));

            assertNotEquals(item2, new Object());
            assertEquals(item1, item3);
            assertNotEquals(item1, item2);
            assertNotEquals(item3, item4);
      }

      @Test
      void hashCodeTest(){
            Produkt produkt1 = new Produkt(Money.of(1, EURO), "titel1", "beschreibung1", "bild1");
            Produkt produkt2 = new Produkt(Money.of(2, EURO), "titel2", "beschreibung2", "bild2");
            UniqueShopInventarItem item1 = new UniqueShopInventarItem(produkt1, Quantity.of(1));
            UniqueShopInventarItem item2 = new UniqueShopInventarItem(produkt2, Quantity.of(2));
            UniqueShopInventarItem item3 = new UniqueShopInventarItem(produkt1, Quantity.of(1));

            assertEquals(item1.hashCode(), item3.hashCode());
            assertNotEquals(item1.hashCode(), item2.hashCode());
      }
}