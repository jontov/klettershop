package kletterverein.verleih;

import org.salespointframework.time.BusinessTime;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

@Service
public class ItemManagement {

    private final VerleihKatalog verleihKatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final AusleihenRepository ausleihenRepository;
    @Autowired
    private BusinessTime businessTime;

    public ItemManagement(VerleihKatalog verleihKatalog,
            UniqueInventory<UniqueInventoryItem> inventory,
            AusleihenRepository ausleihenRepository, BusinessTime businessTime) {
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;
        this.ausleihenRepository = ausleihenRepository;
        this.businessTime = businessTime;
    }

    public boolean borrowItem(ProductIdentifier itemId, int quantity, UserAccount userAccount, int ausleihdauer) {
        if (!canBorrowMoreItems(userAccount)) {
            return false;
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        Optional<Item> itemOptional = verleihKatalog.findById(itemId);
        if (itemOptional.isPresent() && quantity > 0) {
            Item item = itemOptional.get();
            Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
            if (inventoryItem.isPresent()
                    && inventoryItem.get().getQuantity().isGreaterThanOrEqualTo(Quantity.of(quantity))) {
                inventoryItem.get().decreaseQuantity(Quantity.of(quantity));
                inventory.save(inventoryItem.get());

                item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
                verleihKatalog.save(item);

                LocalDateTime currentTime = businessTime.getTime();
                Ausleihe ausleihe = new Ausleihe(currentTime, null, item, quantity, ausleihdauer);

                ausleihe.setUserAccount(userAccount);
                ausleihenRepository.save(ausleihe);
                return true;
            }
        }
        return false;
    }

    public boolean returnItem(Long ausleiheId) {
        Optional<Ausleihe> ausleiheOptional = ausleihenRepository.findById(ausleiheId);
        if (ausleiheOptional.isPresent()) {
            Ausleihe ausleihe = ausleiheOptional.get();
            if (ausleihe.getRueckgabeDatum() == null) {
                Item item = ausleihe.getItem();
                int quantity = ausleihe.getQuantity();
               

                Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
                if (inventoryItem.isPresent()) {
                    inventoryItem.get().increaseQuantity(Quantity.of(quantity));
                    inventory.save(inventoryItem.get());

                    item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
                    verleihKatalog.save(item);
                    LocalDateTime currentTime = businessTime.getTime();
                    ausleihe.setRueckgabeDatum(currentTime);
                    ausleihenRepository.save(ausleihe);
                    return true;
                }
            }
        }
        return false;
    }

    private static final int MAX_DIFFERENT_ITEMS_PER_USER = 2;

    public boolean canBorrowMoreItems(UserAccount userAccount) {
        List<Ausleihe> currentLoans = ausleihenRepository.findByUserAccount(userAccount);
        long countActiveLoans = currentLoans.stream()
                .filter(ausleihe -> ausleihe.getRueckgabeDatum() == null)
                .count();
        return countActiveLoans < MAX_DIFFERENT_ITEMS_PER_USER;
    }

    public String addItem(Item item) {
        if (!verleihKatalog.existsByName(item.getName())) {
            verleihKatalog.save(item);

            UniqueInventoryItem inventoryItem = new UniqueInventoryItem(item, Quantity.of(item.getAvailableQuantity()));
            inventory.save(inventoryItem);

            return "success";
        } else {
            return "exists";
        }
    }

    public void deleteItem(ProductIdentifier productId) {
        Optional<Item> productOpt = verleihKatalog.findById(productId);
        if (!productOpt.isPresent()) {
            throw new IllegalStateException("Product with ID " + productId + " was not found.");
        }

        Item product = productOpt.get();

        List<Ausleihe> activeBorrowings = ausleihenRepository.findByItemAndRueckgabeDatumIsNull(product);
        if (!activeBorrowings.isEmpty()) {
            throw new IllegalStateException("Cannot delete item, it is currently borrowed.");
        }

        inventory.findByProduct(product).ifPresent(inventory::delete);
        verleihKatalog.deleteById(productId);
    }

    public void updateItem(ProductIdentifier productId, String name, String description, String image,
            int availableQuantity) {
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

    public Streamable<UniqueInventoryItem> findAllInInventory() {
        return inventory.findAll();
    }

}