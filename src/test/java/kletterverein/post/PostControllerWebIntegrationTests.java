package kletterverein.post;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Iterator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerWebIntegrationTests {

	@Autowired MockMvc mvc;
	@Autowired PostController controller;

	@Test
	void sampleMvcIntegrationTest() throws Exception {

		mvc.perform(get("/index")) //
				.andExpect(status().isOk()) //
				.andExpect(model().attributeExists("posts")) //
				.andExpect(model().attribute("posts", is(not(emptyIterable()))));
	}

      @Test
      @WithMockUser(username = "post", roles = "POSTMANAGER")
      @SuppressWarnings("unchecked")
      void deleteOfPostPerUrl() throws Exception{
            Model model = new ExtendedModelMap();

            controller.startseite(model);
            Iterable<Post> posts = (Iterable<Post>) model.asMap().get("posts");
            Iterator<Post> iter = posts.iterator();
            Post toDeletePost = iter.next();

            mvc.perform(post("/deletePost/"+toDeletePost.getId())) //
                        .andExpect(status().isFound());
      }
}
