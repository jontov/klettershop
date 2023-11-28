package kickstart.verleih;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@Controller
public class VerleihhistorieController {
	final private AusleihenRepository ausleihenRepository;

	public VerleihhistorieController(AusleihenRepository ausleihenRepository) {
		this.ausleihenRepository = ausleihenRepository;
	}

	@GetMapping("/verleihhistorie/{itemId}")
		public String getRentalHistory(@PathVariable String name, Model model) {
		List<Ausleihe> rentalHistory = ausleihenRepository.getRentalHistory(name);
		model.addAttribute("verleihhistorie", rentalHistory);
		return "verleihhistorie";
	}

}
