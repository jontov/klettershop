package kletterverein.verleih;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class VerleihFormular {


	private final String name;
	private final String description;
	private int availableQuantity;
	private final String image;

	public VerleihFormular(String name, String description, int availableQuantity, String image) {
		if (availableQuantity == 0 || availableQuantity < 0 ) {
			throw new IllegalArgumentException("Quantity cannot be negative");
		}
		if (image == null || image.isEmpty()) {
			throw new IllegalArgumentException("Image cannot be null");
		}
		if (description == null || description.isEmpty()) {
			throw new IllegalArgumentException("Description cannot be null");
		}
		if (name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Name cannot be null");
		}

		this.name = name;
		this.description = description;
		this.availableQuantity = availableQuantity;
		this.image = image;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public int getAvailableQuantity() {
		return availableQuantity;
	}

	public String getImage() {
		return image;
	}
}
