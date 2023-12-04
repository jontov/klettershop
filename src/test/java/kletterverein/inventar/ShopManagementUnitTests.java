package kletterverein.inventar;

import kletterverein.shop.Produkt;
import kletterverein.shop.ShopFormular;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mock;
import static org.salespointframework.core.Currencies.EURO;

// @SpringBootTest
public class ShopManagementUnitTests {
	private ShopKatalog mockShopKatalog;
	private UniqueInventory<UniqueInventoryItem> mockInventory;
	private ShopManagement shopManagement;
	private Produkt produkt1;
	private Produkt produkt2;

	@BeforeAll
	void setup() {
		mockShopKatalog  = mock(ShopKatalog.class);
		mockInventory = mock(UniqueInventory.class);
		shopManagement = new ShopManagement(mockShopKatalog, mockInventory);

		produkt1 = new Produkt(Money.of(3.33, EURO),"titel1","beschreibung1", "bild1");
		produkt2 = new Produkt(Money.of(4.33, EURO),"titel2","beschreibung2", "bild2");

	}

	// @Test
	void constructorTest() {
		assertEquals(shopManagement.findAllInInventory(), mockInventory.findAll());//???
	}

	/*@Test
	@Disabled
	public void testCreateProdukt() {
		ShopFormular shopFormular = new ShopFormular(
			produkt1.getTitel(),
			produkt1.getBeschreibung(),
			produkt1.getBild(),
			produkt1.getPrice().getNumber(),
			3);
		shopManagement.createProdukt(shopFormular);
		assertEquals(shopManagement.findAllInInventory().stream().toList().size(),1);
	}
	*/


}
