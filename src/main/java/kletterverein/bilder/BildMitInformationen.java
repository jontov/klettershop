package kletterverein.bilder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BildMitInformationen {
      private final Pattern pattern = Pattern.compile(".+bilder/(.+)");
      private final String locationZumDownload;
      private final String locationZumAnzeigen;
      private final String dateiName;

      public BildMitInformationen(String locationZumDownload) {
            this.locationZumDownload = locationZumDownload;
            Matcher matcher = pattern.matcher(locationZumDownload);
            if(matcher.find()){
                  dateiName = matcher.group(1);
                  locationZumAnzeigen = "/resources/img/"+dateiName;
            } else{
                  dateiName = locationZumDownload;
                  locationZumAnzeigen = locationZumDownload;
            }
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