package kletterverein.time;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

import org.salespointframework.time.BusinessTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;

@PreAuthorize("hasRole('ROLE_ADMIN')")
@Controller
public class TimeController {

    @Autowired
    private TimedEventListener timedEventListener;

    @Autowired
    BusinessTime businessTime;


    @GetMapping("/time-control")
    public String timeControlPage(Model model) {
        model.addAttribute("currentDate", businessTime.getTime().toLocalDate());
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

    @PostMapping("/reset-time")
    public String resetTime() {
        timedEventListener.resetToCurrentDate();
        return "redirect:/time-control";
    }
}
