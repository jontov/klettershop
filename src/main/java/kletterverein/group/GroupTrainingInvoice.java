package kletterverein.group;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.springframework.cglib.core.Local;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class GroupTrainingInvoice {
  private @Id @GeneratedValue Long id;

  private LocalDateTime creationDate;
  @OneToOne(cascade = CascadeType.ALL)
  private GroupMember trainer;
  private Long groupId;
  @OneToMany(cascade = CascadeType.ALL)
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
