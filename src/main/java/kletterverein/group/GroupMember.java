package kletterverein.group;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class GroupMember {
  @Id
  @GeneratedValue
  private long id;

  public GroupMember(Long memberID, GroupMemberStatus statusInGroup, boolean isGroupLeader) {
    this.memberID = memberID;
    this.statusInGroup = statusInGroup;
    this.isGroupLeader = isGroupLeader;
  }

  public static enum GroupMemberStatus {
    ACTIVE, INACTIVE
  }

  private GroupMemberStatus statusInGroup = GroupMemberStatus.ACTIVE;
  private boolean isGroupLeader = false;
  private final Long memberID;

  public GroupMemberStatus getStatusInGroup() {
    return statusInGroup;
  }

  public boolean isGroupLeader() {
    return isGroupLeader;
  }

  public Long getMemberID() {
    return memberID;
  }

  public void setStatusInGroup(GroupMemberStatus statusInGroup) {
    this.statusInGroup = statusInGroup;
  }

  public void setGroupLeader(boolean isGroupLeader) {
    this.isGroupLeader = isGroupLeader;
  }
}