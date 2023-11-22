
package kletterverein.shop;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogControllerWebIntegrationTests {

	@Autowired MockMvc mvc;
	@Autowired CatalogController controller;

	@Test
	void sampleMvcIntegrationTest() throws Exception {

		mvc.perform(get("/catalog")) //
				.andExpect(status().isOk()) //
				.andExpect(model().attributeExists("catalog")) //
				.andExpect(model().attribute("catalog", is(not(emptyIterable()))));
	}
}
