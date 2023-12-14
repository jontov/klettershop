package kletterverein.mitglieder;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import kletterverein.group.GroupForm;
import kletterverein.group.GroupMember;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;

import java.util.*;
import java.util.stream.Collectors;

import static io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse.*;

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

	@GetMapping("/admin/staff/roles")
	public String showRoleEditModal(@RequestParam("userId") UserAccount.UserAccountIdentifier userId, Model model) {
		Mitglied mitglied = mitgliederManagement.findById(userId);

		List<Role> roles = Arrays.asList(
			MitgliederManagement.MITGLIED_ROLE,
			MitgliederManagement.ADMIN_ROLE,
			MitgliederManagement.SHOPMANAGER_ROLE,
			MitgliederManagement.VERLEIHMANAGER_ROLE,
			MitgliederManagement.GESCHAEFTSFUEHRUNG_ROLE
			// Add other roles as needed
		);

		model.addAttribute("mitglied", mitglied);
		model.addAttribute("roles", roles);
		return "mitglieder :: #changeRolleModal";
	}

	@PostMapping("/admin/staff/roles")
	public String handleRoleUpdate(@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
								   @RequestParam("newRolle") String newRolle) {
		Mitglied mitglied = mitgliederManagement.findById(userId);


		Role newRole = Role.of(newRolle);


		UserAccount userAccount = mitglied.getUserAccount();
		userAccount.getRoles().forEach(userAccount::remove);
		userAccount.add(newRole);


		mitgliederManagement.save(mitglied);

		return "redirect:/admin/staff";
	}

	@PostMapping("/delete-user")
	public String deleteUser(@RequestParam("userId") UserAccount.UserAccountIdentifier userId) {
		mitgliederManagement.deleteUser(userId);

		// hier habe ich etwas falsh gemacht
		return "redirect:/admin/staff";
	}




}