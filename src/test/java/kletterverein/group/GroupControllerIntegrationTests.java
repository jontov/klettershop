package kletterverein.group;

import static org.assertj.core.api.Assertions.*;

import kletterverein.AbstractIntegrationTests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import com.structurizr.configuration.User;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;

class GroupControllerIntegrationTests extends AbstractIntegrationTests {
      @Autowired
      GroupController controller;

      @Disabled
      @Test
      @WithMockUser(username = "mitglied1", roles = "MITGLIED")
      void AllGroupsIntegrationTest() {
            Model model = new ExtendedModelMap();

            String returnedView = controller.allGroups(model);

            assertThat(returnedView).isEqualTo("all-groups");

            Iterable<Object> object = (Iterable<Object>) model.asMap().get("groups");

            assertThat(object).hasSize(7);
      }

      @Disabled
      @Test
      @WithMockUser(username = "mitglied1", roles = "MITGLIED")
      void MyGroupsIntegrationTest() {
            Model model = new ExtendedModelMap();

            // get the mocked user from the @WithMockUser annotation and pass it to the
            // controller
            UserAccount user = (UserAccount) org.springframework.security.core.context.SecurityContextHolder
                        .getContext()
                        .getAuthentication().getPrincipal();
            String returnedView = controller.myGroups(user, model);

            assertThat(returnedView).isEqualTo("all-groups");

            Iterable<Object> object = (Iterable<Object>) model.asMap().get("groups");

            assertThat(object).hasSize(0);
      }
}