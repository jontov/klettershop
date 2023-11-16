package kickstart.verleih;

import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Item extends Product {
 


    private String description;
    private String image; 
    private int availableQuantity;

	@SuppressWarnings({ "unused", "deprecation" })
	public Item() {}

    public Item( String name, String description, String image, int availableQuantity) {
		super(name, Money.of(0, "EUR"));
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

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImage(String image) {
        this.image = image;
    }

    
}

