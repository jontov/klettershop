package kletterverein.shop;

import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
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
public class ShopInventarController {
      private static String returnToInventar = "redirect:/shopInventar";
      private final ShopManagement shopManagement;
      
      ShopInventarController(ShopManagement shopManagement){
            this.shopManagement = shopManagement;
      }

      @GetMapping("/shopInventar")
      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
	  public String lager(Model model){
            model.addAttribute("inventar", shopManagement.findAllInInventory());

            return "shop_inventar";
      }

      @GetMapping("/shopNewProdukt")
      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      String neuesProdukt(Model model, ShopFormular formular){
            return "shop_neu";
      }

      @PostMapping("/shopNewProdukt")
      String neuesProduktErstellen(@Valid ShopFormular formular, Errors result){
            if(result.hasErrors()){
                  return "shop_neu";
            }
            shopManagement.createProdukt(formular);
            return returnToInventar;
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      @GetMapping("/deleteProdukt/{id}")
      String entferneProdukt(@PathVariable Optional<ProductIdentifier> id){
            if(id.isPresent()){
                  shopManagement.deleteProdukt(id.get());
            }
            return returnToInventar;
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
      @GetMapping("/changeProdukt/{id}")
      String aendereProdukt(@PathVariable Optional<ProductIdentifier> id, Model model){
            if(id.isPresent()){
                  Optional<Produkt> ergebnisInKatalog = shopManagement.findProduktAusKatalog(id.get());
                  Optional<UniqueInventoryItem> ergebnisInInventar = shopManagement.findItemAusInventar(id.get());
                  if(ergebnisInKatalog.isPresent() && ergebnisInInventar.isPresent()){
                        Produkt tmpProdukt = ergebnisInKatalog.get();
                        UniqueInventoryItem tmpItem = ergebnisInInventar.get();
                        ShopFormular formular = new ShopFormular(tmpProdukt.getTitel(), tmpProdukt.getBeschreibung(),tmpProdukt//
                              .getBild(), tmpProdukt.getPrice().getNumber(), tmpItem.getQuantity().getAmount().intValue());
                        model.addAttribute("shopFormular", formular);
                        model.addAttribute("id", tmpProdukt.getId());
                        return "shop_aendern";
                  }
            }
            return returnToInventar;
      }

      @PostMapping("/changeProdukt/{id}")
      String aendereProduktInDatenbanken(@PathVariable Optional<ProductIdentifier> id, ShopFormular formular){
            if(id.isPresent()){
                  shopManagement.changeProdukt(id.get(), formular);
            }
            return returnToInventar;
      }
}