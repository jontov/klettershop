package kletterverein.post;

import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

@Controller
class PostController {
      private final PostKatalog postKatalog;

      public PostController(PostKatalog postKatalog){
            this.postKatalog = postKatalog;
      }
      
      @GetMapping("/index")
      public String startseite(Model model){
            model.addAttribute("posts", postKatalog.findSortedByDatum(true));
            return "welcome";
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'POSTMANAGER')")
      @PostMapping("/deletePost/{id}")
      public String loeschePost(@PathVariable Optional<ProductIdentifier> id){
            if(id.isPresent()){
                  postKatalog.deleteById(id.get());
            }
            return ("redirect:/index");
      }

      @PreAuthorize("hasAnyRole('ADMIN', 'POSTMANAGER')")      
      @GetMapping("/newPost")
      public String neuerPost(Model model, PostFormular postFormular) {
            return "post_neu";
      }
      
      @PreAuthorize("hasAnyRole('ADMIN', 'POSTMANAGER')")
      @PostMapping("/newPost")
      public String neuenPostErstellen(@Valid PostFormular postFormular, Errors result) {
            if(result.hasErrors()){
                  return "post_neu";
            }
            postKatalog.save(new Post(postFormular.getTitel(), postFormular.getInhalt(),//
                  postFormular.getBild(), postFormular.getDatum()));
            return "redirect:/index";
      }
      
}
