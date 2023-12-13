package kletterverein.verleih;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import kletterverein.mitglieder.MitgliederManagement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
public class AusleihenController {

    private final VerleihKatalog verleihKatalog;
    private final AusleihenRepository ausleihenRepository;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    AusleihenController(VerleihKatalog verleihKatalog,
            AusleihenRepository ausleihenRepository, UniqueInventory<UniqueInventoryItem> inventory) {
        
        Assert.notNull(verleihKatalog, "VerleihKatalog must not be null");
        Assert.notNull(ausleihenRepository, "AusleihenRepository must not be null");
        this.verleihKatalog = verleihKatalog;
        this.ausleihenRepository = ausleihenRepository;
        this.inventory = inventory;
    }

    @PreAuthorize("hasRole('EHRENAMT')")
    @PostMapping("/borrow/{itemId}")
    public String borrowItem(@PathVariable ProductIdentifier itemId,
                         @RequestParam("quantity") int quantity,
                         @LoggedIn Optional<UserAccount> userAccount,
                         RedirectAttributes redirectAttributes) {

    if (!userAccount.isPresent()) {
        return "redirect:/login";
    }

    UserAccount account = userAccount.get();

    if (!canBorrowMoreItems(account)) {
        redirectAttributes.addFlashAttribute("borrowLimitReached", true);
        return "redirect:/verleih";  // Annahme: '/verleih' ist die URL der Verleihseite
    }

    Optional<Item> itemOptional = verleihKatalog.findById(itemId);
    if (!itemOptional.isPresent() || quantity <= 0) {
        return "redirect:/verleih?error";
    }

    Item item = itemOptional.get();
    Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
    if (!inventoryItem.isPresent() 
        || !inventoryItem.get().getQuantity().isGreaterThanOrEqualTo(Quantity.of(quantity))) {
        return "redirect:/verleih?error";
    }

    inventoryItem.get().decreaseQuantity(Quantity.of(quantity));
    inventory.save(inventoryItem.get());

    item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
    verleihKatalog.save(item);

    Ausleihe ausleihe = new Ausleihe(LocalDateTime.now(), null, item, quantity);
    ausleihe.setUserAccount(account);
    ausleihenRepository.save(ausleihe);

    return "redirect:/ausgeliehene-artikel?success";
}


    
    @ PreAuthorize("hasRole('EHRENAMT') or hasRole('VERLEIHMANAGER')")
    @GetMapping("/ausgeliehene-artikel")
    public String viewBorrowedItems(@LoggedIn Optional<UserAccount> userAccount, Model model) {

       
        return userAccount.map(account -> {
            
            List<Ausleihe> ausleihen = (account.hasRole(MitgliederManagement.VERLEIHMANAGER_ROLE))
                    ? ausleihenRepository.findAll()
                    : ausleihenRepository.findByUserAccount(account);

           
            model.addAttribute("ausleihen", ausleihen);

            
            return "ausgelieheneArtikel";
        }).orElse("redirect:/login");
        
    }

    @PreAuthorize("hasRole('ROLE_VERLEIHMANAGER')")
    @PostMapping("/return/{ausleiheId}")
    public String returnItem(@PathVariable Long ausleiheId, @LoggedIn Optional<UserAccount> userAccount) {

        return userAccount.map(account -> {
            Optional<Ausleihe> ausleiheOptional = ausleihenRepository.findById(ausleiheId);

            if (ausleiheOptional.isPresent()) {
                Ausleihe ausleihe = ausleiheOptional.get();

                if (ausleihe.getRueckgabeDatum() != null) {
                    return "redirect:/ausgeliehene-artikel?alreadyReturned";
                }

                Item item = ausleihe.getItem();
                int quantity = ausleihe.getQuantity();

                Optional<UniqueInventoryItem> inventoryItem = inventory.findByProduct(item);
                if (inventoryItem.isPresent()) {
                    inventoryItem.get().increaseQuantity(Quantity.of(quantity));
                    inventory.save(inventoryItem.get());

                    item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
                    verleihKatalog.save(item);
                }

                ausleihe.setRueckgabeDatum(LocalDateTime.now());
                ausleihenRepository.save(ausleihe);

               
                return "redirect:/ausgeliehene-artikel?success";
            }

           
            return "redirect:/ausgeliehene-artikel?error";
        }).orElse("redirect:/login"); 
    }

    // Define a constant representing the maximum number of different items a user
    // can borrow.
    private static final int MAX_DIFFERENT_ITEMS_PER_USER = 2;

    
    private boolean canBorrowMoreItems(UserAccount userAccount) {
       
        List<Ausleihe> currentLoans = ausleihenRepository.findByUserAccount(userAccount);

        long countActiveLoans = currentLoans.stream()
                .filter(ausleihe -> ausleihe.getRueckgabeDatum() == null)
                .count();

        return countActiveLoans < MAX_DIFFERENT_ITEMS_PER_USER;
    } 

    @PostMapping("/delete-ausgeliehene-artikel")
    @PreAuthorize("hasRole('ROLE_VERLEIHMANAGER')")
    public String deleteBorrowedItem(@RequestParam("ausleiheId") Long ausleiheId) {
        Optional<Ausleihe> ausleiheOptional = ausleihenRepository.findById(ausleiheId);

        if (ausleiheOptional.isPresent() && ausleiheOptional.get().getRueckgabeDatum() != null) {
            ausleihenRepository.deleteById(ausleiheId);
            return "redirect:/ausgeliehene-artikel";
        }

        return "redirect:/ausgeliehene-artikel?error=notReturned";
    }

    
}

