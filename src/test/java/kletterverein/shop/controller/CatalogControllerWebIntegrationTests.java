
package kletterverein.shop.controller;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import kletterverein.shop.KatalogController;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogControllerWebIntegrationTests {

	@Autowired MockMvc mvc;
	@Autowired KatalogController controller;

	@Test
      @WithMockUser(username = "mitglied1", roles = "MITGLIED")
	void sampleMvcIntegrationTest() throws Exception {

		mvc.perform(get("/shopKatalog")) //
				.andExpect(status().isOk()) //
				.andExpect(model().attributeExists("catalog")) //
				.andExpect(model().attribute("catalog", is(not(emptyIterable()))));
	}
}
