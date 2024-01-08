package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ShopInventarTests {
      private ShopFormular shopFormular = new ShopFormular("titel", "beschreibung", "bild", 1, 1);

      @Test
      void KonstruktorTest(){
            assertEquals("titel", shopFormular.getTitel());
            assertEquals("beschreibung", shopFormular.getBeschreibung());
            assertEquals("bild", shopFormular.getBild());
            assertEquals(1, shopFormular.getPreis());
            assertEquals(1, shopFormular.getQuantity());
      }

      @Test
      void setTitelTest(){
            shopFormular.setTitel("newTitel");
            assertEquals("newTitel", shopFormular.getTitel());
      }

      @Test
      void setBeschreibungTest(){
            shopFormular.setBeschreibung("newBeschreibung");
            assertEquals("newBeschreibung", shopFormular.getBeschreibung());
      }

      @Test
      void setBildTest(){
            shopFormular.setBild("newBild");
            assertEquals("newBild", shopFormular.getBild());
      }

      @Test
      void setPreisTest(){
            shopFormular.setPreis(1.05);
            assertEquals(1.05, shopFormular.getPreis());
      }
}