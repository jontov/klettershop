package kickstart.verleih;

import org.springframework.stereotype.Component;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;




@Component
public class VerleihKatalogInitialisierer implements DataInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(VerleihInventarInitialisierer.class);
    private final VerleihKatalog verleihKatalog;

    public VerleihKatalogInitialisierer(VerleihKatalog verleihKatalog) {
        this.verleihKatalog = verleihKatalog;
    }

    @Override
    public void initialize() {
        // Prüfen Sie, ob die Datenbank leer ist, bevor Sie sie initialisieren
        if (verleihKatalog.findAll().iterator().hasNext()) {
			return;
		}
        LOG.info("Creating default catalog entries.");
			verleihKatalog.save(new Item("Kletterseil 40m","123", null, 0));
			verleihKatalog.save(new Item("Kletterausrüstung","1234", null, 0));
			verleihKatalog.save(new Item("Kletterseil 30m","1233", null, 0));
        
    }
}

