package kletterverein.verleihInventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import kletterverein.verleih.VerleihFormular;

public class VerleihFormularTests {

    @Test
    void ConstructorTest() {
        VerleihFormular formular = new VerleihFormular("Kletterseil", "Hochwertiges Seil", 1, "image.jpg");
        assertEquals("Kletterseil", formular.getName());
        assertEquals("Hochwertiges Seil", formular.getDescription());
        assertEquals(1, formular.getAvailableQuantity());
        assertEquals("image.jpg", formular.getImage());
    }

    @Test
    void VerleihFormularNameTest() {
        assertThrows(IllegalArgumentException.class,
                () -> new VerleihFormular(null, "Hochwertiges Seil", 1, "image.jpg"), "Name cannot be null");
        assertThrows(IllegalArgumentException.class, () -> new VerleihFormular("", "Hochwertiges Seil", 1, "image.jpg"),
                "Name cannot be empty");
    }

    @Test
    void VerleihFormularDescriptionTest() {
        assertThrows(IllegalArgumentException.class, () -> new VerleihFormular("Kletterseil", null, 1, "image.jpg"),
                "Description cannot be null");
        assertThrows(IllegalArgumentException.class, () -> new VerleihFormular("Kletterseil", "", 1, "image.jpg"),
                "Description cannot be empty");
    }

    @Test
    void VerleihFormularImageTest() {
        assertThrows(IllegalArgumentException.class,
                () -> new VerleihFormular("Kletterseil", "Hochwertiges Seil", 1, null), "Image cannot be null");
        assertThrows(IllegalArgumentException.class,
                () -> new VerleihFormular("Kletterseil", "Hochwertiges Seil", 1, ""), "Image cannot be empty");
    }

    @Test
    void VerleihFormularAvailableQuantityTest() {
        assertThrows(IllegalArgumentException.class,
                () -> new VerleihFormular("Kletterseil", "Hochwertiges Seil", 0, "image.jpg"),
                "Quantity cannot be null");
        assertThrows(IllegalArgumentException.class,
                () -> new VerleihFormular("Kletterseil", "Hochwertiges Seil", -1, "image.jpg"),
                "Quantity cannot be negative");
    }

}
