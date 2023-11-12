package kickstart.verleih;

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
            repository.save(new Item("Kletterseil 40m", "123", null, 0));
            repository.save(new Item("Kletterausrüstung", "1234", null, 0));
            repository.save(new Item("Kletterseil 30m", "1233", null, 0));
        }
    }
}

