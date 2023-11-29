package kletterverein.inventar;

import static org.hamcrest.CoreMatchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


import kletterverein.shop.KatalogController;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@AutoConfigureMockMvc
public class InventarControllerWebIntegrationTests {
	@Autowired MockMvc mvc;
	@Autowired KatalogController controller;


	@Test
	void preventsPublicAccessForInventoryPage() throws Exception {
		mvc.perform(get("/shopInventar"))
			.andExpect(status().isFound())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("/login")));
	}

	@Test
	@WithMockUser(username = "shop", roles = "SHOPMANAGER")
	void providesAccessForShopManager() throws Exception {
		mvc.perform(get("/shopInventar"))
			.andExpect(status().isOk())
			.andExpect(model()
				.attributeExists("inventar"));
	}
	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void providesAccessForAdmin() throws Exception {
		mvc.perform(get("/shopInventar"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("inventar"));
	}


	//genügt status().isOK()?
	@Test
	void preventsPublicAccessForNewItem() throws Exception {
		mvc.perform(get("/shopNewProdukt"))
			.andExpect(status().isFound())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("/login")));
	}
	@Test
	@WithMockUser(username = "shop", roles = "SHOPMANAGER")
	void providesNewItemAccessForShopManager() throws Exception {
		mvc.perform(get("/shopNewProdukt"))
			.andExpect(status().isOk());
	}
	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void providesNewItemAccessForAdmin() throws Exception {
		mvc.perform(get("/shopNewProdukt"))
			.andExpect(status().isOk());
	}


	//id zu richtiger id machen

	@Test
	void preventsPublicAccessForDeletion() throws Exception {
		mvc.perform(get("/deleteProdukt/{id}"))
			.andExpect(status().isFound())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("/login")));
	}

	//prüfen ob redirect; gibt ne funktion dafür
	@Test
	@WithMockUser(username = "shop", roles = "SHOPMANAGER")
	void providesDeletionAccessForShopManager() throws Exception {
		mvc.perform(get("/deleteProdukt/{id}"))
			.andExpect(status().isOk())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("redirect:/shopInventar")));
	}
	@Test
	@WithMockUser(username = "admin", roles = "ADMIN_ROLE")
	void providesDeletionAccessForAdmin() throws Exception {
		mvc.perform(get("/deleteProdukt/{id}"))
			.andExpect(status().isOk())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("redirect:/shopInventar")));
	}

	@Test
	void preventsPublicAccessForChanges() throws Exception {
		mvc.perform(get("/changeProdukt/{id}"))
			.andExpect(status().isFound())
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("/login")));
	}
	@Test
	@WithMockUser(username = "shop", roles = "SHOPMANAGER")
	void providesChangingAccessForShopManager() throws Exception {
		mvc.perform(get("/changeProdukt/{id}"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("shopFormular", "id"))
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("redirect:/shopInventar")));
	}
	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void providesChangingAccessForAdmin() throws Exception {
		mvc.perform(get("/changeProdukt/{id}"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("shopFormular", "id"))
			.andExpect(header()
				.string(HttpHeaders.LOCATION, endsWith("redirect:/shopInventar")));
	}
}
