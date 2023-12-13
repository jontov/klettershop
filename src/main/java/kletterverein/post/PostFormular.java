package kletterverein.post;

import java.time.LocalDate;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PostFormular {
      @NotEmpty
      private final String titel;
      @NotEmpty
      private final String inhalt;
      @NotEmpty
      private final String bild;
      @NotNull
      private final LocalDate datum;

      public PostFormular(String titel, String inhalt, String bild, LocalDate datum){
            this.titel = titel;
            this.inhalt = inhalt;
            this.bild = bild;
            this.datum = datum;
      }

      public String getTitel() {
            return titel;
      }

      public String getInhalt() {
            return inhalt;
      }

      public String getBild() {
            return bild;
      }

      public LocalDate getDatum() {
            return datum;
      }
}
