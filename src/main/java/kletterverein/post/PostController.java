package kletterverein.post;

import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class PostController {
      private final PostKatalog postKatalog;

      PostController(PostKatalog postKatalog){
            this.postKatalog = postKatalog;
      }
      
      @GetMapping("/index")
      String startseite(Model model){
            // model.addAttribute("posts", getPostsSorted(false));
            model.addAttribute("posts", postKatalog.findSortedByDatum(true));
            return "welcome";
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'POSTMANAGER')")
      @PostMapping("/deletePost/{id}")
      String loeschePost(@PathVariable Optional<ProductIdentifier> id){
            if(id.isPresent()){
                  postKatalog.deleteById(id.get());
            }
            return ("redirect:/index");
      }
}
