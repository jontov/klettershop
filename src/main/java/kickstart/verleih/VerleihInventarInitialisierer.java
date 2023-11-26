package kickstart.verleih;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import kickstart.verleih.VerleihKatalog;

@Component
@Order(20)
public class VerleihInventarInitialisierer implements DataInitializer {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final VerleihKatalog verleihKatalog;
    
    // Constructor that initializes inventory and verleihKatalog, ensuring they are not null.
    VerleihInventarInitialisierer(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihkatalog) {
        Assert.notNull(inventory, "Inventory must not be null!");
        Assert.notNull(verleihkatalog, "VerleihKatalog must not be null!");
        this.inventory = inventory;
        this.verleihKatalog = verleihkatalog;
    }

    // Overridden initialize method from DataInitializer interface.
    @Override
    public void initialize() {
        // Iterates over each item in the verleihKatalog.
        verleihKatalog.findAll().forEach(item -> {
            // Checks if the item is already in the inventory.
            if (inventory.findByProduct(item).isEmpty()) {
                // If not in the inventory, adds it with a default quantity of 10.
                inventory.save(new UniqueInventoryItem(item, Quantity.of(10)));
            }
        });
    }
}


