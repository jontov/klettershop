package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import kletterverein.AbstractIntegrationTests;

@AutoConfigureMockMvc
@SpringBootTest
@WithMockUser(roles = "SHOP")
class BilderControllerIntegrationTests extends AbstractIntegrationTests{
      @Autowired
	private MockMvc mvc;
      private Path rootLocation = Paths.get(new SpeicherEigenschaften().getLocation());
      @Autowired
      private BilderRepository bilderRepository;

      void createDummyFiles(){
            MockMultipartFile fileObj1 = new MockMultipartFile("name1", "file1.txt", "text_plain",//
                  "SpringBoot".getBytes());
            MockMultipartFile fileObj2 = new MockMultipartFile("name2", "file2.txt", "text_plain",//
                  "SpringBoot".getBytes());
            MockMultipartFile fileObj3 = new MockMultipartFile("name3", "file3.txt", "text_plain",//
                  "SpringBoot".getBytes());
            bilderRepository.store(fileObj1);
            bilderRepository.store(fileObj2);
            bilderRepository.store(fileObj3);
      }

      @AfterAll
      void deleteDummyFiles(){
            bilderRepository.delete("file1.txt");
            bilderRepository.delete("file2.txt");
            bilderRepository.delete("file3.txt");
      }

      @Disabled("kann nicht Template 'bilder' resolven")
      @Test
	void shouldListAllFiles() throws Exception {
            List<BildMitInformationen> result = Stream.of("test1.txt", "test2.txt", "test3.txt",//
                  "Shop_Produkt_Icon.png").map(name ->
                  new BildMitInformationen("https://localhost/bilder/"+name, name)).toList();

            this.mvc.perform(get("/bilder")).andExpect(status().isOk())
				.andExpect(model().attribute("files", result));
	}

      @Test
      void bildDownloadenTest() throws Exception{
            createDummyFiles();
            mvc.perform(get("/bilder/file1.txt")).andExpect(status().isOk());
      }

      @Test
	void shouldSaveUploadedFile() throws Exception {
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.txt",
				"text/plain", "Spring Framework".getBytes());
		mvc.perform(multipart("/bilder").file(multipartFile))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "/bilder"));

		assertTrue(Files.exists(rootLocation.resolve("test.txt")));
            bilderRepository.delete("test.txt");
	}

}
