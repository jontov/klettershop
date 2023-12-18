package kletterverein.verleih;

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
public class InventarController {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final VerleihKatalog verleihKatalog;
    @Autowired
    private ItemManagement itemManagement;

    public InventarController(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihKatalog,
            ItemManagement itemManagement) {
        this.inventory = inventory;
        this.verleihKatalog = verleihKatalog;
        this.itemManagement = itemManagement;
    }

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

    @GetMapping("/add-item-form")
    @PreAuthorize("hasRole('VERLEIHMANAGER') || hasRole('ADMIN')")
    public String showAddItemForm() {
        return "verleihformular";
    }

    @PostMapping("/additem")
    public String addItem(@RequestParam String name, @RequestParam String description,
            @RequestParam String image, @RequestParam int availableQuantity, Model model) {
        String result = itemManagement.addItem(new Item(name, description, image, availableQuantity));
        model.addAttribute("addItemStatus", result);
        return "verleihformular";
    }

    @PostMapping("/deleteitem")
    public String deleteItem(@RequestParam("productId") ProductIdentifier productId) {
        itemManagement.deleteItem(productId);
        return "redirect:/verleihstock";
    }

    @PostMapping("/edititem")
    public String editItem(@RequestParam("productId") ProductIdentifier productId,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String image,
            @RequestParam int availableQuantity) {
        itemManagement.updateItem(productId, name, description, image, availableQuantity);
        return "redirect:/verleihstock";
    }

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
