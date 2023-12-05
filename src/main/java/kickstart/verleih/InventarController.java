package kickstart.verleih;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

@Controller
class InventarController {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final VerleihKatalog verleihKatalog; // Dependency injection for VerleihKatalog
    @Autowired
    private ItemManagement itemManagement; // Autowired ItemManagement service

    // Constructor for controller, initializes inventory and VerleihKatalog
    InventarController(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihKatalog) {
        this.inventory = inventory;
        this.verleihKatalog = verleihKatalog;
    }

    // Mapping for the verleihstock page, displays inventory and catalog items
    @GetMapping("/verleihstock")
	@PreAuthorize("hasRole('VERLEIHMANAGER') || hasRole('ADMIN')")

    public String stock(Model model) {
        List<UniqueInventoryItem> verleihItems = inventory.findAll().stream()
        .filter(inventoryItem -> inventoryItem.getProduct() instanceof Item 
            && ((Item) inventoryItem.getProduct()).isVerleihItem())
        .collect(Collectors.toList());

        model.addAttribute("verleihstock", verleihItems);
        return "verleihstock";
    }

    // Mapping for displaying the add item form
    @GetMapping("/add-item-form")
    @PreAuthorize("hasRole('VERLEIHMANAGER')")
    public String showAddItemForm() {
        return "verleihformular";
    }

    // Mapping for adding a new item, redirects to verleihstock page after addition
    @PostMapping("/additem")
    public String addItem(@RequestParam String name, @RequestParam String description,
            @RequestParam String image, @RequestParam int availableQuantity, Model model) {
        String result = itemManagement.addItem(new Item(name, description, image, availableQuantity));
        model.addAttribute("addItemStatus", result);
        return "verleihformular"; // Name Ihres Thymeleaf-Templates
    }

    // Mapping for deleting an item, redirects to verleihstock page after deletion
    @PostMapping("/deleteitem")
    public String deleteItem(@RequestParam("productId") ProductIdentifier productId) {
        itemManagement.deleteItem(productId);
        return "redirect:/verleihstock";
    }

    // Mapping for editing an existing item, redirects to verleihstock page after
    // updating
    @PostMapping("/edititem")
    public String editItem(@RequestParam("productId") ProductIdentifier productId,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String image,
            @RequestParam int availableQuantity) {
        itemManagement.updateItem(productId, name, description, image, availableQuantity);
        return "redirect:/verleihstock";
    }

    // Mapping for displaying the edit item form with pre-filled item details
    @GetMapping("/edit-item-form/{productId}")
    public String showEditItemForm(@PathVariable ProductIdentifier productId, Model model) {
        Optional<Item> item = verleihKatalog.findById(productId);
        if (item.isPresent()) {
            model.addAttribute("item", item.get());
            return "verleihformular";
        } else {
            return "redirect:/verleihstock";
        }
    }

}

