package kletterverein.time;
import org.salespointframework.time.BusinessTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class TimedEventListener {

    @Autowired
    private BusinessTime businessTime;

    public void advanceTimeByDays(int days) {
        businessTime.forward(Duration.ofDays(days));
    }

    public void advanceTimeByMonths(int months) {
        businessTime.forward(Duration.ofDays((long)months * 30));
    }

    public void resetToCurrentDate() {
        businessTime.reset();
    }
}
