package kickstart.verleih;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import org.javamoney.moneta.Money;

import static org.salespointframework.core.Currencies.EURO;


@Component
public class VerleihKatalogInitialisierer implements CommandLineRunner {

    private final VerleihKatalog repository;

    public VerleihKatalogInitialisierer(VerleihKatalog repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        initialisiere();
    }


    private void initialisiere() {
        // Prüfen Sie, ob die Datenbank leer ist, bevor Sie sie initialisieren
        if (!repository.findAll().iterator().hasNext()) {
			repository.save(new Item("Kletterseil 40m", Money.of(0,EURO),"123", null, 10));
			repository.save(new Item("Kletterausrüstung", Money.of(0,EURO),"1234", null, 1));
			repository.save(new Item("Kletterseil 30m", Money.of(0,EURO),"1233", null, 10));
        }
    }
}

