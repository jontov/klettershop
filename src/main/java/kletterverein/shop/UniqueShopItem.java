package kletterverein.shop;

import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;

import jakarta.persistence.Entity;

@Entity
public class UniqueShopItem extends UniqueInventoryItem {

      private UniqueShopItem(){
            super(new Produkt(Money.of(1, EURO), "titel", "beschreibung", "bild"), Quantity.of(0));
      }

      UniqueShopItem(Produkt produkt, Quantity quantity){
            super(produkt, quantity);
      }
}
