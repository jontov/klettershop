package kletterverein.shop;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;

@Entity
public class Produkt extends org.salespointframework.catalog.Product {

	private String beschreibung;
	private String bild;

      @SuppressWarnings({"unused", "deprecation"})
      private Produkt(){}

	public Produkt(Money preis, String titel, String beschreibung, String bild){
		super(titel, preis);
		this.beschreibung = beschreibung;
		this.bild = bild;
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

      

      @Override
      public int hashCode() {
            final int prime = 31;
            int result = super.hashCode();
            result = prime * result + ((beschreibung == null) ? 0 : beschreibung.hashCode());
            result = prime * result + ((bild == null) ? 0 : bild.hashCode());
            return result;
      }

      @Override
      public boolean equals(Object obj) {
            if (this == obj)
                  return true;
            if (!super.equals(obj))
                  return false;
            if (getClass() != obj.getClass())
                  return false;
            Produkt other = (Produkt) obj;
            if (beschreibung == null) {
                  if (other.beschreibung != null)
                        return false;
            } else if (!beschreibung.equals(other.beschreibung))
                  return false;
            if (bild == null) {
                  if (other.bild != null)
                        return false;
            } else if (!bild.equals(other.bild))
                  return false;
            return true;
      }

      public void setBeschreibung(String beschreibung) {
            this.beschreibung = beschreibung;
      }

      public void setBild(String bild) {
            this.bild = bild;
      }
}
