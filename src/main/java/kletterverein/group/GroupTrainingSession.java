package kletterverein.group;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.salespointframework.time.Interval;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class GroupTrainingSession {
  @Id
  @GeneratedValue
  private long id;

  public GroupTrainingSession(Interval trainingSessionInterval, List<GroupMember> trainingSessionAttendees) {
    this.trainingSessionInterval = trainingSessionInterval;
    this.trainingSessionAttendees = trainingSessionAttendees;
  }

  @OneToMany(cascade = CascadeType.ALL)
  private List<GroupMember> trainingSessionAttendees = new ArrayList<>();

  private Interval trainingSessionInterval;

  public Interval getTrainingSessionInterval() {
    return trainingSessionInterval;
  }

  public Iterable<GroupMember> getTrainingSessionAttendees() {
    return trainingSessionAttendees;
  }

  public Interval setTrainingSessionInterval(LocalDateTime start, LocalDateTime end) {
    Interval newInterval = Interval.from(start).to(end);
    trainingSessionInterval = newInterval;
    return trainingSessionInterval;
  }

  public Iterable<GroupMember> setTrainingSessionAttendees(List<GroupMember> newAttendees) {
    trainingSessionAttendees = newAttendees;
    return trainingSessionAttendees;
  }

}