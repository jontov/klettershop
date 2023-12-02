package kickstart.verleihcatalog;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import kickstart.AbstractIntegrationTests;
import kickstart.verleih.Item;
import kickstart.verleih.VerleihKatalog;

public class VerleihKatalogIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	VerleihKatalog catalog;

	@Test
	void findAllItems() {
		Iterable<Item> result = catalog.findAll();
		assertThat(result).isNotEmpty();
	}

}
