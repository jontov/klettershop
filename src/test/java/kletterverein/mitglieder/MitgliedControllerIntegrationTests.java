package kletterverein.mitglieder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MitgliedControllerIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private MitgliederRepository mitgliederRepository;

	@Test
	public void testGetMitgliedById() throws Exception {
		// Arrange
		Mitglied mitglied = new Mitglied();
		when(mitgliederRepository.findById(any())).thenReturn(Optional.of(mitglied));

		// Act
		ResultActions resultActions = mockMvc.perform(get("/mitglieder/{id}", "sample-id"));

		// Assert
		resultActions.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(notNullValue())))
			.andExpect(jsonPath("$.fullName", is(nullValue()))); // Adjust this based on your actual JSON structure
	}

	@Test
	public void testCreateMitglied() throws Exception {
		// Arrange
		String requestJson = "{\"fullName\": \"Sample Member\"}"; // Adjust this based on your actual JSON structure
		when(mitgliederRepository.save(any())).thenReturn(new Mitglied());

		// Act
		ResultActions resultActions = mockMvc.perform(post("/mitglieder")
			.contentType(MediaType.APPLICATION_JSON)
			.content(requestJson));

		// Assert
		resultActions.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(notNullValue())))
			.andExpect(jsonPath("$.fullName", is(nullValue()))); // Adjust this based on your actual JSON structure
	}



}
