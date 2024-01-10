package kletterverein.shop;

import java.util.List;
import java.util.Optional;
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
import jakarta.validation.Valid;

/**
 * regelt alle Webanfragen bezüglich Warenkorb, kaufen und Anzeige von Bestellungen
 * @since 1.0
 */

@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
public class CartController {
      private final ShopManagement shopManagement;
      private final OrderManagement<Order> orderManagement;
      private static String returnToWarenkorb = "redirect:/warenkorb";
      private static String returnToIndex = "redirect:/";

	CartController(ShopManagement shopManagement, OrderManagement<Order> orderManagement){
            Assert.notNull(shopManagement, "ShopManagement darf nicht null sein!");
            Assert.notNull(orderManagement, "OrderManagement darf nicht null sein!");
            this.shopManagement = shopManagement;
            this.orderManagement = orderManagement;
      }

	@ModelAttribute("cart")
	public Cart initializeCart(){
		return new Cart();
	}

	@GetMapping("/warenkorb")
	public String showCart(@LoggedIn Optional<UserAccount> optUserAccount, Model model){
            if(optUserAccount.isPresent()){
                  model.addAttribute("shopIban", new ShopIban(shopManagement.getIban(optUserAccount.get())));
		      return "shop_warenkorb";
            }
            return returnToIndex;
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
		return returnToWarenkorb;
	}

	@PostMapping("/warenkorbloeschen")
	public String deleteCartItem(@RequestParam("produktID") String produkt, @ModelAttribute Cart cart) {
		cart.removeItem(produkt);
		return returnToWarenkorb;
	}

      @PostMapping("/kaufen")
      String kaufen(@ModelAttribute Cart cart, Model model, @Valid ShopIban shopIban, Errors result, @RequestParam("payMethod") String method, @LoggedIn UserAccount userAccount){
            if(!cart.isEmpty()){
                  List<String> message = shopManagement.validateAndGenerateString(cart);
                  if(message.isEmpty()){
                        Order order = cart.createOrderFor(userAccount.getId());
                        if(method.equals("bar")){
                              order.setPaymentMethod(Cash.CASH);
                        }else if (method.equals("online")){
                              if(result.hasErrors()){
                                    return returnToWarenkorb;
                              }
                              shopManagement.setIban(userAccount, shopIban.getIban());
                              order.setPaymentMethod(shopManagement.createDebitCardFromUser(userAccount));
                        }else{
                              return returnToIndex;
                        }
                        orderManagement.payOrder(order);
                        orderManagement.completeOrder(order);
                        cart.clear();
                        return returnToIndex;            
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
            model.addAttribute("bestellungen", shopManagement.generateBestellungen(orderManagement.findBy(OrderStatus.COMPLETED)));
            return "shop_bestellungen";
      }
}