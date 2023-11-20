package kickstart.catalog;
import static org.assertj.core.api.Assertions.*;

import kickstart.AbstractIntegrationTests;
import kickstart.verleih.Item;
import kickstart.verleih.VerleihKatalog;

import kickstart.verleih.VerleihKatalog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class VerleihKatalogIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	VerleihKatalog catalog;

	@Test
	void findAllItems() {
		Iterable<Item> result = catalog.findAll();
		assertThat(result).hasSize(1);
	}

}
