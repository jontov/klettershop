package kletterverein.verleih;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Item extends Product {

    private String description;
    private String image;
    private int availableQuantity;
    private boolean isVerleihItem;

    @SuppressWarnings({ "unused", "deprecation" })
    public Item() {
    }

    public Item(String name, String description, String image, int availableQuantity) {
        super(name, Money.of(0, "EUR"));
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("description cannot be empty");
        }

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("image cannot be empty or null");
        }

        if (availableQuantity < 0) {
            throw new IllegalArgumentException("available Quantity cannot be less than 0");
        }

        this.description = description;
        this.image = image;
        this.availableQuantity = availableQuantity;
        this.isVerleihItem = true;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isVerleihItem() {
        return isVerleihItem;
    }

    public void setVerleihItem(boolean isVerleihItem) {
        this.isVerleihItem = isVerleihItem;
    }
}
