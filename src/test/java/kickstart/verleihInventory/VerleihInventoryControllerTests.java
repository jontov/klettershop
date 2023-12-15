package kickstart.verleihInventory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Disabled;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import kickstart.verleih.Item;
import kickstart.verleih.VerleihKatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import kickstart.verleih.ItemManagement;
import kickstart.verleih.InventarController;

import java.util.*;


public class VerleihInventoryControllerTests {
	private UniqueInventory<UniqueInventoryItem> inventory;
	private VerleihKatalog verleihKatalog;
	private ItemManagement itemManagement;
	private InventarController inventarController;
	Item item1 = new Item("name1","description1","image1",5);
	Item item2 = new Item("name2","description2","image2", 10);

	@BeforeEach
	void setUp() {
		inventory = mock(UniqueInventory.class);
		verleihKatalog = mock(VerleihKatalog.class);
		itemManagement = mock(ItemManagement.class);
		inventarController = new InventarController(inventory,verleihKatalog,itemManagement);
	}
	@Test
	@WithMockUser(username = "verleih, admin1" , roles = "VERLEIHMANAGER, ADMIN")
	void stockTest() {
		UniqueInventoryItem uniqueItem1 = new UniqueInventoryItem(item1, Quantity.of(item1.getAvailableQuantity()));
		UniqueInventoryItem uniqueItem2 = new UniqueInventoryItem(item2, Quantity.of(item2.getAvailableQuantity()));

		when(inventory.findAll()).thenReturn(Streamable.of(uniqueItem1,uniqueItem2));
		when(verleihKatalog.findById(any())).thenReturn(Optional.of(item1));

		Streamable<UniqueInventoryItem> inventoryItems = itemManagement.findAllInInventory();


		Model model = mock(Model.class);
		String result = inventarController.stock(model);

		assertEquals("verleihstock", result);
	}

	@Test
	@WithMockUser(username = "verleih" , roles = "VERLEIHMANAGER")
	void showAddItemFormTest() {
		String viewAddItemForm = inventarController.showAddItemForm();
		assertEquals("verleihformular",viewAddItemForm);
	}
	@Test
	void addItemTest() {
		Model model = mock(Model.class);
		String successfullyAdded = inventarController.addItem("name","description","image",10,model);

		assertEquals("verleihformular",successfullyAdded);

	}
	@Test
	void deleteItemTest() {
		ProductIdentifier itemId = item1.getId();
		String successfullyDeleted = inventarController.deleteItem(itemId);

		assertEquals("redirect:/verleihstock",successfullyDeleted);
	}

	@Test
	void editItemTest() {
		ProductIdentifier itemId = item1.getId();
		String successfullyEdited = inventarController.editItem(itemId, "newName", "newDescription","newImage",5);

		assertEquals("redirect:/verleihstock", successfullyEdited);

	}

	@Test
	void showEditItemFormForExistingItemTest() {
		ProductIdentifier itemId = item1.getId();
		Model model = mock(Model.class);

		when(verleihKatalog.findById(itemId)).thenReturn(Optional.of(item1));

		String viewEditForm = inventarController.showEditItemForm(itemId,model);

		assertEquals("verleihformular",viewEditForm);
	}

	@Test
	void showEditItemFormForNonExistingItemTest() {
		ProductIdentifier itemId = item1.getId();
		Model model = mock(Model.class);

		when(verleihKatalog.findById(any())).thenReturn(Optional.empty());

		String viewEditForm = inventarController.showEditItemForm(itemId,model);

		assertEquals("redirect:/verleihstock", viewEditForm);
	}



}
