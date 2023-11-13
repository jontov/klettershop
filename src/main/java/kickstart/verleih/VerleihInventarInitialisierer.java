package kickstart.verleih;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import kickstart.verleih.Item;

/*
@Component
@Order(20)
public class VerleihInventarInitialisierer implements DataInitializer {
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final VerleihKatalog verleihKatalog;

	VerleihInventarInitialisierer(UniqueInventory<UniqueInventoryItem> inventory, VerleihKatalog verleihkatalog) {
		this.inventory = inventory;
		this.verleihKatalog = verleihkatalog;
	}

	@Override
	public void initialize() {
		verleihKatalog.findAll().forEach(item -> {
			if (inventory.findByProduct(item).isEmpty()) {
				inventory.save(new UniqueInventoryItem(item, Quantity.of(10)));
			}
		});
	}
}
*/