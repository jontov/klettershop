package kletterverein.group;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.util.Streamable;

public class GroupTrainingSessionForm {
  private String name;
  private List<GroupMember> members = new ArrayList<>();

  public GroupTrainingSessionForm() {
  }

  public GroupTrainingSessionForm(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Streamable<GroupMember> getMembers() {
    return Streamable.of(members);
  }

  public void addMember(GroupMember member) {
    members.add(member);
  }

  public void setMembers(List<GroupMember> members) {
    this.members = members;
  }

  public void removeMember(GroupMember member) {
    members.remove(member);
  }

  public void clearMembers() {
    members.clear();
  }

  public boolean containsMember(GroupMember member) {
    return members.contains(member);
  }

  public Group toNewEntry() {
    return new Group(name, members);
  }

}
