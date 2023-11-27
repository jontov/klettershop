package kickstart.catalog;


import static org.assertj.core.api.Assertions.*;

import kickstart.AbstractIntegrationTests;



import kickstart.verleih.VerleihKatalogController;


import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;



public class CatalogControllerIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	VerleihKatalogController controller;

		@Test
		public void ControllerIntegrationTests() {
			Model model = new ExtendedModelMap();
			//Item sampleItem = new Item("test name", "test description", "test image", 5);


			String returnedView = controller.showCatalog(model);
			assertThat(returnedView).isEqualTo("verleihkatalog");
			Iterable<Object> object = (Iterable<Object>) model.asMap().get("items");
			assertThat(object).isNotNull();
			assertThat(object).hasSize(4);
		}
}