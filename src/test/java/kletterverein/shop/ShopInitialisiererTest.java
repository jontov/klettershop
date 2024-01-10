package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.when;
import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;

@ExtendWith(MockitoExtension.class)
class ShopInitialisiererTest {
      @Mock
      ShopManagement shopManagement;

      @Test
      void initializeDoesNothingWhenKatalogNotEmpty(){
            ShopInitialisierer shopInitialisierer = new ShopInitialisierer(shopManagement);
            when(shopManagement.findInInventorySortedByMenge(true)).thenReturn(Streamable.of(//
                  new UniqueShopInventarItem(new Produkt(Money.of(1, EURO), "titel", "beschreibung",//
                  "bild"), Quantity.of(1))));
            assertAll(() -> shopInitialisierer.initialize());
      }
}