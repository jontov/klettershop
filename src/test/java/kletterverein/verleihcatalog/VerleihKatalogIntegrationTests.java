package kletterverein.verleihcatalog;
import static org.assertj.core.api.Assertions.*;

import kletterverein.AbstractIntegrationTests;
import kletterverein.verleih.Item;
import kletterverein.verleih.VerleihKatalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class VerleihKatalogIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	VerleihKatalog catalog;

	@Test
	void findAllItems() {
		Iterable<Item> result = catalog.findAll();
		assertThat(result).isNotEmpty();
	}

}
