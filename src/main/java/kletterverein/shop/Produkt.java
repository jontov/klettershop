package kletterverein.shop;

import static org.salespointframework.core.Currencies.EURO;

import jakarta.persistence.Entity;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.util.Assert;

/**
 * Entität, die Informationen zu einem Produkt des Katalogs speichert
 * @since 1.0
 */
@Entity
public class Produkt extends Product {

	private String beschreibung;
	private String bild;
      private float preisvalue;

      @SuppressWarnings({"unused", "deprecation"})
      private Produkt(){}

	public Produkt(Money preis, String titel, String beschreibung, String bild) throws IllegalArgumentException{
            // super-Konstruktor mit Standard-Werten aufrufen, damit nicht sofort Exception geworfen wird
            // könnte auch weg, aber dann wird "deprecated" Fehler angezeigt
            super("titel", Money.of(1, EURO));
            Assert.hasText(titel, "titel darf nicht null oder leer sein");
            Assert.notNull(preis, "preis darf nicht null sein");
            setName(titel);
            setPrice(preis);
            Assert.isTrue(preis.isPositive(), "preis muss positiv sein");
            Assert.hasText(bild, "bild darf nicht null oder leer sein");
            Assert.hasText(beschreibung, "beschreibung darf nicht null oder leer sein");

		this.beschreibung = beschreibung;
		this.bild = bild;
            preisvalue = getPrice().getNumber().floatValue();
	}

	public String getBeschreibung() {
		return beschreibung;
	}

	public String getBild() {
		return bild;
	}

      public String getTitel(){
            return this.getName();
      }

      public String getPreis(){
            return this.getPrice().toString();
      }

      public float getPreisvalue(){
            return preisvalue;
      }

      @Override
      public int hashCode() {
            final int prime = 31;
            int result = getTitel().hashCode();
            result = prime * result + beschreibung.hashCode();
            result = prime * result + bild.hashCode();
            result = prime * result + getPreis().hashCode();
            return result;
      }

      @Override
      public boolean equals(Object obj) {
            if (this == obj){
                  return true;
            }
            if (obj instanceof Produkt){
                  Produkt other = (Produkt) obj;
                  if(getTitel().equals(other.getTitel()) && beschreibung.equals(other.getBeschreibung())//
                        && bild.equals(other.getBild()) && getPrice().equals(other.getPrice())){
                        return true;
                  }
            }
            return false;
      }

      public void setBeschreibung(String beschreibung) {
            this.beschreibung = beschreibung;
      }

      public void setBild(String bild) {
            this.bild = bild;
      }

      @Override
      public int compareTo(Product other) {
            return getPrice().compareTo(other.getPrice());
      }

      @Override
      public Product setPrice(MonetaryAmount price) {
            super.setPrice(price);
            preisvalue = getPrice().getNumber().floatValue();
            return this;
      }
}
