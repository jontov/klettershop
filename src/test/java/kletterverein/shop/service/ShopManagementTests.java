package kletterverein.shop.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.quantity.Quantity;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;
import kletterverein.shop.UniqueShopInventarItem;
import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopFormular;
import kletterverein.shop.ShopInventar;

@ExtendWith(MockitoExtension.class)
class ShopManagementTests {
      
      @Mock
      private ShopKatalog shopKatalog;
      @Mock
      private ShopInventar shopInventar;
      @Mock
      private MitgliederManagement mitgliederManagement;

      @InjectMocks
      private ShopManagement management;

      @Test
      void canCreateProdukt(){
            ShopFormular formular = new ShopFormular("titel", "beschreibung", "bild", 1, 1);
            Produkt produkt = new Produkt(Money.of(1, EURO), "titel", "beschreibung", "bild");
            UniqueShopInventarItem item = new UniqueShopInventarItem(produkt, Quantity.of(1));
            when(shopKatalog.save(produkt)).thenReturn(produkt);
            when(shopInventar.save(new UniqueShopInventarItem(produkt, Quantity.of(1)))).thenReturn(item);
            UniqueShopInventarItem result = management.createProdukt(formular);
            assertNotNull(result);
      }
}
