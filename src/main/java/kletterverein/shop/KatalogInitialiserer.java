package kletterverein.shop;
import static org.salespointframework.core.Currencies.*;


import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

@Component
@Order(20)
public class KatalogInitialiserer implements DataInitializer {
	private final ShopKatalog shopKatalog;
	public  KatalogInitialiserer(ShopKatalog shopKatalog){
		Assert.notNull(shopKatalog, "VideoCatalog must not be null!");

		this.shopKatalog = shopKatalog;
	}

	@Override
	public void initialize() {
		if (shopKatalog.findAll().iterator().hasNext()){
			return;
		}
		//im videoshop gibt es hier : 		LOG.info("Creating default catalog entries.");
		shopKatalog.save(new Produkt(Money.of(15.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(16.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(6.99, EURO), "Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtelschnallenersatzteil aus der Türkei", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(15.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(16.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(6.99, EURO), "Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtelschnallenersatzteil aus der Türkei", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(15.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(16.99, EURO), "Klettergürtelschnalle", "Eine geile Klettergürtelschnalle aus Glas", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(6.99, EURO), "Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtelschnallenersatzteil aus der Türkei", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(15.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(16.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(6.99, EURO), "Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtelschnallenersatzteil aus der Türkei", "imagetag"));
		shopKatalog.save(new Produkt(Money.of(15.99, EURO), "Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan", "imagetag"));

	}
}
