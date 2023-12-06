package kletterverein.group;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.util.Streamable;

import jakarta.validation.constraints.NotBlank;

public class GroupForm {
	private String memberId;
  private final @NotBlank String name;
  private final List<GroupMember> members = new ArrayList<>();

  public GroupForm(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  Group toNewEntry() {
    return new Group(name);
  }

  public Streamable<GroupMember> getMembers() {
    return Streamable.of(members);
  }

  public void addMember(GroupMember member) {
    members.add(member);
  }

}
