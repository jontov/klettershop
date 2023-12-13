package kletterverein.group;

import java.time.LocalDateTime;

import org.salespointframework.time.Interval;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class GroupTrainingSession {
  @Id
  @GeneratedValue
  private long id;

  public GroupTrainingSession(Interval trainingSessionInterval) {
    this.trainingSessionInterval = trainingSessionInterval;
  }

  private Interval trainingSessionInterval;

  public Interval getTrainingSessionInterval() {
    return trainingSessionInterval;
  }

  public Interval setTrainingSessionInterval(LocalDateTime start, LocalDateTime end) {
    Interval newInterval = Interval.from(start).to(end);
    trainingSessionInterval = newInterval;
    return trainingSessionInterval;
  }

  public Long getId() {
    return id;
  }

}