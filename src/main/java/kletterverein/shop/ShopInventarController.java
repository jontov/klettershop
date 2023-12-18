package kletterverein.shop;

import java.util.Optional;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;


@PreAuthorize("hasAnyRole('ADMIN', 'SHOPMANAGER')")
@Controller
public class ShopInventarController {
      private static String returnToInventar = "redirect:/shopInventar";
      private static String returnToIndex = "redirect:/";
      private final ShopManagement shopManagement;
      
      ShopInventarController(ShopManagement shopManagement){
            this.shopManagement = shopManagement;
      }

      @GetMapping("/shopInventar")
	public String lager(Model model){
            model.addAttribute("inventar", shopManagement.findInInventorySortedByMenge(true));

            return "shop_inventar";
      }

      @GetMapping("/shopNewProdukt")
      String neuesProdukt(Model model, ShopFormular formular){
            formular.setTitel("Kletterseil 100m");
    formular.setBeschreibung("Ein Kletterseil mit 100m Länge");
    formular.setBild("kletterseil.jpg");
    formular.setPreis(9.99);
    formular.setQuantity(1);

    model.addAttribute("shopFormular", formular);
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

      @GetMapping("/deleteProdukt/{id}")
      String entferneProdukt(@PathVariable Optional<ProductIdentifier> id){
            if(id.isPresent()){
                  shopManagement.deleteProdukt(id.get());
            }
            return returnToInventar;
      }

      @GetMapping("/changeProdukt/{id}")
      String aendereProdukt(@PathVariable Optional<ProductIdentifier> id, Model model){
            if(id.isPresent()){
                  Optional<Produkt> ergebnisInKatalog = shopManagement.findProduktAusKatalog(id.get());
                  UniqueShopInventarItem ergebnisInInventar = shopManagement.findItemAusInventar(id.get());
                  if(ergebnisInKatalog.isPresent() && ergebnisInInventar != null){
                        Produkt tmpProdukt = ergebnisInKatalog.get();
                        UniqueShopInventarItem tmpItem = ergebnisInInventar;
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

      @GetMapping("/nachbestellen/{optId}")
      public String nachbestellenAnzeigen(@PathVariable Optional<ProductIdentifier> optId, Model model) {
            if(optId.isPresent()){
                  ProductIdentifier productIdentifier = optId.get();
                  if(shopManagement.findItemAusInventar(productIdentifier) != null){
                        model.addAttribute("id", productIdentifier);
                        model.addAttribute("anzahl", 0);
                        model.addAttribute("price", "0.00");
                        return "shop_nachbestellen";
                  }
            } 
            return returnToIndex;
      }

      @PostMapping("/nachbestellen/{optId}")
      public String nachbestellenAktualisieren(@RequestParam Integer anzahl, Model model, @PathVariable Optional<ProductIdentifier> optId) {
            if(optId.isPresent()){
                  ProductIdentifier productIdentifier = optId.get();
                  Optional<Produkt> optProdukt = shopManagement.findProduktAusKatalog(productIdentifier);
                  if(optProdukt.isPresent()){
                        model.addAttribute("id", productIdentifier);
                        model.addAttribute("price", Math.round(optProdukt.get().getPreisvalue()*50*anzahl)*0.01);
                        model.addAttribute("anzahl", anzahl);
                        return "shop_nachbestellen";
                  }
            }
            return returnToIndex;
      }

      @GetMapping("/nachbestellenCheckout/{optId}/{anzahl}")
      public String nachbestellenAbschliessen(@PathVariable Integer anzahl, @PathVariable Optional<ProductIdentifier> optId){
            if(optId.isPresent()){
                  ProductIdentifier id = optId.get();
                  UniqueShopInventarItem item = shopManagement.findItemAusInventar(id);
                  if(item != null){
                        shopManagement.increaseQuantity(item, anzahl);
                        /* vorher stand hier: shopManagement.findItemAusInventar(id).increaseQuantity(Quantity.of(anzahl));
                         * dann musste der Befehl: shopManagement.findItemAusInventar(id); kommen,
                         * sonst ging die Erweiterung des Inventars nicht
                         * nach der Auslagerung auf ShopManagement, geht es aber auch ohne den Befehl
                         */ 
                        return returnToInventar;
                  }
                  return "redirect:/shopKatalog";
            }
            return returnToIndex;
      }    
}