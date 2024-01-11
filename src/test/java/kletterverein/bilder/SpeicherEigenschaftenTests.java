package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SpeicherEigenschaftenTests {
      @Test
      void KonstruktorTest(){
            SpeicherEigenschaften speicherEigenschaften = new SpeicherEigenschaften();
            assertEquals("src/main/resources/static/resources/img", speicherEigenschaften.getLocation());
      }

      @Test
      void setLocationTest(){
            SpeicherEigenschaften speicherEigenschaften = new SpeicherEigenschaften();
            speicherEigenschaften.setLocation("newLocation");
            assertEquals("newLocation", speicherEigenschaften.getLocation());
      }
}
