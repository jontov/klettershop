package kletterverein.shop.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.salespointframework.core.Currencies.EURO;

import java.util.List;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopInventar;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.UniqueShopInventarItem;

@SpringBootTest
@TestInstance(Lifecycle.PER_CLASS)
class ShopInventarUnitTest {
      @Autowired
      private ShopInventar shopInventar;
      @Autowired
      private ShopKatalog shopKatalog;
      private UniqueShopInventarItem item1;
      private UniqueShopInventarItem item2;
      private UniqueShopInventarItem item3;

      @BeforeAll
      void setUp(){
            shopInventar.deleteAll();
            shopKatalog.deleteAll();

            Produkt produkt1 = new Produkt(Money.of(10, EURO), "lowQuantity", "beschreibung1", "bild1");
            Produkt produkt2 = new Produkt(Money.of(20, EURO), "higherQuantity", "beschreibung2", "bild2");
            Produkt produkt3 = new Produkt(Money.of(30, EURO), "highestQuantity", "beschreibung3", "bild3");
            item1 = shopInventar.save(new UniqueShopInventarItem(shopKatalog.save(produkt1), Quantity.of(1)));
            item2 = shopInventar.save(new UniqueShopInventarItem(shopKatalog.save(produkt2), Quantity.of(10)));
            item3 = shopInventar.save(new UniqueShopInventarItem(shopKatalog.save(produkt3), Quantity.of(100)));
      }

      @Test
      void findSortedByMengeTestDescending(){
            List<UniqueShopInventarItem> result = shopInventar.findSortedByMenge(true).toList();
            assertEquals(3, result.size());
            assertEquals(item3, result.get(0));
            assertEquals(item2, result.get(1));
            assertEquals(item1, result.get(2));
      }

      @Test
      void findSortedByMengeTestAscending(){
            List<UniqueShopInventarItem> result = shopInventar.findSortedByMenge(false).toList();
            assertEquals(3, result.size());
            assertEquals(item1, result.get(0));
            assertEquals(item2, result.get(1));
            assertEquals(item3, result.get(2));
      }
}