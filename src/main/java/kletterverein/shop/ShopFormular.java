package kletterverein.shop;

import static org.salespointframework.core.Currencies.*;

import java.math.BigDecimal;

import org.javamoney.moneta.Money;
import org.salespointframework.quantity.Quantity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

class ShopFormular {
      @NotEmpty
      private final String titel;
      @NotEmpty
      private final String beschreibung;
      @NotEmpty
      private final String bild;
      @NotNull @Positive
      private final Number preis;
      @NotNull @PositiveOrZero
      private final Integer quantity;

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
}