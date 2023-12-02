package kletterverein.verleih;

import org.springframework.stereotype.Component;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class VerleihKatalogInitialisierer implements DataInitializer {


    private static final Logger LOG = LoggerFactory.getLogger(VerleihInventarInitialisierer.class);
    private final VerleihKatalog verleihKatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    

    // Constructor to initialize the VerleihKatalog.
    public VerleihKatalogInitialisierer(VerleihKatalog verleihKatalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.verleihKatalog = verleihKatalog;
        this.inventory = inventory;

    }

    @Override
    public void initialize() {
        if (!verleihKatalog.findAll().iterator().hasNext()) {
            LOG.info("Creating default catalog entries.");

           
            verleihKatalog.save(new Item("Kletterseil 40m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 30m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 20m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 100m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 50m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 90m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 80m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 70m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 60m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Klettergütelschnalle", "Klettergütelschnalle", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 55m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 45m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 35m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 25m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 15m", "Kletterseil", "imagetag", 10 ));
            verleihKatalog.save(new Item("Kletterseil 75m", "Kletterseil", "imagetag", 10 ));

 
        }
    }
}
