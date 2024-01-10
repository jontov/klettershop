package kletterverein.shop;

import jakarta.validation.constraints.NotEmpty;

/**
 * dient zur Anzeige der Iban im Warenkorb.
 * Da die Iban aber auch im Warenkorb verändert werden kann,
 * reicht kein einfacher String aus, sondern die Iban muss in dieser Klasse geschachtelt sein
 * @since 2.0
 */
public class ShopIban {
      @NotEmpty private String iban;

      public ShopIban(String iban) {
            this.iban = iban;
      }

      public String getIban() {
            return iban;
      }

      public void setIban(String iban) {
            this.iban = iban;
      }
      
}
