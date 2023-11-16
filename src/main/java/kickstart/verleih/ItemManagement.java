package kickstart.verleih;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;

@Service
public class ItemManagement {

    private final VerleihKatalog verleihKatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    

    public ItemManagement(VerleihKatalog verleihKatalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;
    }

    public void addItem(Item item) {
        // Artikel zum Katalog hinzufügen
        verleihKatalog.save(item);
    
        // Artikel zum Inventory hinzufügen
        UniqueInventoryItem inventoryItem = new UniqueInventoryItem(item, Quantity.of(item.getAvailableQuantity()));
        inventory.save(inventoryItem);
    }

     
}
