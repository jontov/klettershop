package kickstart.verleih;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class VerleihFormular {
	@NotEmpty
	@NotNull
	private final String name;
	private final String beschreibung;
	private final int itemId;
	private int anzahl;
	private final String bild;

	public VerleihFormular(String name, String beschreibung, int itemId, String bild) {
		this.name = name;
		this.beschreibung = beschreibung;
		this.itemId = itemId;
		this.bild = bild;
	}

	public String getName() {
		return name;
	}

	public String getBeschreibung() {
		return beschreibung;
	}

	public int getItemId() {
		return itemId;
	}

	public int getAnzahl() {
		return anzahl;
	}

	public String getBild() {
		return bild;
	}
}
