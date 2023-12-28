package kletterverein.shop;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.springframework.boot.test.context.SpringBootTest;

import kletterverein.mitglieder.MitgliederManagement;

import static org.mockito.Mockito.mock;
import static org.salespointframework.core.Currencies.EURO;

// @SpringBootTest
public class ShopManagementUnitTests {
	private ShopKatalog mockShopKatalog;
	private ShopInventar mockInventory;
	private ShopManagement shopManagement;
      private MitgliederManagement mockMitglieder;
	private Produkt produkt1;
	private Produkt produkt2;

	@BeforeAll
	void setup() {
		mockShopKatalog  = mock(ShopKatalog.class);
		mockInventory = mock(ShopInventar.class);
            mockMitglieder = mock(MitgliederManagement.class);
		shopManagement = new ShopManagement(mockShopKatalog, mockInventory, mockMitglieder);

		produkt1 = new Produkt(Money.of(3.33, EURO),"titel1","beschreibung1", "bild1");
		produkt2 = new Produkt(Money.of(4.33, EURO),"titel2","beschreibung2", "bild2");

	}

	// @Test
	void constructorTest() {
		assertEquals(shopManagement.findInInventorySortedByMenge(false), mockInventory.findSortedByMenge(false));//???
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
