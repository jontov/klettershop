package kickstart.catalog;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import kickstart.verleih.VerleihKatalogController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class CatalogControllerWebIntegrationTests {
	@Autowired
	MockMvc mvc;
	@Autowired
	VerleihKatalogController controller;

	@Test
	public void MvcIntegrationTests() throws Exception {
		mvc.perform(get("/verleih"))
			.andExpect(status().isOk()) //
			.andExpect(model().attributeExists("catalog")) //
			.andExpect(model().attribute("catalog", is(not(emptyIterable()))));
	}

}
