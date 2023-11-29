package kletterverein.group;

import static org.assertj.core.api.Assertions.*;

import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class GroupControllerModuleTest {
	GroupRepository groups;
	GroupController controller;
	Model model;
	GroupForm form;
	MitgliederManagement customerManagement;
	@BeforeEach
	public void setUp(){
		groups = Mockito.mock(GroupRepository.class);
		customerManagement = Mockito.mock(MitgliederManagement.class);
		controller = new GroupController(groups,customerManagement);
		model = Mockito.mock(Model.class);
		form = Mockito.mock(GroupForm.class);
	}

	//soll testen, ob Iterator in myGroup richtig funktioniert und Abgleich stimmt
	//funktioniert noch nicht
	@Disabled
	@Test
	public void testMyGroups(){
		Mitglied me = Mockito.mock(Mitglied.class);
		UserAccount myAccount = Mockito.mock(UserAccount.class);
		UserAccount.UserAccountIdentifier userAccountIdentifier = Mockito.mock(UserAccount.UserAccountIdentifier.class);


		Mockito.when(me.getUserAccount()).thenReturn(myAccount);
		Mockito.when(myAccount.getId()).thenReturn(userAccountIdentifier);
		Mockito.when(userAccountIdentifier.equals(myAccount.getId())).thenReturn(true);
		// debugger sagt zu Zeile 48:
		//org.mockito.exceptions.misusing.WrongTypeOfReturnValue:
		//Boolean cannot be returned by getId()
		//getId() should return UserAccountIdentifier

		Group group1 = new Group("myTestGroup1");
		Group group2 = new Group("myTestGroup2");
		group1.addMember(me);
		List<Group> list = new ArrayList<>();
		list.add(group1);
		list.add(group2);
		Mockito.when(groups.findAll()).thenReturn(list);

		controller.myGroups(myAccount,model);

		// hier Abfrage/Test einfügen

	}

	//testet, ob model.addAttribute abgefragt wird
	@Test
	public void testMyGroupsAddAttribute(){

	}

	//testet, ob groups.save() richtig aufgerufen wird
	@Test
	public void testCreateGroup(){
		Group group = new Group("test1");
		Mockito.when(form.toNewEntry()).thenReturn(group);
		controller.createGroup(form,model);
		Mockito.verify(groups,Mockito.times(1)).save(group);
	}

	//testet, ob model.addAttribute abgefragt wird
	@Test
	public void testCreateGroupAddAttribute(){
		Group group = new Group("test2");
		List<Group> list = new ArrayList<Group>();
		list.add(group);
		Mockito.when(groups.count()).thenReturn((long)list.size());
		controller.createGroup(form,model);
		Mockito.verify(model,Mockito.times(1)).addAttribute("index", groups.count());
		Mockito.verify(model,Mockito.times(1)).addAttribute("group",null);
	}

	//testet, ob model.addAttribute abgefragt wird
	@Test
	public void testAllGroupsAddAttribute(){
		Group group = new Group("test3");
		List<Group> list = new ArrayList<Group>();
		list.add(group);
		Mockito.when(groups.findAll()).thenReturn(list);
		controller.allGroups(model);
		Mockito.verify(model,Mockito.times(1)).addAttribute("groups",groups.findAll());
	}


}
