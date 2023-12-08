package kletterverein.mitglieder;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import kletterverein.group.GroupForm;
import kletterverein.group.GroupMember;
import org.salespointframework.useraccount.Role;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class MitgliedController {

	private final MitgliederManagement mitgliederManagement;


	public MitgliedController(MitgliederManagement mitgliederManagement) {
		this.mitgliederManagement = mitgliederManagement;
	}

	@GetMapping("/admin/staff")
	public String showMitglieder(Model model) {
		model.addAttribute("mitglieder", mitgliederManagement.findAll());
		return "mitglieder";
	}

	@GetMapping("/register")
	public String showRegistrationForm(Model model) {
		model.addAttribute("registrationForm", new RegistrationFormImpl());
		return "register";
	}

	@PostMapping("/register")
	public String register(@ModelAttribute RegistrationFormImpl registrationForm) {
		Mitglied newMitglied = mitgliederManagement.createCustomer(registrationForm);
		return "redirect:/login";
	}
}