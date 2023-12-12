package kletterverein.group;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.util.Streamable;

public class GroupCreateEditForm {
  private String name;
  private List<GroupMember> members = new ArrayList<>();
  private Long id;

  public GroupCreateEditForm() {
  }

  public GroupCreateEditForm(String name) {
    this.name = name;
  }

  public GroupCreateEditForm(String name, Long id) {
    this.id = id;
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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
