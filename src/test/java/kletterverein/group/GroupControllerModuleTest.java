package kletterverein.group;

import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.ui.Model;
import org.springframework.web.bind.support.SessionStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class GroupControllerModuleTest {
	GroupRepository groups;
	GroupController controller;
	Model model;
	GroupCreateEditForm form;
	MitgliederManagement customerManagement;
	GroupTrainingSessionInvoiceRepository groupTrainingInvoiceRepository;
	@Autowired
	UserAccountManagement users;
	UserAccount meUserAccount;
	UserAccount notMeUserAccount;
	Mitglied me;
	Mitglied notMe;

	@BeforeEach
	public void setUp() {
		if (users.findByUsername("me").isPresent()) {
			UserAccount meUserAccount = users.findByUsername("me").get();
			users.delete(meUserAccount);
		}
		if (users.findByUsername("notMe").isPresent()) {
			UserAccount notMeUserAccount = users.findByUsername("notMe").get();
			users.delete(notMeUserAccount);
		}
		groups = Mockito.mock(GroupRepository.class);
		customerManagement = Mockito.mock(MitgliederManagement.class);
		groupTrainingInvoiceRepository = Mockito.mock(GroupTrainingSessionInvoiceRepository.class);
		controller = new GroupController(groups, customerManagement, groupTrainingInvoiceRepository);
		model = Mockito.mock(Model.class);
		form = Mockito.mock(GroupCreateEditForm.class);
		meUserAccount = users.create("me", UnencryptedPassword.of("123"), Role.of("ADMIN"));
		notMeUserAccount = users.create("notMe", UnencryptedPassword.of("123"), Role.of("ADMIN"));
		me = new Mitglied(meUserAccount, null, null, null);
		notMe = new Mitglied(notMeUserAccount, null, null, null);

	}

	// soll testen, ob Iterator in myGroup richtig funktioniert und Abgleich stimmt
	// funktioniert noch nicht
	@Test
	public void testMyGroups() {
		Mitglied me = Mockito.mock(Mitglied.class);
		UserAccount myAccount = Mockito.mock(UserAccount.class);
		UserAccount.UserAccountIdentifier userAccountIdentifier = Mockito.mock(UserAccount.UserAccountIdentifier.class);

		Mockito.when(me.getUserAccount()).thenReturn(myAccount);
		Mockito.when(myAccount.getId()).thenReturn(userAccountIdentifier);

		// debugger sagt zu Zeile 48:
		// org.mockito.exceptions.misusing.WrongTypeOfReturnValue:
		// Boolean cannot be returned by getId()
		// getId() should return UserAccountIdentifier
		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
		Group group1 = new Group("myTestGroup1", new ArrayList<>());
		Group group2 = new Group("myTestGroup2", new ArrayList<>());
		group1.addMember(me);
		List<Group> list = new ArrayList<>();
		list.add(group1);
		list.add(group2);
		Mockito.when(groups.findAll()).thenReturn(list);

		controller.myGroups(sessionStatus, myAccount, model);

		// hier Abfrage/Test einfügen
		Mockito.verify(groups, Mockito.times(1)).findAll();
	}

	// testet, ob model.addAttribute abgefragt wird
	@Test
	public void testMyGroupsAddAttribute() {
		Mitglied me = Mockito.mock(Mitglied.class);
		UserAccount myAccount = Mockito.mock(UserAccount.class);
		UserAccount.UserAccountIdentifier userAccountIdentifier = Mockito.mock(UserAccount.UserAccountIdentifier.class);
		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
		Group group1 = new Group("myTestGroup1", new ArrayList<>());
		Group group2 = new Group("myTestGroup2", new ArrayList<>());

		Mockito.when(me.getUserAccount()).thenReturn(myAccount);
		Mockito.when(myAccount.getId()).thenReturn(userAccountIdentifier);

		List<Group> list = new ArrayList<>();
		list.add(group1);
		list.add(group2);

		Mockito.when(groups.findAll()).thenReturn(list);

		group1.addMember(me);

		controller.myGroups(sessionStatus, myAccount, model);

		Iterable<Group> myGroups = groups.findAll();

		List<Group> myGroupsList = new ArrayList<>();
		for (Group group : myGroups) {
			for (GroupMember groupMember : group.getAttendees()) {
				if (groupMember.getMitglied().equals(me)) {
					myGroupsList.add(group);
				}
			}
		}

		Iterable<Group> myGroupsIterable = myGroupsList;

		Mockito.verify(model, Mockito.times(1)).addAttribute("groups", myGroupsIterable);
	}

	// testet, ob groups.save() richtig aufgerufen wird
	@Test
	public void testCreateGroup() {
		String groupName = "Test Group";
		List<GroupMember> members = new ArrayList<>();
		Group group = new Group(groupName, members);

		Mockito.when(form.getName()).thenReturn(groupName);
		Mockito.when(form.getMembers()).thenReturn(Streamable.of(members));
		Mockito.when(groups.save(any(Group.class))).thenReturn(group);

		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);

		String result = controller.createGroup(sessionStatus, form, model);

		Mockito.verify(sessionStatus, times(1)).setComplete();
		Mockito.verify(model, times(1)).addAttribute("group", group);
		Mockito.verify(model, times(1)).addAttribute("index", 0L);
		assertEquals("redirect:/admin/all-groups", result);
	}

	@Test
	public void testRefreshMyGroups() throws Exception {
		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
		Group group1 = new Group("myTestGroup1", new ArrayList<>());
		group1.addMember(me);
		List<Group> list = new ArrayList<>();
		list.add(group1);
		Mockito.when(groups.findAll()).thenReturn(list);

		controller.refreshMyGroups(sessionStatus, meUserAccount, model);

		Mockito.verify(groups, times(1)).findAll();
		Mockito.verify(model, times(1)).addAttribute(eq("groups"), any());
	}

	@Test
	public void testRefreshAllGroups() throws Exception {
		SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);
		Group group1 = new Group("myTestGroup1", new ArrayList<>());
		group1.addMember(me);
		List<Group> list = new ArrayList<>();
		list.add(group1);
		Mockito.when(groups.findAll()).thenReturn(list);

		controller.refreshAllGroups(sessionStatus, model);

		Mockito.verify(groups, times(1)).findAll();
		Mockito.verify(model, times(1)).addAttribute(eq("groups"), any());
	}

	// testet, ob model.addAttribute abgefragt wird
	// @Disabled
	// @Test
	// public void testCreateGroupAddAttribute() {
	// String groupName = "Test Group";
	// List<GroupMember> members = new ArrayList<>();
	// Group group = new Group(groupName, members);

	// Mockito.when(form.getName()).thenReturn(groupName);
	// Mockito.when(form.getMembers()).thenReturn(Streamable.of(members));
	// Mockito.when(groups.save(any(Group.class))).thenReturn(group);

	// SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);

	// controller.createGroup(sessionStatus, form, model);

	// Mockito.verify(model, times(1)).addAttribute("group", group);
	// Mockito.verify(model, times(1)).addAttribute("index", 0L);
	// }

	// @Disabled
	// // testet, ob model.addAttribute abgefragt wird
	// @Test
	// public void testAllGroupsAddAttribute() {
	// SessionStatus sessionStatus = Mockito.mock(SessionStatus.class);

	// Group group = new Group("test3", new ArrayList<>());
	// List<Group> list = new ArrayList<Group>();
	// list.add(group);
	// Mockito.when(groups.findAll()).thenReturn(list);
	// controller.allGroups(sessionStatus, model);
	// Mockito.verify(model, Mockito.times(1)).addAttribute("groups",
	// groups.findAll());
	// }

}