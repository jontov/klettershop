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
                  if(getTitel().equals(other.getTitel()) && beschreibung.equals(other.getBeschreibung()) && bild.equals(other.getBild())
                              && getPrice().equals(other.getPrice())){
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
}
