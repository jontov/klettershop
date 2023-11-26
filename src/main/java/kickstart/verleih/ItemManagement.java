package kickstart.verleih;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;


@Service
public class ItemManagement {

    // Dependencies for item catalog and inventory management.
    private final VerleihKatalog verleihKatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    
    // Constructor for initializing with the item catalog and inventory.
    public ItemManagement(VerleihKatalog verleihKatalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;
    }

    // Method to add a new item to the catalog and inventory.
    public void addItem(Item item) {
        // Save the item to the catalog
		if (!verleihKatalog.existsByName(item.getName())) {
        verleihKatalog.save(item);
    
        // Create and save a corresponding inventory item with the initial quantity.
        UniqueInventoryItem inventoryItem = new UniqueInventoryItem(item, Quantity.of(item.getAvailableQuantity()));
        inventory.save(inventoryItem); }
		else {
			throw new IllegalStateException("Product with the name: " + item.getName() + "is already added");
		}
	}

    // Method to delete an item from the catalog and inventory using its product identifier.
    public void deleteItem(ProductIdentifier productId) {
        // Retrieve the product from the catalog.
        Optional<Item> product = verleihKatalog.findById(productId);
        
        // Check if the product exists.
        if (product.isPresent()) {
            // Try to find the corresponding inventory item.
            Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(product.get());
        
            // If the inventory item exists, delete it from the inventory.
            if (inventoryItem.isPresent()) {
                inventory.delete(inventoryItem.get());
            }
        
            // Remove the item from the catalog.
            verleihKatalog.deleteById(productId);
        } else {
            // Throw an exception if the product is not found.
            throw new IllegalStateException("Product with ID " + productId + " was not found.");
        }  
    }

    // Method to update an existing item's details in the catalog and inventory.
    public void updateItem(ProductIdentifier productId, String name, String description, String image, int availableQuantity) {
        // Retrieve the existing item from the catalog.
        Optional<Item> existingItem = verleihKatalog.findById(productId);
    
        // Check if the item exists.
        if (existingItem.isPresent()) {
            Item item = existingItem.get();
            // Update the item's details.
            item.setName(name);
            item.setDescription(description);
            item.setImage(image);
            item.setAvailableQuantity(availableQuantity);
            // Save the updated item back to the catalog.
            verleihKatalog.save(item);
    
            // Update the corresponding item in the inventory.
            Optional<UniqueInventoryItem> inventoryItemOpt = inventory.findByProduct(item);
            if (inventoryItemOpt.isPresent()) {
                UniqueInventoryItem inventoryItem = inventoryItemOpt.get();
    
                // Delete the old inventory item.
                inventory.delete(inventoryItem);
    
                // Create a new inventory item with the updated quantity and save it.
                UniqueInventoryItem newInventoryItem = new UniqueInventoryItem(item, Quantity.of(availableQuantity));
                inventory.save(newInventoryItem);
            }
        } else {
            // Throw an exception if the item is not found.
            throw new IllegalStateException("Product with ID " + productId + " was not found.");
        }
    }

}
