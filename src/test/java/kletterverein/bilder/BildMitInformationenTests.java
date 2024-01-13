package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class BildMitInformationenTests {
      @Test
      void KonstruktorTest(){
            BildMitInformationen bildMitInformationen = new BildMitInformationen("locationZumDownload", "dateiName");
            assertEquals("locationZumDownload", bildMitInformationen.getLocationZumDownload());
            assertEquals("dateiName", bildMitInformationen.getDateiName());
            assertEquals("/resources/img/dateiName", bildMitInformationen.getLocationZumAnzeigen());
      }

      @Test
      void equalsTest(){
            BildMitInformationen bildMitInformationen1 = new BildMitInformationen("locationZumDownload1", "dateiName1");
            BildMitInformationen bildMitInformationen2 = new BildMitInformationen("locationZumDownload2", "dateiName2");
            BildMitInformationen bildMitInformationen3 = new BildMitInformationen("locationZumDownload1", "dateiName1");
            BildMitInformationen bildMitInformationen4 = new BildMitInformationen("locationZumDownload1", "dateiName4");
            
            assertNotEquals(bildMitInformationen2, new Object());
            assertEquals(bildMitInformationen1, bildMitInformationen3);
            assertNotEquals(bildMitInformationen2, bildMitInformationen3);
            assertNotEquals(bildMitInformationen3, bildMitInformationen4);
      }

      @Test
      void hashCodeTest(){
            BildMitInformationen bildMitInformationen1 = new BildMitInformationen("locationZumDownload1", "dateiName1");
            BildMitInformationen bildMitInformationen2 = new BildMitInformationen("locationZumDownload2", "dateiName2");
            BildMitInformationen bildMitInformationen3 = new BildMitInformationen("locationZumDownload1", "dateiName1");

            assertEquals(bildMitInformationen1.hashCode(), bildMitInformationen3.hashCode());
            assertNotEquals(bildMitInformationen2.hashCode(), bildMitInformationen3.hashCode());

      }
}
