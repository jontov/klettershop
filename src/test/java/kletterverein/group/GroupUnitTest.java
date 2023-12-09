package kletterverein.group;

import kletterverein.mitglieder.Mitglied;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.bind.support.SessionStatus;

import java.lang.reflect.Member;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

public class GroupUnitTest {
	@Test
	public void testSetGroupLeader() {
		Mitglied futureLeader = Mockito.mock(Mitglied.class);
		Group group = new Group("Gruppe1", new ArrayList<>());
		group.addMember(futureLeader);
		GroupMember leader = new GroupMember(GroupMember.GroupMemberStatus.INACTIVE, false, futureLeader);
		for (GroupMember member : group.getAttendees()) {
			leader = member;
		}
		group.setGroupLeader(leader.getId());
		assertThat(leader.isGroupLeader()).isEqualTo(true);

	}

	@Test
	public void testGetGroupLeader() {
		Mitglied mitglied1 = Mockito.mock(Mitglied.class);
		Mitglied mitglied2 = Mockito.mock(Mitglied.class);
		Group group = new Group("Gruppe1", new ArrayList<>());
		group.addMember(mitglied1);
		group.addMember(mitglied2);
		GroupMember leader1 = new GroupMember(GroupMember.GroupMemberStatus.INACTIVE, false, mitglied1);

		Iterable<GroupMember> attendees = group.getAttendees();
		for (GroupMember member : attendees) {
			if (member.getMitglied() == mitglied1) {
				leader1 = member;
			}
		}
		long l = leader1.getId();
		group.setGroupLeader(l);
		assertThat(group.getGroupLeader().getMitglied()).isEqualTo(mitglied1);
	}

	@Test
	public void testAttendees(){
		Mitglied m1 = Mockito.mock(Mitglied.class);
		GroupMember g1 = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE,false, m1);
		Group group = new Group("Gruppe", new ArrayList<>());
		List<GroupMember> liste = new ArrayList<>();
		liste.add(g1);
		group.setAttendees(liste);
		GroupMember g2 = new GroupMember();
		for (GroupMember groupMember: group.getAttendees()){
			g2 = groupMember;
		}
		assertThat(g1).isEqualTo(g2);
	}
}
