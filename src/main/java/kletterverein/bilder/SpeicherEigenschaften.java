package kletterverein.bilder;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * speichert Location, in der die Bilder gespeichert werden,
 * wird von SalesPoint initialisiert, vom Repository verwendet
 * @since 3.0
 */
@ConfigurationProperties("bilder")
public class SpeicherEigenschaften {
      private String location = "src/main/resources/static/resources/img";

      public String getLocation(){
            return location;
      }

      public void setLocation(String location){
            this.location = location;
      }
}
