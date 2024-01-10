package kletterverein.shop;

import java.util.Optional;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * regelt die Anfragen zum Katalog (Anzeige Katalog und Detailseite)
 * @since 1.0
 */

@Controller
@PreAuthorize("isAuthenticated()")
public class KatalogController {
	private final ShopManagement management;

	public KatalogController(ShopManagement management) {
		Assert.notNull(management, "ShopManagement darf nicht null sein");
            this.management = management;
	}

	@GetMapping("/shopKatalog")
	public String showCatalog(Model model){
		model.addAttribute("catalog", management.findAllInKatalog());

		List<Produkt> produktListe = management.findAllInKatalog().toList();
		List<List<Produkt>> produktListeZerhackt = IntStream.range(0, produktListe.size())
			.filter(i -> i % 3 == 0)
			.mapToObj(i -> produktListe.subList(i, Math.min(i + 3, produktListe.size() )))
			.collect(Collectors.toList());

		model.addAttribute("reihenListe", produktListeZerhackt);

		return "shop_katalog";
	}

	@GetMapping("/produktseite/{produktId}")
	public String showDetail(@PathVariable ProductIdentifier produktId, Model model){
		Optional<Produkt> optProdukt = management.findProduktAusKatalog(produktId);
            if(optProdukt.isPresent()){
                  Produkt produkt = optProdukt.get();
                  model.addAttribute("produkt", produkt);
                  model.addAttribute("obergrenze", management.getQuantity(produkt));
                  return "shop_detail";
            }
            return "redirect:/shopKatalog";
	}
}