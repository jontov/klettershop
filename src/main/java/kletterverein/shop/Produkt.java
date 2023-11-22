package kletterverein.shop;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;

@Entity
public class Produkt extends org.salespointframework.catalog.Product {

	private String beschreibung;
	private String bild;
	private Produkt() {};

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
}
