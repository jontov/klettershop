package kletterverein.verleih;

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
  

    public ItemManagement(VerleihKatalog verleihKatalog, UniqueInventory<UniqueInventoryItem> inventory) {
        Assert.notNull(verleihKatalog, "Verleihkatalog must not be null!");
        Assert.notNull(inventory, "Inventory must not be null!");
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;
    }

    public String addItem(Item item) {
        if (!verleihKatalog.existsByName(item.getName())) {
            // Speichern des Artikels im Katalog.
            verleihKatalog.save(item);

            UniqueInventoryItem inventoryItem = new UniqueInventoryItem(item, Quantity.of(item.getAvailableQuantity()));
            inventory.save(inventoryItem);
    
            return "success";
    } else {
        return "exists";
    }
    }
    

    public void deleteItem(ProductIdentifier productId) {
        Optional<Item> product = verleihKatalog.findById(productId);

        if (product.isPresent()) {

            Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(product.get());

            if (inventoryItem.isPresent()) {
                inventory.delete(inventoryItem.get());
            }

            verleihKatalog.deleteById(productId);
        } else {
            throw new IllegalStateException("Product with ID " + productId + " was not found.");
        }
    }

    public void updateItem(ProductIdentifier productId, String name, String description, String image, int availableQuantity) {
        Optional<Item> existingItem = verleihKatalog.findById(productId);

        if (existingItem.isPresent()) {
            Item item = existingItem.get();
    
            item.setName(name);
            item.setDescription(description);
            item.setImage(image);
    
            int currentQuantityInCatalog = item.getAvailableQuantity();
            item.setAvailableQuantity(availableQuantity);
            verleihKatalog.save(item);
    
            Optional<UniqueInventoryItem> inventoryItemOpt = inventory.findByProduct(item);
            if (inventoryItemOpt.isPresent()) {
                UniqueInventoryItem inventoryItem = inventoryItemOpt.get();
                int quantityDifference = availableQuantity - currentQuantityInCatalog;

                if (quantityDifference > 0) {
                    inventoryItem.increaseQuantity(Quantity.of(quantityDifference));
                } else if (quantityDifference < 0) {
                    inventoryItem.decreaseQuantity(Quantity.of(Math.abs(quantityDifference)));
                }
                inventory.save(inventoryItem);
            }
        } else {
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