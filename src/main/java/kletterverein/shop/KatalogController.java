package kletterverein.shop;


import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.thymeleaf.util.ListUtils;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.salespointframework.core.Currencies.EURO;

@Controller

public class KatalogController {
	private final ShopKatalog catalog;

	public CatalogController(ShopKatalog catalog) {
		this.catalog = catalog;
	}

	@GetMapping("/catalog")
	public String showCatalog(Model model){
		model.addAttribute("catalog", catalog.findAll());

		List<Produkt> produktListe = catalog.findAll().toList();
		List<List<Produkt>> produktListeZerhackt = IntStream.range(0, produktListe.size())
			.filter(i -> i % 3 == 0)
			.mapToObj(i -> produktListe.subList(i, Math.min(i + 3, produktListe.size() )))
			.collect(Collectors.toList());

		model.addAttribute("reihenListe", produktListeZerhackt);

		return "catalog";
	}
	@GetMapping("/produktseite/{produktId}")
	public String showDetail(@PathVariable ProductIdentifier produktId, Model model){
		Optional<Produkt> produkt = catalog.findById(produktId);
            if(produkt.isPresent()){
                  model.addAttribute("produkt", produkt.get());
                  return "detail_shop";
            }
            return "redirect:/catalog";
	}

}
