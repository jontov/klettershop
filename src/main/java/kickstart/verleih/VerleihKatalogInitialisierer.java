package kickstart.verleih;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.util.Assert;
import static org.salespointframework.core.Currencies.EURO;



@Component
@Order(20)
public class VerleihKatalogInitialisierer implements DataInitializer {

    private final VerleihKatalog verleihKatalog;

    private static final Logger LOG = LoggerFactory.getLogger(VerleihKatalogInitialisierer.class);


    VerleihKatalogInitialisierer(VerleihKatalog verleihKatalog) {
    
            Assert.notNull(verleihKatalog, "VerleihKatalog must not be null!");
       this.verleihKatalog = verleihKatalog;
    }

  


    public void initialize() {
        // Prüfen Sie, ob die Datenbank leer ist, bevor Sie sie initialisieren
        
        if (verleihKatalog.findAll().iterator().hasNext()) {
			return;
		}

		LOG.info("Creating default catalog entries.");
        
        verleihKatalog.save(new Item("Kletterseil 40m", Money.of(0,EURO),"123", null, 0));
        verleihKatalog.save(new Item("Kletterausrüstung", Money.of(0,EURO),"1234", null, 0));
        verleihKatalog.save(new Item("Kletterseil 30m", Money.of(0,EURO),"1233", null, 0));
        verleihKatalog.save(new Item("Kletterseil 20m", Money.of(0,EURO),"1232", null, 0));
        verleihKatalog.save(new Item("Handschuhe", Money.of(0,EURO),"1231", null, 0));
    }
}

