package kletterverein.verleihcatalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import kletterverein.verleih.Item;
import org.junit.jupiter.api.Test;

public class ItemTests {

	@Test
	void constructorTest() {
		Item sampleItem = new Item("name", "description", "image" , 1);
		assertEquals("name", sampleItem.getName());
		assertEquals("description", sampleItem.getDescription());
		assertEquals("image", sampleItem.getImage());
		assertEquals(1, sampleItem.getAvailableQuantity());
	}
	@Test
	void itemNameTest() {
		assertThrows( IllegalArgumentException.class, () -> new Item(null, "description", "image" , 1), "name cannot be null");
		assertThrows( IllegalArgumentException.class, () -> new Item("", "description", "image" , 1), "name cannot be empty");
	}

	@Test
	void descriptionTest() {
		assertThrows( IllegalArgumentException.class, () -> new Item("name", null, "image" , 1), "description cannot be null");
		assertThrows( IllegalArgumentException.class, () -> new Item("name", "", "image" , 1), "description cannot be empty");
	}

	@Test
	void imageTest() {
		assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", null , 1), "image cannot be empty");
		assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", "" , 1), "image cannot be empty");
	}

	@Test
	void availableQuantityTest() {
		assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", "image" , -1), "Quantity cannot be negative");
	}
}
