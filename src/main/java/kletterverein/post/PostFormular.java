package kletterverein.post;

import java.time.LocalDate;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PostFormular {
      @NotEmpty
      private final String titel;
      @NotEmpty
      private final String inhalt;
      @NotNull
      private final LocalDate datum;

      public PostFormular(String titel, String inhalt, LocalDate datum){
            this.titel = titel;
            this.inhalt = inhalt;
            this.datum = datum;
      }

      public String getTitel() {
            return titel;
      }

      public String getInhalt() {
            return inhalt;
      }

      public LocalDate getDatum() {
            return datum;
      }
}
