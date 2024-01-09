package kletterverein.group;

import static org.assertj.core.api.Assertions.*;

import kletterverein.AbstractIntegrationTests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.support.SessionStatus;

import com.structurizr.configuration.User;

import jakarta.mail.Session;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;

class GroupControllerIntegrationTests extends AbstractIntegrationTests {
	@Autowired
	GroupController controller;

	@Disabled
	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void allGroupsIntegrationTest() {
		Model model = new ExtendedModelMap();
		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
		String returnedView = controller.allGroups(sessionStatus, model);

		assertThat(returnedView).isEqualTo("all-groups");

		Iterable<Object> object = (Iterable<Object>) model.asMap().get("groups");

		assertThat(object).hasSize(1);
	}


//	@Disabled
//	@Test
//	@WithMockUser(username = "admin", roles = "ADMIN")
//	void myGroupsIntegrationTest() {
//		Model model = new ExtendedModelMap();
//		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
//
//		// get the mocked user from the @WithMockUser annotation and pass it to the
//		// controller
//		Object user = org.springframework.security.core.context.SecurityContextHolder
//			.getContext().getAuthentication().getPrincipal();
//		System.out.println(user);
//		String returnedView = controller.myGroups(sessionStatus, (UserAccount) user, model);
//		// schlägt fehl, da der User nicht auf UserAccount geschrieben werden kann
//		// hier bräuchte ich Zugriff auf den UserAcount von Admin
//
//		assertThat(returnedView).isEqualTo("my-groups");
//
//		Iterable<Object> object = (Iterable<Object>) model.asMap().get("groups");
//
//		assertThat(object).hasSize(0);
//	}
} 