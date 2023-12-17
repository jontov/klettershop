package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;

class ProduktTests {
      
      @Test
      void KonstruktorTest(){
            Produkt produkt = new Produkt(Money.of(1, EURO), "<titel>", "<beschreibung>", "<bild>");
            assertEquals("<titel>", produkt.getTitel());
            assertEquals("<beschreibung>", produkt.getBeschreibung());
            assertEquals("<bild>", produkt.getBild());
            assertEquals(Money.of(1, EURO), produkt.getPrice());
      }

      @Test
      void getPreisTest(){
            Produkt produkt = new Produkt(Money.of(1, EURO), "<titel>", "<beschreibung>", "<bild>");
            assertEquals("EUR 1.00", produkt.getPreis());
      }

      @Test 
      void titelDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Produkt(Money.of(1, EURO), null, "<beschreibung>", "<bild>");
                  fail("titel darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("titel darf nicht null oder leer sein", e.getMessage());
            }
            // Test für leer
            try{
                  new Produkt(Money.of(1, EURO), "", "<beschreibung>", "<bild>");
                  fail("titel darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("titel darf nicht null oder leer sein", e.getMessage());
            }
      }

      @Test 
      void beschreibungDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Produkt(Money.of(1, EURO), "<titel>", null, "<bild>");
                  fail("beschreibung darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("beschreibung darf nicht null oder leer sein", e.getMessage());
            }
            // Test für leer
            try{
                  new Produkt(Money.of(1, EURO), "<titel>", "", "<bild>");
                  fail("beschreibung darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("beschreibung darf nicht null oder leer sein", e.getMessage());
            }
      }

      @Test 
      void bildDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Produkt(Money.of(1, EURO), "<titel>", "<beschreibung>", null);
                  fail("bild darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("bild darf nicht null oder leer sein", e.getMessage());
            }
            // Test für leer
            try{
                  new Produkt(Money.of(1, EURO), "<titel>", "<beschreibung>", "");
                  fail("bild darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("bild darf nicht null oder leer sein", e.getMessage());
            }
      }

      @Test 
      void preisDarfNichtNullSein(){
            try{
                  new Produkt(null, "<titel>", "<beschreibung>", "<bild>");
                  fail("preis darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("preis darf nicht null sein", e.getMessage());
            }
      }

      @Test
      void preisMussPositivSein(){
            // Test für 0
            try{
                  new Produkt(Money.of(0, EURO), "<titel>", "<beschreibung>", "<bild>");
                  fail("preis darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("preis muss positiv sein", e.getMessage());
            }
            // Test für negativ
            try{
                  new Produkt(Money.of(-1, EURO), "<titel>", "<beschreibung>", "<bild>");
                  fail("preis darf nicht negativ sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("preis muss positiv sein", e.getMessage());
            }
      }

      @Test
      void equalsTesten(){
            Produkt produkt1 = new Produkt(Money.of(3, EURO), "Titel1", "Beschreibung1", "bild1");
            Produkt produkt2 = new Produkt(Money.of(3, EURO), "Titel2", "Beschreibung2", "bild2");
            Produkt produkt3 = new Produkt(Money.of(3, EURO), "Titel1", "Beschreibung1", "bild1");

            assertTrue(produkt1.equals(produkt3), "produkt1 und produkt3 sind gleich");
            assertFalse(produkt1.equals(produkt2), "produkt1 und produkt2 sind nicht gleich");
      }

      @Test
      void hashCodeTesten(){
            Produkt produkt1 = new Produkt(Money.of(3, EURO), "Titel1", "Beschreibung1", "bild1");
            Produkt produkt2 = new Produkt(Money.of(3, EURO), "Titel2", "Beschreibung2", "bild2");
            Produkt produkt3 = new Produkt(Money.of(3, EURO), "Titel1", "Beschreibung1", "bild1");

            assertEquals(produkt1.hashCode(), produkt3.hashCode(), "hashCodes müssen gleich sein");
            assertNotEquals(produkt2.hashCode(), produkt3.hashCode(), "hashCodes müssen unterschiedlich sein");
      }
}

