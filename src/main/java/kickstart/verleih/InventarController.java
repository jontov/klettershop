package kickstart.verleih;


import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;




@Controller
class InventarController {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final VerleihKatalog verleihKatalog;  // Inject VerleihKatalog here
    @Autowired
    private ItemManagement itemManagement;

 

    InventarController(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihKatalog) {
        this.inventory = inventory;
        this.verleihKatalog = verleihKatalog;  // Initialize the injected VerleihKatalog
    }

    @GetMapping("/stock")
    String stock(Model model) {
    
        model.addAttribute("stock", inventory.findAll());
        model.addAttribute("verleihKatalog", verleihKatalog.findAll());  // Add the VerleihKatalog to the model
        return "stock";
    }

    @GetMapping("/add-item-form")
    public String showAddItemForm() {
        
        return "verleihformular"; 
    }
    
    @PostMapping("/additem")
    public String addItem(@RequestParam String name, @RequestParam String description, @RequestParam String image,
                      @RequestParam int availableQuantity) {
        itemManagement.addItem(new Item(name, description, image, availableQuantity));
        return "redirect:/stock"; 
    }
}    


