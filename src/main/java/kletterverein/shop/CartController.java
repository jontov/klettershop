package kletterverein.shop;

import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
public class CartController {
	CartController() {};
	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}
	@GetMapping("/warenkorb")
	public String showCart() {
		return "warenkorb";
	}

	@PostMapping("/warenkorb")
	public String add(@RequestParam("produktID") Produkt produkt, @RequestParam("anzahl") int anzahl, @ModelAttribute Cart cart){
		int anzahl_neu = anzahl <= 0 || anzahl > 5 ? 1 : anzahl;

		cart.addOrUpdateItem(produkt, Quantity.of(anzahl_neu));

		return "redirect:shopKatalog";

	}

}
