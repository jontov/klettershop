package kletterverein.group;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

public class GroupCreateEditFormUnitTest {
	String name;
	Long id;
	GroupCreateEditForm form;
	List<GroupMember> members = new ArrayList<>();
	GroupMember gm1;
	GroupMember gm2;

	@BeforeEach
	void setUp() {
		id = (long) 1;
		name = "0";
		form = new GroupCreateEditForm(name, id);
		gm1 = Mockito.mock(GroupMember.class);
		gm2 = Mockito.mock(GroupMember.class);
		members.add(gm1);
		members.add(gm2);
	}

	@Test
	public void testGetName() {
		assertThat(form.getName()).isEqualTo(name);
	}

	@Test
	public void testGetId() {
		assertThat(form.getId()).isEqualTo(id);
	}

	@Test
	public void testSetId() {
		form.setId((long) 2);
		assertThat(form.getId()).isEqualTo(2);
	}

	@Test
	public void testSetName() {
		form.setName("name");
		assertThat(form.getName()).isEqualTo("name");
	}

	@Test
	public void testAddGetContainsMembers() {
		assertThat(form.getMembers()).isEmpty();
		form.addMember(gm1);
		assertThat(form.getMembers()).contains(gm1);
		form.addMember(gm2);
		int size = 0;
		for (GroupMember member : form.getMembers()) {
			size++;
		}
		assertThat(size).isEqualTo(2);
		assertThat(form.getMembers()).contains(gm2);
		assertThat(form.containsMember(gm1)).isTrue();
		assertThat(form.containsMember(gm2)).isTrue();
		GroupMember gm3 = Mockito.mock(GroupMember.class);
		assertThat(form.containsMember(gm3)).isFalse();
	}

	@Test
	public void testSetMembers() {
		assertThat(form.getMembers().isEmpty()).isTrue();
		form.setMembers(members);
		int size = 0;
		for (GroupMember member : form.getMembers()) {
			size++;
		}
		assertThat(size).isEqualTo(members.size());
		assertThat(form.getMembers()).contains(gm1);
		assertThat(form.getMembers()).contains(gm2);
	}

	@Test
	public void testRemoveMembers() {
		form.setMembers(members);
		form.removeMember(gm2);
		assertThat(form.containsMember(gm2)).isFalse();
		assertThat(form.containsMember(gm1)).isTrue();
		int size = 0;
		for (GroupMember member : form.getMembers()) {
			size++;
		}
		assertThat(size).isEqualTo(1);
	}

	@Test
	public void testClearMembers() {
		form.setMembers(members);
		int size1 = 0;
		for (GroupMember member : form.getMembers()) {
			size1++;
		}
		assertThat(size1).isEqualTo(members.size());

		form.clearMembers();
		assertThat(form.getMembers()).isEmpty();
	}

	@Test
	public void testToNewEntry() {
		form.setMembers(members);
		Group group1 = new Group(name, members);
		Group group2 = form.toNewEntry();
		assertThat(group1.getAttendees()).isEqualTo(group2.getAttendees());
		assertThat(group1.getGroupLeader()).isEqualTo(group2.getGroupLeader());
		assertThat(group1.getName()).isEqualTo(group2.getName());
		assertThat(group1.getSessions()).isEqualTo(group2.getSessions());
	}
}
