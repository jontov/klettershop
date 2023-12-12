package kickstart.verleihInventory;

import kickstart.verleih.ItemManagement;
import kickstart.verleih.VerleihKatalog;
import kickstart.verleih.Item;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

	@Test
	void findAllInInventory() {
		Item item1 = new Item("name1", "description1", "image1", 5);
		Item item2 = new Item("name2", "description2", "image2", 10);

		UniqueInventoryItem uniqueItem1 = new UniqueInventoryItem(item1, Quantity.of(item1.getAvailableQuantity()));
		UniqueInventoryItem uniqueItem2 = new UniqueInventoryItem(item2, Quantity.of(item2.getAvailableQuantity()));
		
		when(mockVerleihInventory.findAll()).thenReturn(Streamable.of(uniqueItem1, uniqueItem2));
		
		Streamable<UniqueInventoryItem> inventoryItems = itemManagement.findAllInInventory();
		
		assertEquals(2, inventoryItems.toList().size());
	}


	

	@Test
    void addItemSuccess() {
        when(mockVerleihKatalog.existsByName(sampleItem.getName())).thenReturn(false);

        assertEquals("success", itemManagement.addItem(sampleItem));

        verify(mockVerleihKatalog).save(sampleItem);
        verify(mockVerleihInventory).save(any(UniqueInventoryItem.class));
    }

	@Test
    void addAlreadyExistedItem() {
        when(mockVerleihKatalog.existsByName(sampleItem.getName())).thenReturn(true);

        assertEquals("exists", itemManagement.addItem(sampleItem));

        verify(mockVerleihKatalog, never()).save(sampleItem);
    }

	

    void deleteItemSuccess() {
		mockVerleihKatalog.save(sampleItem);
        ProductIdentifier itemId = sampleItem.getId();
        when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
        when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(Optional.of(new UniqueInventoryItem(sampleItem, Quantity.of(sampleItem.getAvailableQuantity()))));

        itemManagement.deleteItem(itemId);

        verify(mockVerleihKatalog).deleteById(itemId);
        verify(mockVerleihInventory).delete(any(UniqueInventoryItem.class));
		assertFalse(mockVerleihKatalog.findById(itemId).isPresent());
    }


	@Test
	void updateItemSuccess() {
    
    mockVerleihKatalog.save(sampleItem); 
    ProductIdentifier itemId = sampleItem.getId();

    UniqueInventoryItem inventoryItem = new UniqueInventoryItem(sampleItem, Quantity.of(sampleItem.getAvailableQuantity()));
	when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
	when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(Optional.of(inventoryItem));
 
    itemManagement.updateItem(itemId, "new name", "new description", "new image",8);

    Optional<Item> updatedItem = mockVerleihKatalog.findById(itemId);

    assertTrue(updatedItem.isPresent());

    assertEquals("new name", updatedItem.get().getName());
    assertEquals("new description", updatedItem.get().getDescription());
    assertEquals("new image", updatedItem.get().getImage());
    assertEquals(8, updatedItem.get().getAvailableQuantity());
}




}


