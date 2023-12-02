package kletterverein.verleihcatalog;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import kletterverein.AbstractIntegrationTests;
import kletterverein.verleih.Item;
import kletterverein.verleih.VerleihKatalog;

public class VerleihKatalogIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	VerleihKatalog catalog;

	@Test
	void findAllItems() {
		Iterable<Item> result = catalog.findAll();
		assertThat(result).isNotEmpty();
	}

}
