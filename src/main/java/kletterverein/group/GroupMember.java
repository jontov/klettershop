package kletterverein.group;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import kletterverein.mitglieder.Mitglied;

@Entity
public class GroupMember {
  @Id
  @GeneratedValue
  private long id;

  @OneToOne
  private final Mitglied mitglied;

  public GroupMember() {
    this.mitglied = null;
  }

  public GroupMember(GroupMemberStatus statusInGroup, boolean isGroupLeader, Mitglied mitglied) {
    this.statusInGroup = statusInGroup;
    this.isGroupLeader = isGroupLeader;
    this.mitglied = mitglied;
  }

  public static enum GroupMemberStatus {
    ACTIVE, INACTIVE
  }

  private GroupMemberStatus statusInGroup = GroupMemberStatus.ACTIVE;
  private boolean isGroupLeader = false;

  public GroupMemberStatus getStatusInGroup() {
    return statusInGroup;
  }

  public boolean isGroupLeader() {
    return isGroupLeader;
  }

  public Mitglied getMitglied() {
    return mitglied;
  }

  public Long getId() {
    return id;
  }

  public Boolean isActive() {
    return statusInGroup == GroupMemberStatus.ACTIVE;
  }

  public void setStatusInGroup(GroupMemberStatus statusInGroup) {
    this.statusInGroup = statusInGroup;
  }

  public void setGroupLeader(boolean isGroupLeader) {
    this.isGroupLeader = isGroupLeader;
  }

  public UserAccount getUserAccount() {
    return mitglied.getUserAccount();
  }
}