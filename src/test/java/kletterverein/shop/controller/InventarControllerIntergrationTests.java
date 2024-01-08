package kletterverein.shop.controller;

import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.shop.*;
import kletterverein.verleih.InventarController;
import kletterverein.verleih.ItemManagement;
import kletterverein.verleih.VerleihKatalog;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import static org.salespointframework.core.Currencies.EURO;
import static org.mockito.Mockito.mock;

public class InventarControllerIntergrationTests {
	private ShopInventar shopInventar;
	private ShopKatalog shopKatalog;
	private MitgliederManagement mitgliederManagement;

	private ShopManagement shopManagement;
	private ShopInventarController shopInventarController;
	Produkt produkt1 = new Produkt(Money.of(10, EURO),"name1","description1","image2");
	Produkt produkt2 = new Produkt(Money.of(20, EURO),"name2","description2","image2");

	@BeforeEach
	void setUp() {
		shopInventar = mock(ShopInventar.class);
		shopKatalog = mock(ShopKatalog.class);
		mitgliederManagement = mock(MitgliederManagement.class);
		shopManagement = new ShopManagement(shopKatalog, shopInventar, mitgliederManagement);
		shopInventarController = new ShopInventarController(shopManagement);
	}

	@Test
	void deletion(){

	}

}
