package kletterverein.shop;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(21)
public class InventarInitialisierer implements DataInitializer {
      private final ShopKatalog katalog;
      private final UniqueInventory<UniqueInventoryItem> inventar;

      InventarInitialisierer(ShopKatalog katalog, UniqueInventory<UniqueInventoryItem> inventar){
            this.katalog = katalog;
            this.inventar = inventar;
      }
      
      @Override
      public void initialize() {
            katalog.findAll().forEach(produkt ->{
                  if(inventar.findByProduct(produkt).isEmpty()){
                        inventar.save(new UniqueInventoryItem(produkt, Quantity.of(10)));
                  }
            });
      }
      
}
