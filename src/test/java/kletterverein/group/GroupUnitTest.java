package kletterverein.group;

import kletterverein.mitglieder.Mitglied;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.bind.support.SessionStatus;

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

}
