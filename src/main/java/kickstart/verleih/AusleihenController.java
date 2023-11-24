package kickstart.verleih;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import kickstart.mitglieder.MitgliederManagement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
public class AusleihenController {

    private final OrderManagement<Order> orderManagement;
    private final VerleihKatalog verleihKatalog;
    private final AusleihenRepository ausleihenRepository;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    AusleihenController(OrderManagement<Order> orderManagement, VerleihKatalog verleihKatalog,
            AusleihenRepository ausleihenRepository, UniqueInventory<UniqueInventoryItem> inventory) {
        Assert.notNull(orderManagement, "OrderManagement must not be null");
        Assert.notNull(verleihKatalog, "VerleihKatalog must not be null");
        Assert.notNull(ausleihenRepository, "AusleihenRepository must not be null");
        this.orderManagement = orderManagement;
        this.verleihKatalog = verleihKatalog;
        this.ausleihenRepository = ausleihenRepository;
        this.inventory = inventory;
    }

    // This is a controller method mapped to the "/borrow" URL path.
    @GetMapping("/borrow")
    public String showItemsForBorrow(Model model) {
        // Retrieve a list of items available for borrowing from the "verleihKatalog"
        // repository.
        model.addAttribute("items", verleihKatalog.findAll());

        // Return the name of the view/template that should be rendered to display the
        // items.
        return "borrow";
    }

    // Handle borrowing of an item
    @PostMapping("/borrow/{itemId}")
    public String borrowItem(@PathVariable ProductIdentifier itemId,
            @RequestParam("quantity") int quantity,
            @LoggedIn Optional<UserAccount> userAccount) {

        // Check if the user can borrow more items
        if (!canBorrowMoreItems(userAccount.get())) {
            // Redirect to a page indicating the user has reached the borrowing limit
            return "redirect:/borrow-limit-reached";
        }

        // Process the borrowing request
        return userAccount.map(account -> {

            // Find the item in the catalog
            Optional<Item> itemOptional = verleihKatalog.findById(itemId);
            // Check if the item exists and the requested quantity is positive
            if (itemOptional.isPresent() && quantity > 0) {
                Item item = itemOptional.get();

                // Check the availability of the item in the inventory
                Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
                // Check if the item is available in the requested quantity
                if (inventoryItem.isPresent()
                        && inventoryItem.get().getQuantity().isGreaterThanOrEqualTo(Quantity.of(quantity))) {

                    // Update the available quantity in the inventory
                    inventoryItem.get().decreaseQuantity(Quantity.of(quantity));
                    inventory.save(inventoryItem.get());

                    // Synchronize the available quantity in the catalog item
                    item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
                    verleihKatalog.save(item);

                    // Create and save a new order for the borrowed item
                    Order order = new Order(account, Cash.CASH);
                    order.addOrderLine(item, Quantity.of(quantity));
                    orderManagement.save(order);

                    // Create and save a new borrowing record
                    Ausleihe ausleihe = new Ausleihe(LocalDateTime.now(), null, item, quantity);
                    ausleihe.setUserAccount(account);
                    ausleihenRepository.save(ausleihe);

                    // Redirect to a page showing the user's borrowed items, indicating success
                    return "redirect:/my-borrowed-items?success";
                }
            }
            // Redirect to an error page if the item is not available or other errors occur
            return "redirect:/verleih?error";
        }).orElse("redirect:/login"); // Redirect to login if the user is not logged in
    }

    // View for members to see borrowed items
    @GetMapping("/my-borrowed-items")
    public String viewBorrowedItems(@LoggedIn Optional<UserAccount> userAccount, Model model) {

        // Process the request based on the user's logged-in status
        return userAccount.map(account -> {
            // Fetch a list of borrowed items (Ausleihe)
            // If the user has the 'VERLEIHMANAGER' role, fetch all borrowing records
            // Otherwise, fetch only the records associated with the logged-in user
            List<Ausleihe> ausleihen = (account.hasRole(MitgliederManagement.VERLEIHMANAGER_ROLE))
                    ? ausleihenRepository.findAll()
                    : ausleihenRepository.findByUserAccount(account);

            // Adding the list of borrowed items to the model for display in the view
            model.addAttribute("ausleihen", ausleihen);

            // Return the view template for displaying borrowed items
            return "myBorrowedItems";
        }).orElse("redirect:/login"); // Redirect to the login page if the user is not logged in
    }

    // Handle returning of an item
    @PreAuthorize("hasRole('ROLE_VERLEIHMANAGER')")
    @PostMapping("/return/{ausleiheId}")
    public String returnItem(@PathVariable Long ausleiheId, @LoggedIn Optional<UserAccount> userAccount) {

        // Process the return request based on the user's logged-in status
        return userAccount.map(account -> {
            // Find the borrowing record (Ausleihe) by its ID
            Optional<Ausleihe> ausleiheOptional = ausleihenRepository.findById(ausleiheId);

            // Check if the borrowing record exists
            if (ausleiheOptional.isPresent()) {
                Ausleihe ausleihe = ausleiheOptional.get();

                // Check if the item has already been returned
                if (ausleihe.getRueckgabeDatum() != null) {
                    // Redirect to a page indicating the item has already been returned
                    return "redirect:/my-borrowed-items?alreadyReturned";
                }

                // Retrieve the item and the quantity of the borrowing record
                Item item = ausleihe.getItem();
                int quantity = ausleihe.getQuantity();

                // Update inventory and catalog
                // Find the inventory record for the returned item
                Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
                if (inventoryItem.isPresent()) {
                    // Increase the available quantity in the inventory
                    inventoryItem.get().increaseQuantity(Quantity.of(quantity));
                    inventory.save(inventoryItem.get());

                    // Update the available quantity in the catalog item
                    item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
                    verleihKatalog.save(item);
                }

                // Set the return date for the borrowing record
                ausleihe.setRueckgabeDatum(LocalDateTime.now());
                ausleihenRepository.save(ausleihe);

                // Redirect to a page showing the user's borrowed items, indicating successful
                // return
                return "redirect:/my-borrowed-items?success";
            }

            // Redirect to an error page if the borrowing record does not exist or other
            // errors occur
            return "redirect:/my-borrowed-items?error";
        }).orElse("redirect:/login"); // Redirect to login if the user is not logged in
    }

    // Define a constant representing the maximum number of different items a user
    // can borrow.
    private static final int MAX_DIFFERENT_ITEMS_PER_USER = 5;

    // This method checks if a user can borrow more items based on their current
    // loans.
    private boolean canBorrowMoreItems(UserAccount userAccount) {
        // Retrieve a list of current loans associated with the user from the
        // repository.
        List<Ausleihe> currentLoans = ausleihenRepository.findByUserAccount(userAccount);

        // Count the number of active loans (loans with no return date set) using Java
        // streams.
        long countActiveLoans = currentLoans.stream()
                .filter(ausleihe -> ausleihe.getRueckgabeDatum() == null)
                .count();

        // Check if the count of active loans is less than the maximum allowed.
        // If it is, the user can borrow more items, so return true. Otherwise, return
        // false.
        return countActiveLoans < MAX_DIFFERENT_ITEMS_PER_USER; // MAX_DIFFERENT_ITEMS_PER_USER = 5
    }

}
