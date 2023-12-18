package kletterverein.mitglieder;

import jakarta.validation.Valid;
import kletterverein.mitglieder.Mitglied.MitgliedIdentifier;

import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.*;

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
	public String showRegistrationForm(Model model, RegistrationForm registrationForm) {
		return "register";
	}

	@PostMapping("/register")
	public String register(@Valid RegistrationForm registrationForm, BindingResult result, Model model) {
		if (result.hasErrors()) {
			return "register";
		}

		MitgliederManagement.UsernameAndPassword usernameAndPassword = mitgliederManagement
				.createMitglied(registrationForm);
		model.addAttribute("username", usernameAndPassword.getUsername());
		model.addAttribute("password", usernameAndPassword.getPassword());
		return "mitglied_registerSuccess";
	}

	@GetMapping("/admin/staff/roles")
	public String showRoleEditModal(@RequestParam("userId") UserAccount.UserAccountIdentifier userId, Model model) {
		Optional<Mitglied> mitglied = mitgliederManagement.findMitgliedByUserId(userId);

		List<Role> roles = Arrays.asList(
				MitgliederManagement.MITGLIED_Role,
				MitgliederManagement.ADMIN_Role,
				MitgliederManagement.SHOP_Role,
				MitgliederManagement.VERLEIHMANAGER_Role,
				MitgliederManagement.GESCHAEFTSFUEHRUNG_Role
		// Add other roles as needed
		);

		model.addAttribute("mitglied", mitglied.get());
		model.addAttribute("roles", roles);
		return "mitglieder :: #changeRolleModal";
	}

	@PostMapping("/admin/staff/roles")
	public String handleRoleUpdate(@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
			@RequestParam("newRolle") String newRolle) {
		Optional<Mitglied> mitglied = mitgliederManagement.findMitgliedByUserId(userId);

		Role newRole = Role.of(newRolle);

		UserAccount userAccount = mitglied.get().getUserAccount();
		userAccount.getRoles().forEach(userAccount::remove);
		userAccount.add(newRole);

		// mitgliederManagement.save(mitglied);

		return "redirect:/admin/staff";
	}

	@PostMapping("/delete-user")
	public String deleteUser(@RequestParam("userId") UserAccount.UserAccountIdentifier userId) {
		try {
			mitgliederManagement.deleteUser(userId);
			return "redirect:/admin/staff";
		} catch (Exception e) {

			return "redirect:/admin/staff";
		}
	}

	@PostMapping("/admin/deleteMitglied")
public String deleteMitglied(@RequestParam("username") String username) {
    mitgliederManagement.deleteMitgliedByUsername(username);
    return "redirect:/admin/staff";
}




	@GetMapping("/admin/members")
	public String showMembers(Model model) {
		model.addAttribute("mitglieder", mitgliederManagement.findAll());
		return "member-list";
	}

	@GetMapping("/admin/profile/{userId}")
	public String showProfile(@PathVariable("userId") UserAccount.UserAccountIdentifier optId, Model model) {

		// if(optId.isPresent()){
		Optional<Mitglied> optMitglied = mitgliederManagement.findMitgliedByUserId(optId);
		if (optMitglied.isPresent()) {
			model.addAttribute("mitglied", optMitglied.get());
			return "profile";
		}
		// }
		return "redirect:/";
	}
}