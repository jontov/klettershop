package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ShopIbanTest {
      @Test
      void KonstruktorTest(){
            ShopIban shopIban = new ShopIban("iban");
            assertEquals("iban", shopIban.getIban());
      }

      @Test
      void setIbanTest(){
            ShopIban shopIban = new ShopIban("iban");
            shopIban.setIban("newIban");
            assertEquals("newIban", shopIban.getIban());
      }
}
