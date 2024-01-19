package kletterverein.mitglieder;

import jakarta.validation.Valid;
import kletterverein.mitglieder.Mitglied.MitgliedIdentifier;

import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class MitgliedController {

	private final MitgliederManagement mitgliederManagement;
	private final String returnToIndex = "redirect:/";

	public MitgliedController(MitgliederManagement mitgliederManagement) {
		this.mitgliederManagement = mitgliederManagement;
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

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@GetMapping("/admin/staff/roles")
	public String showRoleEditModal(@RequestParam("userId") UserAccount.UserAccountIdentifier userId, Model model) {
		Optional<Mitglied> mitglied = mitgliederManagement.findMitgliedByUserId(userId);

		List<Role> roles = Arrays.asList(
				MitgliederManagement.MITGLIED_Role,
				MitgliederManagement.ADMIN_Role,
				MitgliederManagement.SHOP_Role,
				MitgliederManagement.VERLEIHMANAGER_Role,
			    MitgliederManagement.POST_Role,
				MitgliederManagement.EHRENAMT_Role,
				MitgliederManagement.GESCHAEFTSFUEHRUNG_Role,
				MitgliederManagement.GRUPPEN_Role,
			MitgliederManagement.MITGLIEDERMANAGER_Role
		// Fügen Sie hier weitere Rollen hinzu, die Sie haben
		);

		model.addAttribute("mitglied", mitglied.get());
		model.addAttribute("roles", roles);
		return "mitglieder :: #changeRolleModal";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@GetMapping("/admin/members")
	public String showMembers(Model model) {
		String mitgliedRole = "MITGLIED";
		Mitgliedsstatus bestaetigtStatus = Mitgliedsstatus.BESTAETIGT;


		List<Mitglied> membersWithOtherRoles = mitgliederManagement.findMitgliederByRoleNotMitglied();


		List<Mitglied> membersWithMitgliedRole = mitgliederManagement.findMitgliederByRole(mitgliedRole);

		List<Mitglied> mitgliederWithMitgliedRole = membersWithMitgliedRole.stream()
			.filter(member -> !membersWithOtherRoles.contains(member))
			.collect(Collectors.toList());


		List<Mitglied> mitglieder = mitgliederWithMitgliedRole.stream()
			.filter(member -> member.getMitgliedsstatus() == bestaetigtStatus)
			.collect(Collectors.toList());

		model.addAttribute("mitglieder", mitglieder);
		return "member-list";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@PostMapping("/admin/deleteMitglied")
	public String deleteMitglied(@RequestParam("userId") UserAccount.UserAccountIdentifier userId) {
		mitgliederManagement.deleteUser(userId);
		return "redirect:/admin/members";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@PostMapping("/assign-role")
	public String assignRole(
			@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
			@RequestParam("role") String roleName) {
		mitgliederManagement.assignRole(userId, roleName);
		return "redirect:/admin/staff";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG')")
	@PostMapping("/remove-role")
	public String removeRole(@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
			@RequestParam("role") String role) {
		mitgliederManagement.removeRole(userId, role);
		return "redirect:/admin/staff";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', )")
	@GetMapping("/admin/staff")
	public String showManagement(Model model) {
		Mitgliedsstatus bestaetigtStatus = Mitgliedsstatus.BESTAETIGT;
		List<Mitglied> personalMembers = mitgliederManagement.findMitgliederByRoleNotMitglied();

		List<Mitglied> restlicheMembersalle = mitgliederManagement.findAll().stream()
				.filter(member -> !personalMembers.contains(member))
				.collect(Collectors.toList());

		List<Mitglied> restlicheMembersBestaetigt = restlicheMembersalle.stream()
			.filter(member -> member.getMitgliedsstatus() == bestaetigtStatus)
			.collect(Collectors.toList());

		model.addAttribute("personalMembers", personalMembers);
		model.addAttribute("restlicheMembers", restlicheMembersBestaetigt);

		return "mitglieder";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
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

	@PreAuthorize("isAuthenticated()")
	@GetMapping("/profile")
	String showMyProfile(@LoggedIn UserAccount useraccount, Model model) {
		Optional<Mitglied> optMitglied = mitgliederManagement.findMitgliedByUserId(useraccount.getId());
		if (optMitglied.isPresent()) {
			model.addAttribute("mitglied", optMitglied.get());
			return "mitglied_profile_self";
		}
		return "redirect:/";
	}

	@PreAuthorize("isAuthenticated()")
	@GetMapping("/loeschenBeantragen")
	String beantrageLoeschen(@LoggedIn UserAccount user) {
		if (user != null) {
			mitgliederManagement.beantrageLoeschung(user.getId());
		}
		return returnToIndex;
	}

      @PreAuthorize("isAuthenticated()")
	@GetMapping("/changePassword")
	String initializeChange(Model model, @LoggedIn Optional<UserAccount> useraccount) {
		if (useraccount.isEmpty()) {
			return "redirect:/";
		}

		Optional<Mitglied> optMitglied = mitgliederManagement.findMitgliedByUserId(useraccount.get().getId());

		if (optMitglied.isPresent()) {

			model.addAttribute("mitglied", optMitglied.get());
			model.addAttribute("passwortFormular", new PasswortFormular("", ""));
			return "changePassword";
		}

		return "redirect:/";
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/changePassword")
	String finalizeChange(@ModelAttribute("passwortFormular") @Valid PasswortFormular passwortFormular,
			BindingResult result, @LoggedIn UserAccount useraccount, Model model) {

		if (result.hasErrors()) {
			model.addAttribute("mitglied", mitgliederManagement.findMitgliedByUserId(useraccount.getId()).orElse(null));
			return "changePassword";
		}

		Mitglied mitglied = mitgliederManagement.findMitgliedByUserId(useraccount.getId()).orElse(null);
		if (mitglied != null) {
			mitgliederManagement.aenderePasswort(useraccount, passwortFormular);
		}

		return "mitglied_passwordChangeSuccess";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@GetMapping("/admin/mitglieder/loeschen")
	public String zuLoeschendeMitgliederAnzeigen(Model model) {
		Set<Mitgliedsstatus> set = new HashSet<>();
		set.add(Mitgliedsstatus.WILLLOESCHEN);
		model.addAttribute("mitglieder", mitgliederManagement.findMitgliederByStatus(set));
		return "zuLoeschendeMitglieder";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'CEO', 'MITGLIEDERMANAGER')")
	@GetMapping("/admin/mitglieder/neu")
	public String neueMitgliederAnzeigen(Model model) {
		Set<Mitgliedsstatus> set = new HashSet<>();
		set.add(Mitgliedsstatus.UNBESTAETIGT);
		model.addAttribute("mitglieder", mitgliederManagement.findMitgliederByStatus(set));
		return "mitglieder_neu";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@PostMapping("/admin/mitglieder/bestaetigen")
	public String bestaetigeNeuesMitglied(@RequestParam("mitgliedId") UserAccount.UserAccountIdentifier userId) {
		mitgliederManagement.bestaetigeMitglied(userId);
		return "redirect:/admin/mitglieder/neu";
	}

	@PreAuthorize("isAuthenticated()")
	@GetMapping("/willloeschen")
	public String loeschenBeantragen(@LoggedIn UserAccount user) {
		mitgliederManagement.beantrageLoeschung(user.getId());
		return "loeschenAntragSuccess";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@PostMapping("/editMitglied")
	public String editMitglied(@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
			@RequestParam("newAddress") String newAddress,
			@RequestParam("newIban") String newIban) {

		Optional<Mitglied> optMitglied = mitgliederManagement.findMitgliedByUserId(userId);

		if (optMitglied.isPresent()) {
			Mitglied mitglied = optMitglied.get();
			mitglied.setAddress(newAddress);
			mitglied.setIban(newIban);
			mitgliederManagement.saveMitglied(mitglied);
		}

		return "redirect:/admin/members";
	}

      @PreAuthorize("hasAnyRole('ADMIN', 'GESCHAEFTSFUEHRUNG', 'MITGLIEDERMANAGER')")
	@PostMapping("/editProfile")
	public String editProfile(@RequestParam("userId") UserAccount.UserAccountIdentifier userId,
			@RequestParam("newAddress") String newAddress,
			@RequestParam("newIban") String newIban) {

		Optional<Mitglied> optMitglied = mitgliederManagement.findMitgliedByUserId(userId);

		if (optMitglied.isPresent()) {
			Mitglied mitglied = optMitglied.get();
			mitglied.setAddress(newAddress);
			mitglied.setIban(newIban);
			mitgliederManagement.saveMitglied(mitglied);
		}

		return "redirect:/profile";
	}

}