package kletterverein.verleih;

import org.springframework.stereotype.Component;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@Order(10)
public class VerleihKatalogInitialisierer implements DataInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(VerleihKatalogInitialisierer.class);
    private final VerleihKatalog verleihKatalog;

    public VerleihKatalogInitialisierer(VerleihKatalog verleihKatalog) {
        this.verleihKatalog = verleihKatalog;

    }

    @Override
    public void initialize() {
        if (!verleihKatalog.findAll().iterator().hasNext()) {
            LOG.info("Creating default catalog entries.");

            verleihKatalog.save(new Item("Kletterseil 40m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 30m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 20m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 100m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 50m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 90m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 80m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 70m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 60m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Klettergütelschnalle", "Klettergütelschnalle", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 55m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 45m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 35m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 25m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 15m", "Kletterseil", "Shop_Produkt_Icon.png", 10));
            verleihKatalog.save(new Item("Kletterseil 75m", "Kletterseil", "Shop_Produkt_Icon.png", 10));

        }
    }

}