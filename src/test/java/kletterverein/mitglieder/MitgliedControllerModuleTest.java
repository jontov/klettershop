package kletterverein.mitglieder;

import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliedController;
import kletterverein.mitglieder.MitgliederManagement;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MitgliedControllerModuleTest {

	@Autowired
	private MockMvc mockMvc;

	@Mock
	private MitgliederManagement mitgliederManagement;

	@InjectMocks
	private MitgliedController mitgliedController;

	@Test
	public void testCreateMitglied() throws Exception {
		// Arrange
		when(mitgliederManagement.createCustomer(any(), any(), any())).thenReturn(new Mitglied());

		// Act & Assert
		mockMvc.perform(post("/admin/staff/createMitglied")
				.param("mitgliedName", "John Doe")
				.param("rolle", "USER"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/admin/staff"));
	}

	// Additional tests for other controller methods can be added here
}
