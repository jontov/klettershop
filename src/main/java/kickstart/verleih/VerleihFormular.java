package kickstart.verleih;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class VerleihFormular {

	@NotNull
	private final String name;
	private final String description;
	@NotNull
	private final int id;
	private int availableQuantity;
	private final String image;

	public VerleihFormular(String name, String description, int id, String image) {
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
