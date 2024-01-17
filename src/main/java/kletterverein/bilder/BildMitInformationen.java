package kletterverein.bilder;

/**
 * speichert die Informationen eines Bildes,
 * wird verwendet, um die Informationen eines Bildes auf der Website anzuzeigen
 */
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

      @Override
      public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + locationZumDownload.hashCode();
            result = prime * result + dateiName.hashCode();
            return result;
      }

      @Override
      public boolean equals(Object obj) {
            if (this == obj){
                  return true;
            }
            if(obj instanceof BildMitInformationen){
                  BildMitInformationen other = (BildMitInformationen) obj;
                  return dateiName.equals(other.getDateiName()) &&//
                        locationZumDownload.equals(other.getLocationZumDownload());
            }
            return false;
      }
}