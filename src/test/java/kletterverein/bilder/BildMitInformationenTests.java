package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BildMitInformationenTests {
      @Test
      void KonstruktorTest(){
            BildMitInformationen bildMitInformationen = new BildMitInformationen("locationZumDownload", "dateiName");
            assertEquals("locationZumDownload", bildMitInformationen.getLocationZumDownload());
            assertEquals("dateiName", bildMitInformationen.getDateiName());
            assertEquals("/resources/img/dateiName", bildMitInformationen.getLocationZumAnzeigen());
      }
}
