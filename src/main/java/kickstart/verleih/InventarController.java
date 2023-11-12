package kickstart.verleih;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.stereotype.Controller;

@Controller
public class InventarController {
	private final UniqueInventory<UniqueInventoryItem> inventory;
	public InventarController(UniqueInventory inventory) {
		this.inventory = inventory;
	}

}
