package kletterverein.verleihcatalog;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import kletterverein.verleih.VerleihKatalogController;

@SpringBootTest
@AutoConfigureMockMvc
public class VerleihCatalogControllerWebIntegrationTests {
	@Autowired
	MockMvc mvc;
	@Autowired
	VerleihKatalogController controller;



	@Test
	public void MvcIntegrationTests() throws Exception {
		mvc.perform(get("/verleih"))
			.andExpect(status().isOk()) //
			.andExpect(model().attributeExists("page")) //
			.andExpect(model().attribute("page", is(not(emptyIterable()))));
	}

}
