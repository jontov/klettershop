package kletterverein.shop.controller;

import static org.hamcrest.core.StringEndsWith.endsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CartControllerIntegrationTests {
      @Autowired MockMvc mvc;
      
      @Test
      void preventsPublicAccessForCart() throws Exception{
            mvc.perform(get("/warenkorb"))//
                  .andExpect(status().isFound())//
                  .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/login")));//
      }

      @Disabled("Probleme mit Mocking @LoggedIn Optional<UserAccount>")
      @Test
      @WithMockUser(username = "mitglied1", roles="MITGLIED")
      void WarenkorbIsAccessibleForMember() throws Exception{
            mvc.perform(get("/warenkorb"))//
                  .andExpect(status().isOk());
      }
}
