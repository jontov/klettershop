package kletterverein.shop;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;


@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
public class CartController {
      private final ShopManagement shopManagement;
      private final OrderManagement<Order> orderManagement;

	CartController(ShopManagement shopManagement, OrderManagement<Order> orderManagement) {
            Assert.notNull(shopManagement, "ShopManagement darf nicht null sein!");
            Assert.notNull(orderManagement, "OrderManagement darf nicht null sein!");
            this.shopManagement = shopManagement;
            this.orderManagement = orderManagement;
      }

	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}

	@GetMapping("/warenkorb")
	public String showCart() {
		return "shop_warenkorb";
	}

	@PostMapping("/warenkorb")
	public String add(@RequestParam("produktID") Produkt produkt, @RequestParam("anzahl") int anzahl, @ModelAttribute Cart cart){
		int anzahl_neu = anzahl <= 0 || anzahl > 5 ? 1 : anzahl;

		cart.addOrUpdateItem(produkt, Quantity.of(anzahl_neu));

		return "redirect:shopKatalog";
	}
	@PostMapping("/warenkorbplus")
	public String addFromCart(@RequestParam("produktID") Produkt produkt, @RequestParam("anzahl") int anzahl, @ModelAttribute Cart cart){

		int anzahl_neu = anzahl < -1 || anzahl > 1 ? 0 : anzahl;

		cart.addOrUpdateItem(produkt, Quantity.of(anzahl_neu));

		return "redirect:/warenkorb";
	}

      @PostMapping("/kaufen")
      String kaufen(@ModelAttribute Cart cart, Model model, @LoggedIn UserAccount userAccount){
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

      @PreAuthorize("hasAnyRole('ADMIN', 'CEO', 'SHOPMANAGER')")
      @GetMapping("/bestellungen")
      String bestellung(Model model){
            model.addAttribute("bestellungen", orderManagement.findBy(OrderStatus.COMPLETED));
            return "shop_bestellungen";
      }
      

}