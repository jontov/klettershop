package kletterverein.verleihInventory;
import static org.hamcrest.CoreMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.core.StringEndsWith.endsWith;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class VerleihInventoryControllerIntegrationTests {
	@Autowired
	MockMvc mvc;

	@Test
	void preventsPublicAccessForStockOverview() throws Exception {
		mvc.perform(get("/verleihstock"))
				.andExpect(status().isFound())
				.andExpect(header().string(HttpHeaders.LOCATION, endsWith("/login")));
	}

	@Test

	@WithMockUser(username = "admin", roles = "ADMIN")
	void stockIsAccessibleForAdmin() throws Exception {
		mvc.perform(get("/verleihstock"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("verleihstock"));
	}

   
	@Test
	@WithMockUser(username = "verleih", roles = "VERLEIHMANAGER")
	void stockIsAccessibleForVerleihManager() throws Exception {
		mvc.perform(get("/verleihstock"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("verleihstock"));
	}

}
