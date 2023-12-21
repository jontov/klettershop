package kletterverein.verleih;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@Order(30) // Stellen Sie sicher, dass dies nach anderen Initialisierern ausgeführt wird
public class AusleiheInitialisierer implements DataInitializer {

    private final AusleihenRepository ausleihenRepository;
    private final UserAccountManagement userAccountManagement;
    private final VerleihKatalog verleihKatalog;

    public AusleiheInitialisierer(AusleihenRepository ausleihenRepository, 
                                  UserAccountManagement userAccountManagement,
                                  VerleihKatalog verleihKatalog) {
        Assert.notNull(ausleihenRepository, "AusleihenRepository darf nicht null sein!");
        Assert.notNull(userAccountManagement, "UserAccountManagement darf nicht null sein!");
        Assert.notNull(verleihKatalog, "VerleihKatalog darf nicht null sein!");

        this.ausleihenRepository = ausleihenRepository;
        this.userAccountManagement = userAccountManagement;
        this.verleihKatalog = verleihKatalog;
    }

    @Override
    public void initialize() {
        Optional<UserAccount> ehrenamt1 = userAccountManagement.findByUsername("ehrenamt1");
        if (ehrenamt1.isEmpty()) {
            return; 
        }
        UserAccount ehrenamtAccount1 = ehrenamt1.get();

        Optional<UserAccount> ehrenamt2 = userAccountManagement.findByUsername("ehrenamt2");
        if (ehrenamt2.isEmpty()) {
            return; 
        }
        UserAccount ehrenamtAccount2 = ehrenamt2.get();

        
        Optional<Item> kletterseil40m = verleihKatalog.findByName("Kletterseil 40m").get().findFirst();
        if (kletterseil40m.isPresent()) {
            Ausleihe ausleihe = new Ausleihe(LocalDateTime.now(), null, kletterseil40m.get(), 1);
            ausleihe.setUserAccount(ehrenamtAccount1);
            ausleihenRepository.save(ausleihe);
        } else {
            throw new IllegalStateException("Artikel 'Kletterseil 40m' nicht im Verleihkatalog gefunden.");
        }
        // weiter artikel ausleihen
        Optional<Item> kletterseil60m = verleihKatalog.findByName("Kletterseil 60m").get().findFirst();
        if (kletterseil60m.isPresent()) {
            Ausleihe ausleihe2 = new Ausleihe(LocalDateTime.now(), null, kletterseil60m.get(), 3);
            ausleihe2.setUserAccount(ehrenamtAccount2);
            ausleihenRepository.save(ausleihe2);
        } else {
            throw new IllegalStateException("Artikel 'Kletterseil 60m' nicht im Verleihkatalog gefunden.");
        }
    }
}
