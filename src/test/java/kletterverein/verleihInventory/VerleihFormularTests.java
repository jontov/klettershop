package kletterverein.verleihInventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import kletterverein.verleih.Item;
import org.junit.jupiter.api.Test;

public class VerleihFormularTests {

    // erstelle item
    @Test
    void constructorTest() {
        Item sampleItem = new Item("name", "description", "image" , 1);
        assertEquals("name", sampleItem.getName());
        assertEquals("description", sampleItem.getDescription());
        assertEquals("image", sampleItem.getImage());
        assertEquals(1, sampleItem.getAvailableQuantity());
    }

    // teste name
    @Test
    void itemNameTest() {
        assertThrows( IllegalArgumentException.class, () -> new Item(null, "description", "image" , 1), "name cannot be null");
        assertThrows( IllegalArgumentException.class, () -> new Item("", "description", "image" , 1), "name cannot be empty");
    }

    @Test
    void itemDescriptionTest() {
        assertThrows( IllegalArgumentException.class, () -> new Item("name", null, "image" , 1), "description cannot be null");
        assertThrows( IllegalArgumentException.class, () -> new Item("name", "", "image" , 1), "description cannot be empty");
    }

    @Test 
    void itemImageTest() {
        assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", null , 1), "image cannot be empty");
        assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", "" , 1), "image cannot be empty");
    }

    @Test 
    void itemAvailableQuantityTest() {
        assertThrows( IllegalArgumentException.class, () -> new Item("name", "description", "image" , -1), "Quantity cannot be negative");
    }

    //getter test

    @Test
    void getNameTest() {
        Item sampleItem = new Item("name", "description", "image" , 1);
        assertEquals("name", sampleItem.getName());
    }

    @Test
    void getDescriptionTest() {
        Item sampleItem = new Item("name", "description", "image" , 1);
        assertEquals("description", sampleItem.getDescription());
    }

    @Test
    void getImageTest() {
        Item sampleItem = new Item("name", "description", "image" , 1);
        assertEquals("image", sampleItem.getImage());
    }

    @Test
    void getAvailableQuantityTest() {
        Item sampleItem = new Item("name", "description", "image" , 1);
        assertEquals(1, sampleItem.getAvailableQuantity());
    }

}
