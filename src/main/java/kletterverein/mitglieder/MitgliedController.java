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
public class MitgliedController<SelectedMemberForm> {

	private final MitgliederManagement mitgliederManagement;

	public MitgliedController(MitgliederManagement mitgliederManagement) {
		this.mitgliederManagement = mitgliederManagement;
	}

	@PostMapping("/admin/staff/createMitglied")
	public String createMitglied(@RequestParam("mitgliedName") String mitgliedName,
								 @RequestParam("rolle") String rolle) {

		Role role = Role.of(rolle);
		Mitglied newMitglied = mitgliederManagement.createCustomer(mitgliedName, "defaultPassword", role);


		return "redirect:/admin/staff";
	}

	@GetMapping("/admin/staff")
	public String showMitglieder(Model model) {

		model.addAttribute("mitglieder", mitgliederManagement.findAll());

		return "mitglieder";
	}



		@GetMapping("/get-members")
		public String getMembers(Model model) {
			List<Mitglied> members = mitgliederManagement.findAll().toList();
			model.addAttribute("members", members);
			return "member-list";
		}




}
