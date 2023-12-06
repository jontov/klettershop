package kletterverein.verleih;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class VerleihFormular {

	@NotNull
	@NotEmpty
	private final String name;
	@NotNull
	@NotEmpty
	private final String description;
	@NotNull
	@NotEmpty
	private final int id;
	private int availableQuantity;
	@NotNull
	@NotEmpty
	private final String image;

	public VerleihFormular(String name, String description, int id, String image) {
		if (availableQuantity == 0) {
			throw new IllegalArgumentException("Quantity cannot be negative");
		}
		this.name = name;
		this.description = description;
		this.id = id;
		this.image = image;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public int getId() {
		return id;
	}

	public int getAvailableQuantity() {
		return availableQuantity;
	}

	public String getImage() {
		return image;
	}
}
