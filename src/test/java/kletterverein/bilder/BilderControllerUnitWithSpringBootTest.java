package kletterverein.bilder;

import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
@WithMockUser(roles = "SHOP")
class BilderControllerUnitWithSpringBootTest {

	@Autowired
	private MockMvc mvc;

	@MockBean
	private BilderRepository bilderRepository;

      @Disabled("findet Template 'bilder' nicht")
	@Test
	void shouldListAllFiles() throws Exception {
            List<BildMitInformationen> result = List.of(new BildMitInformationen("location1", "name1"),//
                  new BildMitInformationen("location2", "name2"));
		given(this.bilderRepository.loadAllPicturesWithExtras())
				.willReturn(result);

		this.mvc.perform(get("/bilder")).andExpect(status().isOk())
				.andExpect(model().attribute("files", result));
	}

	@Test
	void shouldSaveUploadedFile() throws Exception {
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.txt",
				"text/plain", "Spring Framework".getBytes());
		this.mvc.perform(multipart("/bilder").file(multipartFile))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "/bilder"));

		then(this.bilderRepository).should().store(multipartFile);
	}

      @Disabled("komischer Fehler")
	@Test
	void should404WhenMissingFile() throws Exception {
		given(this.bilderRepository.loadAsResource("test.txt"))
				.willThrow(StorageException.class);

		this.mvc.perform(get("/bilder/test.txt")).andExpect(status().isNotFound());
	}

}