package kletterverein.shop;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Formular, womit ein neues UniqueShopInventarItem und zugehöriges Produkt erstellt werden kann.
 * Es findet ebenfalls Anwendung in der Option "Bearbeiten" eines Produktes.
 * @since 1.3
 */
public class ShopFormular {
      @NotEmpty
      private String titel;
      @NotEmpty
      private String beschreibung;
      @NotEmpty
      private String bild;
      @NotNull @Positive
      private Number preis;
      @NotNull @PositiveOrZero
      private Integer quantity;

      public ShopFormular(String titel, String beschreibung, String bild, Number preis, Integer quantity) {
            this.titel = titel;
            this.beschreibung = beschreibung;
            this.bild = bild;
            this.preis = preis;
            this.quantity = quantity;
      }

      public String getTitel() {
            return titel;
      }

      public String getBeschreibung() {
            return beschreibung;
      }

      public String getBild() {
            return bild;
      }

      public Number getPreis() {
            return preis;
      }

      public Integer getQuantity() {
            return quantity;
      }

      public void setTitel(String titel) {
            this.titel = titel;
      }

      public void setBeschreibung(String beschreibung) {
            this.beschreibung = beschreibung;
      }

      public void setBild(String bild) {
            this.bild = bild;
      }

      public void setPreis(Number preis) {
            this.preis = preis;
      }

      public void setQuantity(Integer quantity) {
            this.quantity = quantity;
      } 
}