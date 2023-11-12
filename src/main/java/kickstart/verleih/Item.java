package kickstart.verleih;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import org.salespointframework.catalog.Product;

@Entity
public class Item extends Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private ProductIdentifier id;
    private String name;
    private String description;
    private String image; 
    private int availableQuantity; 

    protected Item() {}

    public Item( String name,ProductIdentifier id, String description, String image, int availableQuantity) {
		//super();
		this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.availableQuantity = availableQuantity;
    }

    public ProductIdentifier getId() {
        return id;
    }

    public String getName() {
        return name;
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

