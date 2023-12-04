package kickstart.verleih;

import java.util.Optional;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import com.mysema.commons.lang.Assert;

@Service
public class ItemManagement {

    
    private final VerleihKatalog verleihKatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
  

    // Constructor for initializing with the item catalog and inventory.
    public ItemManagement(VerleihKatalog verleihKatalog, UniqueInventory<UniqueInventoryItem> inventory) {
        Assert.notNull(verleihKatalog, "Verleihkatalog must not be null!");
        Assert.notNull(inventory, "Inventory must not be null!");
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;
    }



    // Method to add a new item to the catalog and inventory.
    public String addItem(Item item) {
        if (!verleihKatalog.existsByName(item.getName())) {
            // Speichern des Artikels im Katalog.
            verleihKatalog.save(item);
    
            // Erstellen und Speichern des Artikels im Inventory.
            UniqueInventoryItem inventoryItem = new UniqueInventoryItem(item, Quantity.of(item.getAvailableQuantity()));
            inventory.save(inventoryItem);
    
            return "success";
    } else {
        return "exists";
    }
    }
    

    // Method to delete an item from the catalog and inventory using its product
    // identifier.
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

    public void updateItem(ProductIdentifier productId, String name, String description, String image, int availableQuantity) {
        // Retrieve the existing item from the catalog.
        Optional<Item> existingItem = verleihKatalog.findById(productId);
    
        // Check if the item exists.
        if (existingItem.isPresent()) {
            Item item = existingItem.get();
    
            // Aktualisieren Sie den Namen, die Beschreibung und das Bild des Artikels.
            item.setName(name);
            item.setDescription(description);
            item.setImage(image);
    
            int currentQuantityInCatalog = item.getAvailableQuantity();
            item.setAvailableQuantity(availableQuantity);
            // Save the updated item back to the catalog.
            verleihKatalog.save(item);
    
            // Update the corresponding item in the inventory.
            Optional<UniqueInventoryItem> inventoryItemOpt = inventory.findByProduct(item);
            if (inventoryItemOpt.isPresent()) {
                UniqueInventoryItem inventoryItem = inventoryItemOpt.get();
                int quantityDifference = availableQuantity - currentQuantityInCatalog;
    
                // Adjust the quantity in the inventory.
                if (quantityDifference > 0) {
                    inventoryItem.increaseQuantity(Quantity.of(quantityDifference));
                } else if (quantityDifference < 0) {
                    inventoryItem.decreaseQuantity(Quantity.of(Math.abs(quantityDifference)));
                }
                // Save the updated inventory item.
                inventory.save(inventoryItem);
            }
        } else {
            // Throw an exception if the item is not found.
            throw new IllegalStateException("Product with ID " + productId + " was not found.");
        }
    }
    

     public Streamable<UniqueInventoryItem> findAllInInventory(){
            return inventory.findAll();
      }

      public Optional<Item> findProduktAusKatalog(ProductIdentifier id){
        return verleihKatalog.findById(id);
  }

}
