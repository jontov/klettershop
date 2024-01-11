package kletterverein.bilder;

public class BildMitInformationen {
      private final String locationZumDownload;
      private final String locationZumAnzeigen;
      private final String dateiName;

      public BildMitInformationen(String locationZumDownload, String dateiName) {
            this.locationZumDownload = locationZumDownload;
            this.dateiName = dateiName;
            locationZumAnzeigen = "/resources/img/"+dateiName;
      }

      public String getLocationZumDownload() {
            return locationZumDownload;
      }

      public String getLocationZumAnzeigen() {
            return locationZumAnzeigen;
      }

      public String getDateiName() {
            return dateiName;
      }
}