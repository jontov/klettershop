package kickstart.verleih;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import org.javamoney.moneta.Money;

import org.salespointframework.catalog.Product;

@Entity
public class Item extends Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)

    private String name;
    private String description;
    private String image; 
    private int availableQuantity;

	@SuppressWarnings({ "unused", "deprecation" })
	public Item() {}

    public Item( String name, Money price, String description, String image, int availableQuantity) {
		super(name,price);
        this.description = description;
        this.image = image;
        this.availableQuantity = availableQuantity;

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
}

