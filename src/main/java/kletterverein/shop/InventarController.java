package kletterverein.shop;

import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
public class InventarController {
      private final ShopManagement shopManagement;
      
      InventarController(ShopManagement shopManagement){
            this.shopManagement = shopManagement;
      }

      @GetMapping("/shopInventar")
      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      String lager(Model model){
            model.addAttribute("inventar", shopManagement.findAllInInventory());

            return "shop_inventar";
      }

      @GetMapping("/shopNewProdukt")
      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      String neuesProdukt(Model model, ShopFormular formular){
            model.addAttribute("formular", formular);
            // formular ist schon in model unter dem Namen "formular"
            return "shop_neu";
      }

      @PostMapping("/shopNewProdukt")
      String neuesProduktErstellen(@Valid ShopFormular formular, Errors result){
            if(result.hasErrors()){
                  return "shop_neu";
            }
            shopManagement.createProdukt(formular);
            return "redirect:/shopInventar";
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      @PostMapping("/deleteProdukt/{id}")
      String entferneProdukt(@PathVariable Optional<ProductIdentifier> id){
            if(id.isPresent()){
                  shopManagement.deleteProdukt(id.get());
            }
            return "redirect:/shopInventar";
      }
}