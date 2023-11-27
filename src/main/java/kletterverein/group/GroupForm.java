package kletterverein.group;

import jakarta.validation.constraints.NotBlank;

public class GroupForm {
  private final @NotBlank String name;

  public GroupForm(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  Group toNewEntry() {
    return new Group(name);
  }

}
