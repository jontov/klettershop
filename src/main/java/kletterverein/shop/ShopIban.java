package kletterverein.shop;

import jakarta.validation.constraints.NotEmpty;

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
