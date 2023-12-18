package kletterverein.group;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import kletterverein.mitglieder.Mitglied;

@Entity
public class GroupMember {
  @Id
  @GeneratedValue
  private long id;

  @ManyToOne
  private final Mitglied mitglied;

  @ManyToOne(fetch = FetchType.LAZY)
  private Group group;

  public GroupMember() {
    this.mitglied = null;
  }

  public GroupMember(GroupMemberStatus statusInGroup, boolean isGroupLeader, Mitglied mitglied) {
    this.statusInGroup = statusInGroup;
    this.isGroupLeader = isGroupLeader;
    this.mitglied = mitglied;
  }

  public Group getGroup() {
    return group;
  }

  public void setGroup(Group group) {
    this.group = group;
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