package kletterverein.group;

import org.salespointframework.time.Interval;

public class GroupTrainingSessionForm {
  Interval trainingSessionIntervals;
  Long groupId;
  String groupName;

  public GroupTrainingSessionForm() {
  }

  public GroupTrainingSessionForm(Long groupId, String groupName) {
    this.groupId = groupId;
    this.groupName = groupName;
  }

  public Long getGroupId() {
    return groupId;
  }

  public String getGroupName() {
    return groupName;
  }

  public Interval getTrainingSessionIntervals() {
    return trainingSessionIntervals;
  }

  public GroupTrainingSession toNewEntry() {
    return new GroupTrainingSession(trainingSessionIntervals);
  }

  public String getStart() {
    return trainingSessionIntervals.getStart().toString();
  }

  public String getEnd() {
    return trainingSessionIntervals.getEnd().toString();
  }

}
