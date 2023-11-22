package kletterverein.shop;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InventarController {
      private final UniqueInventory<UniqueInventoryItem> inventar;
      
      InventarController(UniqueInventory<UniqueInventoryItem> inventar){
            this.inventar = inventar;
      }

      @GetMapping("/shopInventar")
      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      String lager(Model model){
            model.addAttribute("inventar", inventar.findAll());

            return "shop_inventar";
      }

}
