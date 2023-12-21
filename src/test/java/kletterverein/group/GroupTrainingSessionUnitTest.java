package kletterverein.group;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static java.lang.Math.floor;
import static java.lang.Math.sqrt;
import static org.assertj.core.api.Assertions.*;
public class GroupTrainingSessionUnitTest {
	Interval interval;
	LocalDateTime start;
	LocalDateTime end;
	GroupTrainingSession session;
	DateTimeFormatter germanFormatter = DateTimeFormatter.ofPattern("dd. MMMM yyyy, HH:mm:ss", Locale.GERMANY);
	@BeforeEach
	void setUp(){
		start = LocalDateTime.now();
		for (int i=100;i!=0;i--){
			double a = floor(sqrt(i));
		}
		end = LocalDateTime.now();
		interval = Interval.from(start).to(end);
		session = new GroupTrainingSession(interval);
	}
	@Test
	public void testGetTrainingSessionInterval(){
		assertThat(session.getTrainingSessionInterval()).isEqualTo(interval);
	}
	@Test
	public void testSetTrainingSessionInterval(){
		LocalDateTime start2 = LocalDateTime.now();
		LocalDateTime end2 = LocalDateTime.now();
		Interval interval2 = Interval.from(start2).to(end2);
		assertThat(session.getTrainingSessionInterval()).isEqualTo(interval);
		session.setTrainingSessionInterval(start2,end2);
		assertThat(session.getTrainingSessionInterval()).isEqualTo(interval2);
	}
	@Test
	public void testGetId(){
		assertThat(session.getId().getClass()).isEqualTo(Long.class);
	}
	@Test
	public void testGetFormattetStart(){
		assertThat(session.getFormattedStart()).isEqualTo(start.format(germanFormatter));
	}
	@Test
	public void testGetFormattetEnd(){
		assertThat(session.getFormattedEnd()).isEqualTo(end.format(germanFormatter));
	}
}
