
package kletterverein.shop.controller;

import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.shop.*;
import kletterverein.verleih.InventarController;
import kletterverein.verleih.ItemManagement;
import kletterverein.verleih.VerleihKatalog;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Quantity;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import static org.salespointframework.core.Currencies.EURO;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.ui.Model;

public class InventarControllerIntergrationTests {
	private ShopManagement shopManagement;
	private ShopInventarController shopInventarController;

	public Model model;
	private ShopFormular shopFormular;
	Produkt produktNichtDa = new Produkt(Money.of(10, EURO),"name1","description1","image2");
	Produkt produktDa = new Produkt(Money.of(20, EURO),"name2","description2","image2");

	@BeforeEach
	void setUp() {
		model = mock(Model.class);

		shopFormular = mock(ShopFormular.class);

		shopManagement = mock(ShopManagement.class);
		when(shopManagement.findItemAusInventar(produktDa.getId())).thenReturn(new UniqueShopInventarItem(produktDa, Quantity.of(1L)));
		when(shopManagement.findProduktAusKatalog(produktDa.getId())).thenReturn(Optional.of(produktDa));

		shopInventarController = new ShopInventarController(shopManagement);
	}

	@Test
	void lagerTest() {
		String result = shopInventarController.lager(model);
		assertEquals("shop_inventar",result);
	}

	@Test
	void newProductTest() {
		String result = shopInventarController.neuesProdukt(model, shopFormular);
		assertEquals("shop_neu",result);
	}

	@Test
	void deletionTest() {
		Optional<Product.ProductIdentifier> productId = Optional.of(produktNichtDa.getId());
		String result = shopInventarController.entferneProdukt(productId);
		assertEquals("redirect:/shopInventar", result);

		//Optional leer:
		productId = Optional.empty();
		result = shopInventarController.entferneProdukt(productId);
		assertEquals("redirect:/shopInventar", result);
	}
	@Test
	void aendernSuccessTest() {
		Optional<Product.ProductIdentifier> productId = Optional.of(produktDa.getId());
		String result = shopInventarController.aendereProdukt(productId, model);
		assertEquals("shop_aendern", result);
	}
	@Test
	void aendernFailTest() {
		//Optional leer:
		Optional<Product.ProductIdentifier> productId = Optional.empty();
		String result = shopInventarController.aendereProdukt(productId, model);
		assertEquals("redirect:/shopInventar", result);
        assertFalse(model.containsAttribute("shopFormular"));


		//Produkt nicht im Inventar und Katalog
		productId = Optional.of(produktNichtDa.getId());
		result = shopInventarController.aendereProdukt(productId, model);
		assertEquals("redirect:/shopInventar", result);
        assertFalse(model.containsAttribute("shopFormular"));
      
	}

	@Test
	void aendereInDatenbankenTest() {
		Optional<Product.ProductIdentifier> productId = Optional.of(produktNichtDa.getId());
		String result = shopInventarController.aendereProduktInDatenbanken(productId, shopFormular);
		assertEquals("redirect:/shopInventar", result);

		//Optional leer:
		productId = Optional.empty();
		result = shopInventarController.aendereProduktInDatenbanken(productId, shopFormular);
		assertEquals("redirect:/shopInventar", result);
	}
	
	@Test 
	void nachbestellenAnzeigenSuccessTest(){
		Optional<Product.ProductIdentifier> productId = Optional.of(produktDa.getId());
		String result = shopInventarController.nachbestellenAnzeigen(productId, model);
		assertEquals("shop_nachbestellen", result);
	}

	@Test
	void nachbestellenAnzeigenFailTest(){
		//Optional leer:
		Optional<Product.ProductIdentifier> productId = Optional.empty();
		String result = shopInventarController.nachbestellenAnzeigen(productId, model);
		assertEquals("redirect:/", result);
		assertFalse(model.containsAttribute("anzahl"));
		

		//Produkt nicht im Inventar und Inventar
		productId = Optional.of(produktNichtDa.getId());
		result = shopInventarController.nachbestellenAnzeigen(productId, model);
		assertEquals("redirect:/", result);
		assertFalse(model.containsAttribute("anzahl"));
	
	}

	@Test
	void nachbestellenAktualisierenSuccessTest() {
		Optional<Product.ProductIdentifier> productId = Optional.of(produktDa.getId());
		String result = shopInventarController.nachbestellenAktualisieren(1, model, productId);
		assertEquals("shop_nachbestellen", result);
	}
	@Test
	void nachbestellenAktualisierenFailTest() {
		//Optional leer:
		Optional<Product.ProductIdentifier> productId = Optional.empty();
		String result = shopInventarController.nachbestellenAktualisieren(1, model, productId);
		assertEquals("redirect:/", result);
		assertFalse(model.containsAttribute("price"));

		//Produkt nicht im Inventar und Inventar
		productId = Optional.of(produktNichtDa.getId());
		result = shopInventarController.nachbestellenAktualisieren(1, model, productId);
		assertEquals("redirect:/", result);
		assertFalse(model.containsAttribute("price"));
	}

	@Test
	void nachbestellenAbschliessenSuccessTest(){
		Optional<Product.ProductIdentifier> productId = Optional.of(produktDa.getId());
		String result = shopInventarController.nachbestellenAbschliessen(1,  productId);
		assertEquals("redirect:/shopInventar", result);
	}
	@Test
	void nachbestellenAbschliessenFailTest(){
		//Optional leer:
		Optional<Product.ProductIdentifier> productId = Optional.empty();
		String result = shopInventarController.nachbestellenAbschliessen(1, productId);
		assertEquals("redirect:/", result);

		//Produkt nicht im Inventar und Inventar
		productId = Optional.of(produktNichtDa.getId());
		result = shopInventarController.nachbestellenAbschliessen(1, productId);
		assertEquals("redirect:/shopKatalog", result);
	}

}

