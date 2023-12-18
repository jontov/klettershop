package kletterverein.group;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import kletterverein.mitglieder.Mitglied;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Group {

  private @Id @GeneratedValue Long id;

  private String name;

  private LocalDateTime creationDate;

  @OneToMany(cascade = CascadeType.ALL)
  private final List<GroupMember> attendees = new ArrayList<>();

  @OneToMany(cascade = CascadeType.ALL)
  private final List<GroupTrainingSession> sessions = new ArrayList<>();

  public Group() {
    // Default constructor
  }

  public Group(String name, List<GroupMember> members) {
    this.name = name;
    this.attendees.addAll(members);
    this.creationDate = LocalDateTime.now();
  }

  public static enum GroupStatus {
    ACTIVE, CLOSED
  }

  public Iterable<GroupMember> getAttendees() {
    return attendees;
  }

  public void setAttendees(List<GroupMember> attendees) {
    this.attendees.clear();
    this.attendees.addAll(attendees);
  }

  public Iterable<GroupTrainingSession> getSessions() {
    return sessions;
  }

  public Iterable<GroupTrainingSession> getSessionsSorted() {
    sessions.sort(
        (s1, s2) -> s1.getTrainingSessionInterval().getStart().compareTo(s2.getTrainingSessionInterval().getStart()));
    return sessions;
  }

  public GroupMember getGroupLeader() {
    for (GroupMember member : attendees) {
      if (member.isGroupLeader()) {
        return member;
      }
    }
    return null;
  }

  public GroupMember setGroupLeader(Long memberId) {
    GroupMember oldLeader = getGroupLeader();
    for (GroupMember member : attendees) {
      if (member.getId() == memberId) {
        member.setGroupLeader(true);
        member.setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
        if (oldLeader != null) {
          oldLeader.setGroupLeader(false);
        }
        return member;
      }
    }
    return null;
  }

  public GroupMember addMember(Mitglied member) {
    // Check if the member is already part of this group
    for (GroupMember groupMember : attendees) {
      if (groupMember.getMitglied().equals(member)) {
        throw new IllegalArgumentException("Member already in this group");
      }
    }

    GroupMember newMember = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, member);
    newMember.setGroup(this);
    attendees.add(newMember);
    return newMember;
  }

  public Long changeMemberStatus(Long memberID, GroupMember.GroupMemberStatus newStatus) {
    for (GroupMember member : attendees) {
      if (member.getId() == memberID && member.getId() != getGroupLeader().getId()) {
        member.setStatusInGroup(newStatus);
        return member.getId();
      }
    }
    return null;
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String newName) {
    this.name = newName;
  }

  public LocalDateTime getCreationDate() {
    return creationDate;
  }

  public String toString() {
    return "Group: " + name + " with " + attendees.size() + " members. Created on " + creationDate.toString();
  }

  public void addSession(GroupTrainingSession session) {
    sessions.add(session);
  }

  public void removeSession(GroupTrainingSession session) {
    sessions.remove(session);
  }

  public GroupTrainingSession getSessionById(Long sessionId) {
    for (GroupTrainingSession session : sessions) {
      if (session.getId() == sessionId) {
        return session;
      }
    }
    return null;
  }

  public String calculateTotalTrainingHoursAndMinutesToPay() {
    long fullHours = 0;

    for (GroupTrainingSession session : sessions) {
      fullHours += session.getTrainingSessionInterval().getDuration().toHours();
    }

    System.out.println("Full hours: " + fullHours);

    long minutes = 0;
    for (GroupTrainingSession session : sessions) {
      minutes += session.getTrainingSessionInterval().getDuration().toMinutes();
    }

    minutes = minutes - (fullHours * 60);
    StringBuilder sb = new StringBuilder();

    sb.append(fullHours + " Std. ");

    if (minutes > 0) {
      sb.append(minutes + " Minuten");
    }

    return sb.toString();
  }

}
