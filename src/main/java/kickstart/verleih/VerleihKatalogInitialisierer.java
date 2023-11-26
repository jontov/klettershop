package kickstart.verleih;

import org.springframework.stereotype.Component;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class VerleihKatalogInitialisierer implements DataInitializer {

    // Logger for logging information.
    private static final Logger LOG = LoggerFactory.getLogger(VerleihInventarInitialisierer.class);
    private final VerleihKatalog verleihKatalog;

    // Constructor to initialize the VerleihKatalog.
    public VerleihKatalogInitialisierer(VerleihKatalog verleihKatalog) {
        this.verleihKatalog = verleihKatalog;
    }

    @Override
    public void initialize() {
        // Check if the database is empty before performing initialization.
        if (verleihKatalog.findAll().iterator().hasNext()) {
            return;
        }
        // Log the creation of default catalog entries.
        LOG.info("Creating default catalog entries.");
        // Save a new item to the VerleihKatalog.
        verleihKatalog.save(new Item("Kletterseil 40m","123", null, 10));
    }
}


