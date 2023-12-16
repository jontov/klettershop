package kletterverein.group;

import kletterverein.group.GroupTrainingSessionForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static java.lang.Math.floor;
import static java.lang.Math.sqrt;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.spy;

public class testGroupTrainingSessionForm {
	Long groupId;
	String groupName;
	GroupTrainingSessionForm form;
	@BeforeEach
	void setUp(){
		groupId = (long)1;
		groupName = "Name";
		form = new GroupTrainingSessionForm(groupId,groupName);
	}

	@Test
	public void testGetGroupId(){
		assertThat(form.getGroupId()).isEqualTo(groupId);
	}
	@Test
	public void testGetGroupName(){
		assertThat(form.getGroupName()).isEqualTo(groupName);
	}
	@Test
	public void testTrainingSessionInterval() {
		LocalDateTime start = LocalDateTime.now();
		for (int i=100;i!=0;i--){
			double a = floor(sqrt(i));
		}
		LocalDateTime end = LocalDateTime.now();
		Interval interval = Interval.from(start).to(end);
		GroupTrainingSessionForm form1 = spy(form);
		form1.trainingSessionIntervals = interval;

		assertThat(form1.getTrainingSessionIntervals()).isEqualTo(interval);
		assertThat(form1.getStart()).isEqualTo(start.toString());
		assertThat(form1.getEnd()).isEqualTo(end.toString());
		Mockito.verify(form1,Mockito.times(3));
	}
	@Test
	public void testToNewEntry(){
		LocalDateTime start = LocalDateTime.now();
		LocalDateTime end = LocalDateTime.now();
		Interval interval= Interval.from(start).to(end);
        form.trainingSessionIntervals = interval;
		GroupTrainingSession session1 = form.toNewEntry();
		GroupTrainingSession session2 = new GroupTrainingSession(interval);
		assertThat(session1.getTrainingSessionInterval()).isEqualTo(session2.getTrainingSessionInterval());
		assertThat(session1.getFormattedEnd()).isEqualTo(session2.getFormattedEnd());
		assertThat(session1.getFormattedStart()).isEqualTo(session2.getFormattedStart());
	}
}
