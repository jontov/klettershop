package kletterverein.group;

import kletterverein.group.GroupMember;
import kletterverein.group.GroupTrainingInvoice;
import kletterverein.group.GroupTrainingSession;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

public class GroupTrainingInvoiceUnitTest {
	@Test
	public void testGetTotalHours(){
		GroupMember trainer = Mockito.mock(GroupMember.class);
		Long id = (long)2;
		ArrayList<GroupTrainingSession> sessions= new ArrayList<>();
		LocalDateTime t1 = LocalDateTime.now();
		LocalDateTime t2 = LocalDateTime.now();
		LocalDateTime t3 = LocalDateTime.now();
		LocalDateTime t4 = LocalDateTime.now();
		Interval i1 = Interval.from(t1).to(t2);
		Interval i2 = Interval.from(t3).to(t4);
		sessions.add(new GroupTrainingSession(i1));
		sessions.add(new GroupTrainingSession(i2));

		GroupTrainingInvoice invoice = new GroupTrainingInvoice(trainer,id,sessions);
		long time = i1.getDuration().toHours() + i2.getDuration().toHours();
		assertThat(invoice.getTotalHours()).isEqualTo(time);
	}
}
