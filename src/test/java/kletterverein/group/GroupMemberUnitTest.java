package kletterverein.group;

import kletterverein.mitglieder.Mitglied;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

public class GroupMemberUnitTest {
	GroupMember gm;
	UserAccount userAccount;
	Mitglied m;
	Mitglied member;
	@BeforeEach
	void setUp(){
		userAccount = Mockito.mock(UserAccount.class);
		member = new Mitglied(userAccount, LocalDate.of(2000, 1, 1), "1");
		gm = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE,false,member);
	}
	@Test
	public void testStatusInGroup(){
		GroupMember.GroupMemberStatus active = GroupMember.GroupMemberStatus.ACTIVE;
		GroupMember.GroupMemberStatus inactive = GroupMember.GroupMemberStatus.INACTIVE;

		gm.setStatusInGroup(active);
		assertThat(gm.getStatusInGroup()).isEqualTo(active);
		gm.setStatusInGroup(inactive);
		assertThat(gm.getStatusInGroup()).isEqualTo(inactive);
	}
	@Test
	public void testGroupLeader(){
		gm.setGroupLeader(false);
		assertThat(gm.isGroupLeader()).isEqualTo(false);
		gm.setGroupLeader(true);
		assertThat(gm.isGroupLeader()).isEqualTo(true);
	}
	@Test
	public void testGetMitglied(){
		assertThat(gm.getMitglied()).isEqualTo(member);
	}
	@Test
	public void testGetUserAccount(){
		assertThat(gm.getUserAccount()).isEqualTo(userAccount);
	}
	@Test
	public void testIsActive(){
		gm.setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
		assertThat(gm.isActive()).isEqualTo(true);
		gm.setStatusInGroup(GroupMember.GroupMemberStatus.INACTIVE);
		assertThat(gm.isActive()).isEqualTo(false);
	}
	@Test
	public void testGetId(){
		assertThat(gm.getId().getClass()).isEqualTo(Long.class);
	}
}
