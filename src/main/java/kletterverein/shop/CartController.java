package kletterverein.shop;

import java.util.List;
import org.salespointframework.order.*;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
public class CartController {
      private final ShopManagement shopManagement;
      private final OrderManagement<Order> orderManagement;
      private static String returnToWarenkorb = "redirect:/warenkorb";

	CartController(ShopManagement shopManagement, OrderManagement<Order> orderManagement){
            Assert.notNull(shopManagement, "ShopManagement darf nicht null sein!");
            Assert.notNull(orderManagement, "OrderManagement darf nicht null sein!");
            this.shopManagement = shopManagement;
            this.orderManagement = orderManagement;
      }

	@ModelAttribute("cart")
	Cart initializeCart(){
		return new Cart();
	}

	@GetMapping("/warenkorb")
	public String showCart(@LoggedIn UserAccount userAccount, Model model){
            model.addAttribute("iban", shopManagement.getIban(userAccount));
		return "shop_warenkorb";
	}

	@PostMapping("/warenkorb")
	public String add(@RequestParam("produktID") Produkt produkt, @RequestParam("anzahl") int anzahl,
                  @ModelAttribute Cart cart, Errors result, Model model){
            int mengeInCart = cart.getQuantity(produkt).getAmount().intValue();
            int anzahlNeu = anzahl <= 0 || anzahl+mengeInCart > shopManagement.getQuantity(produkt) ? 0 : anzahl;
            // if(anzahl+mengeInCart <= shopManagement.getQuantity(produkt)){
                  // result.reject("mengeZuHoch");
                  // model.addAttribute("moeglicheMenge", shopManagement.getQuantity(produkt)-mengeInCart);
                  // return "shop_detail";
                  // anzahlNeu = 0
            // }
            cart.addOrUpdateItem(produkt, Quantity.of(anzahlNeu));
		return returnToWarenkorb;
	}

	@PostMapping("/warenkorbplus")
	public String addFromCart(@RequestParam("produktID") Produkt produkt, @RequestParam("anzahl") int anzahl,
                  @ModelAttribute Cart cart){
            // wenn anzahl gleich -1, dann kann man immer cart.adOrUpdateItem() ausführen,
            // wenn aber anzahl gleich 1 und die verfügbare Menge des Produktes schon im Warenkorb liegt, so würde 
            // durch cart.addOrUpdateItem() die Menge im Warenkorb die verfügbare Menge im Inventar übersteigen
            if(anzahl == -1 || anzahl == 1 && cart.getQuantity(produkt).getAmount().intValue()//
                        < shopManagement.getQuantity(produkt)){
                  cart.addOrUpdateItem(produkt, Quantity.of(anzahl));
            }
		return "redirect:/warenkorb";
	}

	@PostMapping("/warenkorbloeschen")
	public String deleteCartItem(@RequestParam("produktID") String produkt, @ModelAttribute Cart cart) {
		cart.removeItem(produkt);
		return "redirect:/warenkorb";
	}

      @PostMapping("/kaufen")
      String kaufen(@ModelAttribute Cart cart, Model model, @LoggedIn UserAccount userAccount){
            if(!cart.isEmpty()){
                  List<String> message = shopManagement.validateAndGenerateString(cart);
                  if(message.isEmpty()){
                        Order order = cart.createOrderFor(userAccount.getId());
                        order.setPaymentMethod(Cash.CASH);
                        orderManagement.payOrder(order);
                        orderManagement.completeOrder(order);
                        cart.clear();
                        return "redirect:/";            
                  } else{
                        model.addAttribute("messages", message);
                        return "shop_error_kaufen";
                  } 
            }
            return returnToWarenkorb; 
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'CEO', 'SHOPMANAGER')")
      @GetMapping("/bestellungen")
      String bestellung(Model model){
            model.addAttribute("bestellungen", orderManagement.findBy(OrderStatus.COMPLETED));
            return "shop_bestellungen";
      }
}