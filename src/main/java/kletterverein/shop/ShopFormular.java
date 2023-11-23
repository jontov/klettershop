package kletterverein.shop;

import static org.salespointframework.core.Currencies.*;

import java.math.BigDecimal;

import org.javamoney.moneta.Money;
import org.salespointframework.quantity.Quantity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

class ShopFormular {
      @NotEmpty @NotNull
      private final String titel;
      @NotEmpty @NotNull
      private final String beschreibung;
      @NotEmpty @NotNull
      private final String bild;
      @NotEmpty @Positive
      private final Money preis;
      @NotEmpty @Positive
      private final Quantity quantity;

      public ShopFormular(String titel, String beschreibung, String bild, BigDecimal euroPreis, double menge) {
            this.titel = titel;
            this.beschreibung = beschreibung;
            this.bild = bild;
            this.preis = Money.of(euroPreis, EURO);
            this.quantity = Quantity.of(menge);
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

      public Money getPreis() {
            return preis;
      }

      public Quantity getQuantity() {
            return quantity;
      }

      
}