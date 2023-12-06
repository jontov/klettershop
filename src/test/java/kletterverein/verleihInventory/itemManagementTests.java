package kletterverein.verleihInventory;

import kletterverein.verleih.ItemManagement;
import kletterverein.verleih.VerleihKatalog;
import kletterverein.verleih.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest

public class itemManagementTests {
	VerleihKatalog mockVerleihKatalog;
	UniqueInventory<UniqueInventoryItem> mockVerleihInventory;
	ItemManagement itemManagement;
	Item sampleItem = new Item("name","description","image", 10);

	@BeforeEach
	void setUp() {
		mockVerleihKatalog = mock(VerleihKatalog.class);
		mockVerleihInventory = mock(UniqueInventory.class);
		itemManagement = new ItemManagement(mockVerleihKatalog, mockVerleihInventory);
	}

	@Disabled
	@Test
	void findAllInInventory() {
		Item item1 = new Item("name1","description1","image1",5);
		Item item2 = new Item("name2","description2","image2", 10);


		mockVerleihKatalog.save(item1);
		mockVerleihKatalog.save(item2);


		mockVerleihInventory.save(new UniqueInventoryItem(item1, Quantity.of(item1.getAvailableQuantity())));
		mockVerleihInventory.save(new UniqueInventoryItem(item2,Quantity.of(item2.getAvailableQuantity())));

		Streamable<UniqueInventoryItem> inventoryItems = itemManagement.findAllInInventory();

		assertEquals(2, inventoryItems.toList().size());
	}

	@Test
	void addItemSuccess() {
		assertEquals("success", itemManagement.addItem(sampleItem));
	}

	@Test
	void addAlreadyExistedItem() {
		if (mockVerleihKatalog.existsByName(sampleItem.getName()) == true) {
			mockVerleihKatalog.save(sampleItem);
			assertEquals("exists", itemManagement.addItem(sampleItem));
		}
	}

	@Disabled
	@Test
	void deleteItemSuccess() {
		mockVerleihKatalog.save(sampleItem);
		ProductIdentifier itemId = sampleItem.getId();

		UniqueInventoryItem inventoryItem = new UniqueInventoryItem(sampleItem, Quantity.of(sampleItem.getAvailableQuantity()));
		mockVerleihInventory.save(inventoryItem);


		itemManagement.deleteItem(itemId);

		assertFalse(mockVerleihKatalog.findById(itemId).isPresent());
	}


	@Test
	void updateItemSuccess() {
    // Vor dem Aktualisieren des Artikels sicherstellen, dass er im Katalog vorhanden ist.
    mockVerleihKatalog.save(sampleItem); // Speichern Sie das sampleItem im Mock-Katalog
    ProductIdentifier itemId = sampleItem.getId();

    UniqueInventoryItem inventoryItem = new UniqueInventoryItem(sampleItem, Quantity.of(sampleItem.getAvailableQuantity()));
	when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
	when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(Optional.of(inventoryItem));

    // Artikel aktualisieren.
    itemManagement.updateItem(itemId, "new name", "new description", "new image",8);

	
    // Nach dem Aktualisieren des Artikels sicherstellen, dass er die erwarteten Werte hat.
    Optional<Item> updatedItem = mockVerleihKatalog.findById(itemId);

    assertTrue(updatedItem.isPresent());

    assertEquals("new name", updatedItem.get().getName());
    assertEquals("new description", updatedItem.get().getDescription());
    assertEquals("new image", updatedItem.get().getImage());
    assertEquals(8, updatedItem.get().getAvailableQuantity());
}




}


