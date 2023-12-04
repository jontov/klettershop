package kletterverein.inventar;

import kletterverein.shop.InventarController;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest

public class InventarControllerIntegrationTests {

	@Autowired InventarController controller;
	@Test
	@Disabled
	@SuppressWarnings("unchecked")
	public void sampleControllerIntegrationTest() {

		Model model = new ExtendedModelMap();

		String returnedView = controller.lager(model);

		assertThat(returnedView).isEqualTo("shop_inventar");

		Iterable<Object> object = (Iterable<Object>) model.asMap().get("shop_inventar");

		assertThat(object).hasSize(13);
	}
}
