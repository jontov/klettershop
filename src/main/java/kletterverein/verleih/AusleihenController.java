package kletterverein.verleih;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.salespointframework.catalog.Product.ProductIdentifier;

import kletterverein.mitglieder.MitgliederManagement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
public class AusleihenController {

    private final ItemManagement itemManagement;
    private final AusleihenRepository ausleihenRepository;

    public AusleihenController(ItemManagement itemManagement, AusleihenRepository ausleihenRepository) {
        this.itemManagement = itemManagement;
        this.ausleihenRepository = ausleihenRepository;
    }

    @PostMapping("/borrow/{itemId}")
    public String borrowItem(@PathVariable ProductIdentifier itemId,
            @RequestParam("quantity") int quantity,
            @LoggedIn Optional<UserAccount> userAccount,
            @RequestParam("ausleihDauer") int ausleihDauer,
            RedirectAttributes redirectAttributes) {

        if (!userAccount.isPresent()) {
            return "redirect:/login";
        }

        if (!itemManagement.canBorrowMoreItems(userAccount.get())) {
            redirectAttributes.addFlashAttribute("borrowLimitReached", true);
            return "redirect:/verleih";
        }

        if (!itemManagement.borrowItem(itemId, quantity, userAccount.get(), ausleihDauer)) {
            redirectAttributes.addFlashAttribute("error", "Cannot borrow item.");
            return "redirect:/verleih";
        }

        return "redirect:/ausgeliehene-artikel?success";
    }

    @PreAuthorize("hasRole('ROLE_VERLEIHMANAGER') or hasRole('ADMIN')")
    @PostMapping("/return/{ausleiheId}")
    public String returnItem(@PathVariable Long ausleiheId, @LoggedIn Optional<UserAccount> userAccount,
            RedirectAttributes redirectAttributes) {

        if (!userAccount.isPresent() || !itemManagement.returnItem(ausleiheId)) {
            redirectAttributes.addFlashAttribute("error", "Cannot return item.");
            return "redirect:/ausgeliehene-artikel";
        }

        return "redirect:/ausgeliehene-artikel?success";
    }

    @PreAuthorize("hasRole('EHRENAMT') or hasRole('VERLEIHMANAGER') or hasRole('ADMIN')")
    @GetMapping("/ausgeliehene-artikel")
    public String viewBorrowedItems(@LoggedIn Optional<UserAccount> userAccount, Model model) {
        return userAccount.map(account -> {
            boolean hasManagerOrAdminRole = account.hasRole(MitgliederManagement.VERLEIHMANAGER_Role)
                    || account.hasRole(MitgliederManagement.ADMIN_Role);
            model.addAttribute("ausleihen",
                    hasManagerOrAdminRole ? ausleihenRepository.findAll()
                            : ausleihenRepository.findByUserAccount(account));

            return "ausgelieheneArtikel";
        }).orElse("redirect:/login");
    }

    @PreAuthorize("hasRole('ROLE_VERLEIHMANAGER') or hasRole('ADMIN')")
    @PostMapping("/delete-ausgeliehene-artikel")
    public String deleteBorrowedItem(@RequestParam("ausleiheId") Long ausleiheId) {
        Optional<Ausleihe> ausleiheOptional = ausleihenRepository.findById(ausleiheId);

        if (ausleiheOptional.isPresent() && ausleiheOptional.get().getRueckgabeDatum() != null) {
            ausleihenRepository.deleteById(ausleiheId);
            return "redirect:/ausgeliehene-artikel";
        }

        return "redirect:/ausgeliehene-artikel?error=notReturned";
    }

}