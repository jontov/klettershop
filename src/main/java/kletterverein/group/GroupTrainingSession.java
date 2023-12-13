package kletterverein.group;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.salespointframework.time.Interval;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class GroupTrainingSession {
  @Id
  @GeneratedValue
  private long id;

  public GroupTrainingSession() {
  }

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

  public String getFormattedStart() {
    DateTimeFormatter germanFormatter = DateTimeFormatter.ofPattern("dd. MMMM yyyy, HH:mm:ss", Locale.GERMANY);

    return trainingSessionInterval.getStart().format(germanFormatter);
  }

  public String getFormattedEnd() {
    DateTimeFormatter germanFormatter = DateTimeFormatter.ofPattern("dd. MMMM yyyy, HH:mm:ss", Locale.GERMANY);

    return trainingSessionInterval.getEnd().format(germanFormatter);
  }

}