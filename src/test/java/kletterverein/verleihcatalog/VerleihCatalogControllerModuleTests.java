package kletterverein.verleihcatalog;

import kletterverein.verleih.VerleihKatalog;
import kletterverein.verleih.VerleihKatalogController;
import kletterverein.verleih.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.time.BusinessTime;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ui.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.salespointframework.catalog.Product.ProductIdentifier;

import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
public class VerleihCatalogControllerModuleTests {
	private VerleihKatalog catalog;
	private UniqueInventory<UniqueInventoryItem> inventory;
	private VerleihKatalogController controller;
	private BusinessTime businessTime;
	Page<Item> page;
	Model model;
	Item sampleItem = new Item("name","description","image", 10);

	@BeforeEach
	void setUp() {
		catalog = mock(VerleihKatalog.class);
		inventory = mock(UniqueInventory.class);
		businessTime = mock(BusinessTime.class);
		page = mock(Page.class);
		model = mock(Model.class);
		controller = new VerleihKatalogController (catalog , inventory , businessTime);
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void showCatalogTest () {
		Pageable pageable = Pageable.unpaged();
		when(catalog.findAll(pageable)).thenReturn(page);

		String viewCatalog = controller.showCatalog(model, pageable);

		assertEquals("verleihkatalog", viewCatalog);
	}

	@Test
	void searchItemTest() {
		String query = "exampleQuery";
		Pageable pageable = Pageable.unpaged();

		when(catalog.findByNameContainingIgnoreCase(query, pageable)).thenReturn(page);

		String foundItem = controller.searchItems(query, model, pageable);

		assertEquals("verleihkatalog", foundItem);
	}
	@Test
	void artikelDetail_ItemExists() {
		ProductIdentifier itemId = sampleItem.getId();

		when(catalog.findById(itemId)).thenReturn(Optional.of(sampleItem));

		String viewItemDetail = controller.artikelDetail(itemId,model);

		assertEquals("verleihitemdetail", viewItemDetail);

	}

	@Test
	void artikelDetail_ItemNotExists() {
		ProductIdentifier itemId = sampleItem.getId();

		when(catalog.findById(itemId)).thenReturn(Optional.empty());

		String viewName = controller.artikelDetail(itemId, model);

		assertEquals("redirect:/verleih", viewName);
	}

}
