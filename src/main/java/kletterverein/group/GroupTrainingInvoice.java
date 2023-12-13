package kletterverein.group;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.springframework.cglib.core.Local;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class GroupTrainingInvoice {
  private @Id @GeneratedValue Long id;

  private LocalDateTime creationDate;
  private GroupMember trainer;
  private Long groupId;
  private ArrayList<GroupTrainingSession> sessions;

  public GroupTrainingInvoice() {
    // Default constructor
  }

  public GroupTrainingInvoice(GroupMember trainer, Long groupId, ArrayList<GroupTrainingSession> sessions) {
    this.trainer = trainer;
    this.groupId = groupId;
    this.sessions = sessions;
    this.creationDate = LocalDateTime.now();
  }

  public long getTotalHours() {
    long totalHours = 0;
    for (GroupTrainingSession session : sessions) {
      totalHours += session.getTrainingSessionInterval().toDuration().toHours();
    }
    return totalHours;
  }
}
