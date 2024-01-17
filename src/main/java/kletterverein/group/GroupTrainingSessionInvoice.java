package kletterverein.group;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.StreamSupport;

import org.javamoney.moneta.Money;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import org.salespointframework.time.BusinessTime;

@Entity
public class GroupTrainingSessionInvoice {
  @Id
  @GeneratedValue
  private Long id;

  private final LocalDateTime invoiceDate;
  private final LocalDateTime invoiceStartDate;
  private final LocalDateTime invoiceEndDate;
  @ManyToOne(cascade = CascadeType.DETACH)
  private final Group group;
  @ManyToOne(cascade = CascadeType.DETACH)
  private final GroupMember groupLeaderToTimeOfCreation;
  private final Money totalPay;
  private final List<Long> sessionIds;

  private long totalTrainingMinutesToPay;

  public GroupTrainingSessionInvoice() {
    this.group = null;
    this.groupLeaderToTimeOfCreation = null;
    this.invoiceDate = null;
    this.invoiceStartDate = null;
    this.invoiceEndDate = null;
    this.totalTrainingMinutesToPay = 0;
    this.totalPay = null;
    this.sessionIds = null;
  }

  public GroupTrainingSessionInvoice(BusinessTime businessTime,
      Group group, Iterable<GroupTrainingSession> sessions) {
    this.group = group;
    this.groupLeaderToTimeOfCreation = group.getGroupLeader();
    this.invoiceDate = businessTime.getTime();
    this.invoiceStartDate = TrainingSessionUtils.getEarliestStartDate(sessions);
    this.invoiceEndDate = TrainingSessionUtils.getLatestEndDate(sessions);
    this.totalTrainingMinutesToPay = TrainingSessionUtils.calculateTotalTrainingMinutesToPay(sessions);
    this.totalPay = TrainingSessionUtils.calculateTotalPay(sessions);
    List<Long> sessionIds = List.of(
        StreamSupport.stream(sessions.spliterator(), false)
            .map(GroupTrainingSession::getId)
            .toArray(Long[]::new));
    this.sessionIds = sessionIds;
  }

  public LocalDateTime getInvoiceDate() {
    return invoiceDate;
  }

  public Long getId() {
    return id;
  }

  public Group getGroup() {
    return group;
  }

  public long getTotalTrainingMinutesToPay() {
    return totalTrainingMinutesToPay;
  }

  public String getTotalTrainingTimeToPayString() {
    return totalTrainingMinutesToPay / 60 + " Std. " + totalTrainingMinutesToPay % 60 + " Minuten";
  }

  public Money getTotalPay() {
    return totalPay;
  }

  public String getTotalPayString() {
    return totalPay.toString();
  }

  public GroupMember getGroupLeaderToTimeOfCreation() {
    return groupLeaderToTimeOfCreation;
  }

  public LocalDateTime getInvoiceStartDate() {
    return invoiceStartDate;
  }

  public LocalDateTime getInvoiceEndDate() {
    return invoiceEndDate;
  }

  public Boolean isSessionIdContained(Long sessionId) {
    return sessionIds.contains(sessionId);
  }

  public String getInvoiceTitle() {
    String groupName = group.getName();

    return "Rechnung für Gruppe " + groupName;
  }

  public String getFormattedInvoiceDate() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY);
    return invoiceDate.format(formatter);
  }

  public String getFormattedInvoiceStartDate() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm", Locale.GERMANY);
    return invoiceStartDate.format(formatter);
  }

  public String getFormattedInvoiceEndDate() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm", Locale.GERMANY);
    return invoiceEndDate.format(formatter);
  }

}

class TrainingSessionUtils {
  static LocalDateTime getEarliestStartDate(Iterable<GroupTrainingSession> sessions) {
    return StreamSupport.stream(sessions.spliterator(), false)
        .map(session -> session.getTrainingSessionInterval().getStart())
        .min(LocalDateTime::compareTo)
        .orElse(LocalDateTime.MAX);
  }

  static LocalDateTime getLatestEndDate(Iterable<GroupTrainingSession> sessions) {
    return StreamSupport.stream(sessions.spliterator(), false)
        .map(session -> session.getTrainingSessionInterval().getEnd())
        .max(LocalDateTime::compareTo)
        .orElse(LocalDateTime.MIN);
  }

  static int calculateTotalHours(Iterable<GroupTrainingSession> sessions) {
    return StreamSupport.stream(sessions.spliterator(), false)
        .mapToInt(session -> session.getTrainingSessionInterval().getDuration().toHoursPart())
        .sum();
  }

  static long calculateTotalTrainingMinutesToPay(Iterable<GroupTrainingSession> sessions) {
    long total = 0;

    for (GroupTrainingSession session : sessions) {
      total += session.getTrainingSessionInterval().getDuration().toMinutes();
    }

    return total;
  }

  static Money calculateTotalPay(Iterable<GroupTrainingSession> sessions) {
    return Money.of(calculateTotalTrainingMinutesToPay(sessions) / 60 * 10, "EUR");
  }

}