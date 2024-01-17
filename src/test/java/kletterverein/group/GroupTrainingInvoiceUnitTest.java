package kletterverein.group;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

public class GroupTrainingInvoiceUnitTest {
	@Test
	public void testGetTotalHours() {
		Group group = Mockito.mock(Group.class);
		BusinessTime businessTime = Mockito.mock(BusinessTime.class);
		ArrayList<GroupTrainingSession> sessions = new ArrayList<>();
		LocalDateTime t1 = LocalDateTime.now();
		LocalDateTime t2 = LocalDateTime.now();
		LocalDateTime t3 = LocalDateTime.now();
		LocalDateTime t4 = LocalDateTime.now();
		Interval i1 = Interval.from(t1).to(t2);
		Interval i2 = Interval.from(t3).to(t4);
		sessions.add(new GroupTrainingSession(i1));
		sessions.add(new GroupTrainingSession(i2));

		GroupTrainingSessionInvoice invoice = new GroupTrainingSessionInvoice(businessTime, group, sessions);
		long time = i1.getDuration().toHours() + i2.getDuration().toHours();
		assertThat(invoice.getTotalTrainingMinutesToPay()).isEqualTo(time);
	}
}
