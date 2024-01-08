package kletterverein.shop.controller;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.core.StringEndsWith.endsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import kletterverein.shop.KatalogController;

import org.junit.jupiter.api.Test;

@SpringBootTest
@AutoConfigureMockMvc
class KatalogControllerIntegrationTests{
      @Autowired KatalogController controller;

      @Autowired MockMvc mvc;

      @Test
      void preventsPublicAccessForCatalog() throws Exception{
            mvc.perform(get("/shopKatalog"))//
                  .andExpect(status().isFound())//
                  .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/login")));//
      }

      @Test
      @WithMockUser(username = "mitglied1", roles="MITGLIED")
      @SuppressWarnings("unchecked")
      void CatalogIsAccessibleForMember(){
            Model model = new ExtendedModelMap();

            String returnedView = controller.showCatalog(model);

            assertThat(returnedView).isEqualTo("shop_katalog");

            Iterable<Object> object = (Iterable<Object>) model.asMap().get("catalog");

            assertThat(object).hasSize(13);
      }     

}