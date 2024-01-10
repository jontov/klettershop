package kletterverein.post;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PostTests{
      @Test
      void KonstruktorTest(){
            Post post = new Post("<titel>", "<inhalt>", "<bild>", LocalDate.of(2000, 1, 1));
            assertEquals("<titel>", post.getTitel());
            assertEquals("<inhalt>", post.getInhalt());
            assertEquals("<bild>", post.getBild());
            assertEquals(LocalDate.of(2000, 1, 1), post.getDatum());
      }

      @Test
      void getDatumAsStringTest(){
            Post post = new Post("<titel>", "<inhalt>", "<bild>", LocalDate.of(2000, 1, 1));
            assertEquals("1.1.2000", post.getDatumAsString());
      }

      @Test 
      void titelDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Post(null, "<inhalt>", "<bild>", LocalDate.of(2000, 1, 1));
                  fail("Titel darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Name must not be null or empty!", e.getMessage());
            }
            // Test für leer
            try{
                  new Post("", "<inhalt>", "<bild>", LocalDate.of(2000, 1, 1));
                  fail("Titel darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Name must not be null or empty!", e.getMessage());
            }
      }

      @Test 
      void inhaltDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Post("<titel>", null, "<bild>", LocalDate.of(2000, 1, 1));
                  fail("Inhalt darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Inhalt darf nicht null oder leer sein", e.getMessage());
            }
            // Test für leer
            try{
                  new Post("<titel>", "", "<bild>", LocalDate.of(2000, 1, 1));
                  fail("Inhalt darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Inhalt darf nicht null oder leer sein", e.getMessage());
            }
      }

      @Test 
      void bildDarfNichtNullOderLeerSein(){
            // Test für null
            try{
                  new Post("<titel>", "<inhalt>", null, LocalDate.of(2000, 1, 1));
                  fail("bild darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Bild darf nicht null oder leer sein", e.getMessage());
            }
            // Test für leer
            try{
                  new Post("<titel>", "<inhalt>", "", LocalDate.of(2000, 1, 1));
                  fail("bild darf nicht leer sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Bild darf nicht null oder leer sein", e.getMessage());
            }
      }

      @Test 
      void datumDarfNichtNullSein(){
            try{
                  new Post("<titel>", "<inhalt>", "<bild>", null);
                  fail("Datum darf nicht null sein");
            }
            catch (IllegalArgumentException e){
                  assertEquals("Datum darf nicht null sein", e.getMessage());
            }
      }

      @Test
      void equalsTesten(){
            Post post1 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2001, 1, 1));
            Post post2 = new Post("titel2", "inhalt2", "bild2", LocalDate.of(2002, 1, 1));
            Post post3 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2001, 1, 1));
            Post post4 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2000, 1, 1));
            Post post5 = new Post("titel1", "inhalt1", "bild3", LocalDate.of(2000, 1, 1));
            Post post6 = new Post("titel1", "inhalt3", "bild3", LocalDate.of(2000, 1, 1));

            assertNotEquals(post1, new Object());
            assertEquals(post1,post3, "post1 und post3 sind gleich");
            assertNotEquals(post1, post2, "post1 und post2 sind nicht gleich");
            assertNotEquals(post3, post4);
            assertNotEquals(post4, post5);
            assertNotEquals(post5, post6);
      }

      @Test
      void hashCodeTesten(){
            Post post1 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2001, 1, 1));
            Post post2 = new Post("titel2", "inhalt2", "bild2", LocalDate.of(2002, 1, 1));
            Post post3 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2001, 1, 1));

            assertEquals(post1.hashCode(), post3.hashCode(), "hashCodes müssen gleich sein");
            assertNotEquals(post2.hashCode(), post3.hashCode(), "hashCodes müssen unterschiedlich sein");
      }
}