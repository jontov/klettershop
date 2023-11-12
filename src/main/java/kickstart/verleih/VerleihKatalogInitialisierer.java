package kickstart.verleih;

import org.salespointframework.catalog.Product;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;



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
            repository.save(new Item("Kletterseil 40m", Product.ProductIdentifier.of("345"),"123", null, 0));
            repository.save(new Item("Kletterausrüstung", Product.ProductIdentifier.of("75638") ,"1234", null, 0));
            repository.save(new Item("Kletterseil 30m", Product.ProductIdentifier.of("6363") ,"1233", null, 0));
        }
    }
}

