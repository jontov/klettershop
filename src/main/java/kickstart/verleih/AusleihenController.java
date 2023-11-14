/*
package kickstart.verleih;

import java.util.Optional;
import kickstart.verleih.Item;

import org.apache.catalina.User;
import org.salespointframework.catalog.Product;
import org.salespointframework.core.AbstractEntity;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

@Controller
@PreAuthorize("hasRole('Admin')")
@SessionAttributes("cart")
public class AusleihenController {
	private final OrderManagement<Order> orderManagement;
	public AusleihenController(OrderManagement orderManagement) {
		Assert.notNull(orderManagement, "OrderManagement cannot be null");
		this.orderManagement = orderManagement;
	}
	@ModelAttribute("cart")
	public Cart initialisiereVerleihWarenkorb() {
		return new Cart();
	}
	@PostMapping("/verleihCart")
	public String addItem(@RequestParam("pid")Item item, @RequestParam("number") int numberOfItem, @ModelAttribute Cart cart) {
		int amount = numberOfItem <= 0 || numberOfItem > 5 ? 1 : numberOfItem;

		cart.addOrUpdateItem(item, Quantity.of(amount));

		return "redirect:/verleih";
		//maybe this should redirect to another page
	}
	@GetMapping("/verleihCart")
	public String verleihWarenkorb() {
		return "cart";
	}


	@PostMapping("/verleihCheckout")
	String ausleihen(@ModelAttribute Cart cart, @LoggedIn Optional<UserAccount> userAccount) {
		return userAccount.map(account -> {

			var order = new Order(account);

			cart.addItemsTo(order);

			orderManagement.completeOrder(order);

			cart.clear();

			return "redirect:/";
		}).orElse("redirect:/cart");

	}
	@GetMapping("/verleih")
	@PreAuthorize("hasRole('Admin')")
	String verleih(Model model) {

		model.addAttribute("ordersCompleted", orderManagement.findBy(OrderStatus.COMPLETED));

		return "orders";
	}
}*/


