package kickstart.verleih;


import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import java.util.List;


@Controller
class InventarController {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final VerleihKatalog verleihKatalog;  // Inject VerleihKatalog here

    InventarController(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihKatalog) {
        this.inventory = inventory;
        this.verleihKatalog = verleihKatalog;  // Initialize the injected VerleihKatalog
    }

    @GetMapping("/stock")
    String stock(Model model) {
        List<Item> items = (List<Item>) verleihKatalog.findAll();
        model.addAttribute("items", items);
        return "stock";
    }
}

