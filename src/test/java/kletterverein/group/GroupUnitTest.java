package kletterverein.group;

import kletterverein.mitglieder.Mitglied;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.time.Interval;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GroupUnitTest {
	Group group;

	@BeforeEach
	public void setUp() {
		group = new Group("Gruppe1", new ArrayList<>());
	}

	@Test
	public void testSetGroupLeader() {
		Mitglied futureLeader = Mockito.mock(Mitglied.class);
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
	public void testAttendees() {
		Mitglied m1 = Mockito.mock(Mitglied.class);
		GroupMember g1 = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, m1);
		List<GroupMember> liste = new ArrayList<>();
		liste.add(g1);
		group.setAttendees(liste);
		GroupMember g2 = new GroupMember();
		for (GroupMember groupMember : group.getAttendees()) {
			g2 = groupMember;
		}
		assertThat(g1).isEqualTo(g2);
	}

	@Test
	public void testGroupSession() {
		// tests add,remove,get
		Interval i = Mockito.mock(Interval.class);
		GroupTrainingSession session = new GroupTrainingSession(i);
		group.addSession(session);
		long id = session.getId();
		GroupTrainingSession session1 = group.getSessionById(id);
		assertThat(session).isEqualTo(session1);
		group.removeSession(session);
		assertThat(group.getSessions()).isEmpty();
	}

	@Test
	public void testName() {
		group.setName("this_name");
		assertThat(group.getName()).isEqualTo("this_name");
	}

	@Test
	public void testCreationDate() {
		LocalDateTime date1 = LocalDateTime.now();
		List<GroupMember> l = new ArrayList<>();
		GroupMember gm = Mockito.mock(GroupMember.class);
		l.add(gm);
		Group g1 = new Group("group", l);
		LocalDateTime date3 = LocalDateTime.now();
		// testet minuten
		if (date1.getMinute() == date3.getMinute()) {
			assertThat(g1.getCreationDate().getMinute()).isEqualTo(date1.getMinute());
		} else if (date1.getMinute() != g1.getCreationDate().getMinute()) {
			assertThat(g1.getCreationDate().getMinute()).isEqualTo(date3.getMinute());
		} else {
			System.out.println("Das hat einfach 2 Minuten gedauert ...");
		}
		// testet Stunden
		if (date1.getHour() == date3.getHour()) {
			assertThat(g1.getCreationDate().getHour()).isEqualTo(date1.getHour());
		} else if (date1.getHour() != g1.getCreationDate().getHour()) {
			assertThat(g1.getCreationDate().getHour()).isEqualTo(date3.getHour());
		}
		// testet Tage
		if (date1.getDayOfYear() == date3.getDayOfYear()) {
			assertThat(g1.getCreationDate().getDayOfYear()).isEqualTo(date1.getDayOfYear());
		} else if (date1.getDayOfYear() != g1.getCreationDate().getDayOfYear()) {
			assertThat(g1.getCreationDate().getDayOfYear()).isEqualTo(date3.getDayOfYear());
		}
		// testet Jahre
		if (date1.getYear() == date3.getYear()) {
			assertThat(g1.getCreationDate().getYear()).isEqualTo(date1.getYear());
		} else if (date1.getYear() != g1.getCreationDate().getYear()) {
			assertThat(g1.getCreationDate().getYear()).isEqualTo(date3.getYear());
		}
	}

	@Test
	public void testToString() {
		List<GroupMember> l = new ArrayList<>();
		l.add(Mockito.mock(GroupMember.class));
		Group g1 = new Group("group", l);
		int size = 0;
		for (GroupMember groupMember : g1.getAttendees()) {
			size++;
		}
		assertThat(g1.toString()).isEqualTo(
				"Group: " + g1.getName() + " with " + size + " members. Created on " + g1.getCreationDate().toString());
	}

	@Test
	public void testChangeGroupMemberStatus() {
		List<GroupMember> l = new ArrayList<>();
		GroupMember leader = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, true, Mockito.mock(Mitglied.class));
		GroupMember gm = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, Mockito.mock(Mitglied.class));
		GroupMember member = spy(gm);
		l.add(leader);
		l.add(member);

		Mockito.when(member.getId()).thenReturn((long) 1);
		Mockito.when(member.getStatusInGroup()).thenCallRealMethod();
		doCallRealMethod().when(member).setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
		doCallRealMethod().when(member).setStatusInGroup(GroupMember.GroupMemberStatus.INACTIVE);

		Group g1 = new Group("group", l);
		g1.changeMemberStatus(member.getId(), GroupMember.GroupMemberStatus.INACTIVE);
		assertThat(member.getStatusInGroup()).isEqualTo(GroupMember.GroupMemberStatus.INACTIVE);
		g1.changeMemberStatus(member.getId(), GroupMember.GroupMemberStatus.ACTIVE);
		assertThat(member.getStatusInGroup()).isEqualTo(GroupMember.GroupMemberStatus.ACTIVE);
	}

	@Test
	public void testAddMember() {
		Mitglied member = Mockito.mock(Mitglied.class);
		int size = 0;
		for (GroupMember gm : group.getAttendees()) {
			size++;
		}
		assertThat(size).isEqualTo(0);
		group.addMember(member);
		Mitglied member2 = Mockito.mock(Mitglied.class);
		int size1 = 0;
		for (GroupMember gm : group.getAttendees()) {
			size1++;
			member2 = gm.getMitglied();
		}
		assertThat(size1).isEqualTo(1);
		assertThat(member).isEqualTo(member2);
	}

	@Test
	public void testCalculateTotalTrainingHoursAndMinutesToPay() {
		LocalDateTime start1 = LocalDateTime.of(2000, 1, 1, 12, 0, 0, 0);
		LocalDateTime end1 = LocalDateTime.of(2000, 1, 1, 13, 0, 0, 0);
		Interval session1 = Interval.from(start1).to(end1);
		GroupTrainingSession hour1 = new GroupTrainingSession(session1);
		LocalDateTime startMinute1 = LocalDateTime.of(2000, 1, 1, 13, 0, 0, 0);
		LocalDateTime endMinute1 = LocalDateTime.of(2000, 1, 1, 13, 1, 0, 0);
		Interval intervalMinute1 = Interval.from(startMinute1).to(endMinute1);
		GroupTrainingSession minute1 = new GroupTrainingSession(intervalMinute1);

		LocalDateTime start2 = LocalDateTime.of(2000, 1, 2, 12, 0, 0, 0);
		LocalDateTime end2 = LocalDateTime.of(2000, 1, 2, 13, 0, 0, 0);
		Interval session2 = Interval.from(start2).to(end2);
		GroupTrainingSession hour2 = new GroupTrainingSession(session2);
		LocalDateTime startMinute2 = LocalDateTime.of(2000, 1, 1, 13, 0, 0, 0);
		LocalDateTime endMinute2 = LocalDateTime.of(2000, 1, 1, 13, 1, 0, 0);
		Interval intervalMinute2 = Interval.from(startMinute2).to(endMinute2);
		GroupTrainingSession minute2 = new GroupTrainingSession(intervalMinute2);

		group.addSession(hour1);
		group.addSession(minute1);
		group.addSession(hour2);
		group.addSession(minute2);

		assertThat(group.calculateTotalTrainingHoursAndMinutesToPay()).isEqualTo("2 Std. 2 Minuten");

		group.removeSession(minute1);
		group.removeSession(minute2);

		assertThat(group.calculateTotalTrainingHoursAndMinutesToPay()).isEqualTo("2 Std. ");

		group.removeSession(hour1);
		group.addSession(minute1);
		group.removeSession(hour2);
		group.addSession(minute2);

		assertThat(group.calculateTotalTrainingHoursAndMinutesToPay()).isEqualTo("0 Std. 2 Minuten");

	}
}
