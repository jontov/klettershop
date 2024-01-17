package kletterverein.mitglieder;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.salespointframework.useraccount.Role;
import org.springframework.ui.Model;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.validation.BindingResult;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class MitgliedControllerTests {
	private MitgliedController mitgliedController;
	private MitgliederManagement mitgliederManagement;
	private Model model;
	private UserAccount userAccount;
	private Mitglied mitglied;
	private RegistrationForm registrationForm;

	@BeforeEach
	void setUp() {
		mitgliederManagement = mock(MitgliederManagement.class);
		model = mock(Model.class);
		mitgliedController = new MitgliedController(mitgliederManagement);
		userAccount = mock(UserAccount.class);
		mitglied = mock(Mitglied.class);
		registrationForm = mock(RegistrationForm.class);
	}

	@Test
	void showRegistrationFormTest() {
		String result = mitgliedController.showRegistrationForm(model, registrationForm);
		assertEquals("register", result);
	}

	@Test
	void showMembersTest() {
		String result = mitgliedController.showMembers(model);
		assertEquals("member-list", result);
	}

	//@Test
	//void deleteMitgliedTest() {
		//String username = "username";
		//String result = mitgliedController.deleteMitglied(username);
		//assertEquals("redirect:/admin/members", result);
	//}

	@Test
	void registerFail() {
		BindingResult result;
		result = mock(BindingResult.class);

		when(result.hasErrors()).thenReturn(true);

		String registerFail = mitgliedController.register(registrationForm, result, model);
		assertEquals("register", registerFail);
	}

	@Test
	void registerSuccess() {
		BindingResult result;
		result = mock(BindingResult.class);

		when(result.hasErrors()).thenReturn(false);
		MitgliederManagement.UsernameAndPassword usernameAndPassword = new MitgliederManagement.UsernameAndPassword(
				"username", "password");
		when(mitgliederManagement.createMitglied(registrationForm)).thenReturn(usernameAndPassword);

		String registerDone = mitgliedController.register(registrationForm, result, model);
		assertEquals("mitglied_registerSuccess", registerDone);
	}

	@Test
	void showRoleEditModalTest() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		when(mitgliederManagement.findMitgliedByUserId(userId)).thenReturn(Optional.of(mitglied));
		List<Role> roles = Arrays.asList(
				MitgliederManagement.MITGLIED_Role,
				MitgliederManagement.ADMIN_Role,
				MitgliederManagement.SHOP_Role,
				MitgliederManagement.VERLEIHMANAGER_Role,
				MitgliederManagement.EHRENAMT_Role,
				MitgliederManagement.GESCHAEFTSFUEHRUNG_Role,
				MitgliederManagement.GRUPPEN_Role,
				MitgliederManagement.POST_Role);

		String result = mitgliedController.showRoleEditModal(userId, model);
		assertEquals("mitglieder :: #changeRolleModal", result);

	}

	@Test
	void assignRoleTest() {
		String roleName = "role";
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		String result = mitgliedController.assignRole(userId, roleName);
		assertEquals("redirect:/admin/staff", result);
	}

	@Test
	void removeRoleTest() {
		String roleName = "role";
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		String result = mitgliedController.removeRole(userId, roleName);
		assertEquals("redirect:/admin/staff", result);
	}

	@Test
	void initializeChangeTestForLoggedInUser() {
		PasswortFormular passwortFormular = new PasswortFormular("password", "matchingPassword");
		Optional<UserAccount> user = Optional.of(userAccount);
		when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
		String result = mitgliedController.initializeChange(model, user);
		assertEquals("changePassword", result);
	}

	@Test
	void initializeChangeTestNotForLoggedInUser() {
		Optional<UserAccount> user = Optional.of(userAccount);
		when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.empty());
		String result = mitgliedController.initializeChange(model, user);
		assertEquals("redirect:/", result);
	}

	@Test
	void finalizeChangeTest() {
		PasswortFormular passwortFormular = new PasswortFormular("password", "matchingPassword");
		BindingResult result = mock(BindingResult.class);
		when(result.hasErrors()).thenReturn(false);
		when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
		String finalizeDone = mitgliedController.finalizeChange(passwortFormular, result, userAccount, model);
		assertEquals("mitglied_passwordChangeSuccess", finalizeDone);

	}

	@Test
	void loeschenBeantragenForLoggedInUser() {
		when(mitgliederManagement.findMitgliedByUserId(any())).thenReturn(Optional.of(mitglied));
		String result = mitgliedController.loeschenBeantragen(userAccount);
		assertEquals("loeschenAntragSuccess", result);
	}

	@Test
	void bestaetigeMitgliedTest() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		String result = mitgliedController.bestaetigeNeuesMitglied(userId);
		assertEquals("redirect:/admin/mitglieder/neu", result);
	}

	@Test
	void showProfileTest() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		when(mitgliederManagement.findMitgliedByUserId(userId)).thenReturn(Optional.of(mitglied));
		String result = mitgliedController.showProfile(userId, model);
		assertEquals("profile", result);
	}

	@Test
	void showProfileFail() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
		when(mitgliederManagement.findMitgliedByUserId(userId)).thenReturn(Optional.empty());
		String result = mitgliedController.showProfile(userId, model);
		assertEquals("redirect:/", result);
	}

	@Test
	void showMyProfileForLoggedInUser() {
		when(mitgliederManagement.findMitgliedByUserId(any())).thenReturn(Optional.of(mitglied));
		String result = mitgliedController.showMyProfile(userAccount, model);
		assertEquals("mitglied_profile_self", result);
	}

	@Test
	void showMyProfileForNotLoggedInUser() {
		when(mitgliederManagement.findMitgliedByUserId(any())).thenReturn(Optional.empty());
		String result = mitgliedController.showMyProfile(userAccount, model);
		assertEquals("redirect:/", result);
	}

	@Test
	void beantrageLoeschenForLoggedInUser() {
		when(mitgliederManagement.findMitgliedByUserId(any())).thenReturn(Optional.of(mitglied));
		String result = mitgliedController.beantrageLoeschen(userAccount);
		assertEquals("redirect:/", result);
	}

	@Test
	void zuLoeschendeMitgliederAnzeigenTest() {
		String result = mitgliedController.zuLoeschendeMitgliederAnzeigen(model);
		assertEquals("zuLoeschendeMitglieder", result);
	}

	@Test
	void neueMitgliederAnzeigenTest() {
		String result = mitgliedController.neueMitgliederAnzeigen(model);
		assertEquals("mitglieder_neu", result);
	}

	@Test
	void editProfileTest() {
		UserAccount.UserAccountIdentifier newUserId = UserAccount.UserAccountIdentifier.of("userId");
		String newAdress = "newAddress";
		String newIban = "newIban";
		when(mitgliederManagement.findMitgliedByUserId(any())).thenReturn(Optional.of(mitglied));

		String result = mitgliedController.editProfile(newUserId, newAdress, newIban);
		assertEquals("redirect:/profile", result);
	}

}
