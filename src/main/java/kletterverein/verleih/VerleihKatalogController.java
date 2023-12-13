package kletterverein.verleih;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import java.util.List;
import java.util.Optional;

@Controller

public class VerleihKatalogController {

    private final VerleihKatalog katalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BusinessTime businessTime;

    
    public VerleihKatalogController(VerleihKatalog katalog, UniqueInventory<UniqueInventoryItem> inventory,
            BusinessTime businessTime) {
        this.katalog = katalog;
        this.inventory = inventory;
        this.businessTime = businessTime;
    }

    // Mapping for the main catalog page, adds all items to the model.
    @GetMapping("/verleih")
    public String showCatalog(Model model, @PageableDefault(size = 10) Pageable pageable) {
        Page<Item> page = katalog.findAll(pageable);
        model.addAttribute("page", page);
        return "verleihkatalog";
    }

    // Mapping for searching items in the catalog based on a query string.
@GetMapping("/search")
public String searchItems(@RequestParam(name = "query") String query, 
                          Model model,
                          @PageableDefault(size = 10) Pageable pageable) {
    Page<Item> page = katalog.findByNameContainingIgnoreCase(query, pageable);
    model.addAttribute("page", page);
    return "verleihkatalog";
}

    // Mapping for displaying details of a specific item identified by itemId.
    @GetMapping("/verleih/{itemId}")
    public String artikelDetail(@PathVariable ProductIdentifier itemId, Model model) {
        Optional<Item> item = katalog.findById(itemId);
        if(item.isPresent()){
            model.addAttribute("item", item.get());
            return "verleihitemdetail";
        }
        // Redirects to the main catalog if the item is not found.
        return "redirect:/verleih";
    }
    

}
