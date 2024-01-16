package kletterverein.time;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;

@PreAuthorize("hasRole('ROLE_ADMIN')")
@Controller
public class TimeController {

    @Autowired
    private TimedEventListener timedEventListener;

    @GetMapping("/time-control")
    public String timeControlPage() {
        return "timeControl";
    }

    @PostMapping("/advance-day")
    public String advanceDay() {
        timedEventListener.advanceTimeByDays(1);
        return "redirect:/time-control";
    }

    @PostMapping("/advance-month")
    public String advanceMonth() {
        timedEventListener.advanceTimeByMonths(1);
        return "redirect:/time-control";
    }
}
