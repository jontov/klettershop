package kletterverein.post;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.hamcrest.CoreMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogModuleTest {
	@Autowired PostKatalog postKatalog;
      @Autowired MockMvc mvc;

      
      @Test
      @Disabled
      void preventsPublicDeletionOfPosts() throws Exception{
            mvc.perform(post("/deletePost/id"))//
                  .andExpect(status().isFound())
                  .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/login")));
      }

	@Test
      @WithMockUser(username = "post", roles="POSTMANAGER")
	void verifiesDeletePostForPostManager() {
            int NumberBefore = postKatalog.findAll().toList().size();
            Post postToDelete = postKatalog.findAll().toList().get(0);
            postKatalog.deleteById(postToDelete.getId());
            assertThat(postKatalog.findById(postToDelete.getId())).isEmpty();
            assertThat(postKatalog.findAll().toList().size()).isEqualTo(NumberBefore-1);
      }
}
