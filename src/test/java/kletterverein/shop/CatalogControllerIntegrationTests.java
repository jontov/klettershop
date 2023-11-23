package kletterverein.shop;

import static org.assertj.core.api.Assertions.*;

import kletterverein.AbstractIntegrationTests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.junit.jupiter.api.Test;


class CatalogControllerIntegrationTests extends AbstractIntegrationTests{
      @Autowired KatalogController controller;

      @Test
      @WithMockUser(username = "mitglied1", roles = "MITGLIED")
      void ControllerIntegrationTest(){
            Model model = new ExtendedModelMap();

            String returnedView = controller.showCatalog(model);

            assertThat(returnedView).isEqualTo("shop_katalog");

            Iterable<Object> object = (Iterable<Object>) model.asMap().get("catalog");

            assertThat(object).hasSize(13);
      }
}