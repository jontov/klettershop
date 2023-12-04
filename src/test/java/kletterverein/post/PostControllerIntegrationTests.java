package kletterverein.post;

import static org.assertj.core.api.Assertions.*;

import kletterverein.AbstractIntegrationTests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.junit.jupiter.api.Test;


class PostControllerIntegrationTests extends AbstractIntegrationTests{
      @Autowired PostController controller;

      @Test
      @SuppressWarnings("unchecked")
      void ControllerIntegrationTest(){
            Model model = new ExtendedModelMap();

            String returnedView = controller.startseite(model);

            assertThat(returnedView).isEqualTo("welcome");

            Iterable<Object> object = (Iterable<Object>) model.asMap().get("posts");

            assertThat(object).hasSize(4);
      }

      
      
}
