package kletterverein.shop;

import static org.salespointframework.core.Currencies.EURO;
import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import jakarta.persistence.Entity;

/**
 * ist ein UniqueInventoryItem in einer neuen Klasse
 * wird genutzt, damit die Inventare von Shop und Verleih sich nicht mehr vermischen
 * @since 1.4
 */
@Entity
public class UniqueShopInventarItem extends UniqueInventoryItem {

      private UniqueShopInventarItem(){
            super(new Produkt(Money.of(1, EURO), "titel", "beschreibung", "bild"), Quantity.of(0));
      }

      public UniqueShopInventarItem(Produkt produkt, Quantity quantity){
            super(produkt, quantity);
      }

      /**
       * wurde angepasst, damit nicht mehr aufgrund eines Identifiers zwischen Produkten unterschieden wird
       */
      @Override
      public boolean equals(Object obj) {
            if(obj == this){
                  return true;
            }
            if(obj instanceof UniqueShopInventarItem){
                  UniqueInventoryItem other = (UniqueShopInventarItem) obj;
                  return getProduct().equals(other.getProduct()) && getQuantity().equals(other.getQuantity());
            }
            return false;
      }

      @Override
      public int hashCode(){
            final int prime = 31;
            int result = getProduct().hashCode();
            result = prime * result + getQuantity().getAmount().intValue();
            return result;
      }
}
