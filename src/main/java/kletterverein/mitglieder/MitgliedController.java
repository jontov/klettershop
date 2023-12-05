package kletterverein.mitglieder;

import org.salespointframework.useraccount.Role;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MitgliedController {

	private final MitgliederManagement mitgliederManagement;

	public MitgliedController(MitgliederManagement mitgliederManagement) {
		this.mitgliederManagement = mitgliederManagement;
	}

	@PostMapping("/admin/staff/createMitglied")
	public String createMitglied(@RequestParam("mitgliedName") String mitgliedName,
								 @RequestParam("rolle") String rolle) {

		Role role = Role.of(rolle);
		Mitglied newMitglied = mitgliederManagement.createCustomer(mitgliedName, "defaultPassword", role);

		// Redirect to the members page after creation
		return "redirect:/admin/staff";
	}

	@GetMapping("/admin/staff")
	public String showMitglieder(Model model) {
		// Fetch and add Mitglieder to the model for rendering in the template
		model.addAttribute("mitglieder", mitgliederManagement.findAll());

		return "mitglieder";
	}

	// Additional methods for updating roles, adding, and deleting members can be added here
}
