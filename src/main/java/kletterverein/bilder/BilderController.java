package kletterverein.bilder;

import java.util.stream.Collectors;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class BilderController {
      private final BilderRepository bilderRepository;

      public BilderController(BilderRepository bilderRepository){
            this.bilderRepository = bilderRepository;
      }

      @GetMapping("/bilder")
      public String bilderAnzeigen(Model model) {
            model.addAttribute("files", bilderRepository.loadAll().map(
                  path -> MvcUriComponentsBuilder.fromMethodName(BilderController.class, "bildAnzeigen",//
                  path.getFileName().toString()).build().toUri().toString())
                  .collect(Collectors.toList()));
            return "bilder";
      }

      @GetMapping("/bilder/{filename:.+}")
      @ResponseBody
      public ResponseEntity<Resource> bildAnzeigen(@PathVariable String filename) {
            Resource file = bilderRepository.loadAsResource(filename);
            if(file == null){
                  return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+file.getFilename()+"\"").body(file);
      }

      @PostMapping("/bilder")
      public String dateiHochladen(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes){
            bilderRepository.store(file);
            redirectAttributes.addFlashAttribute("message", "Die Datei "+file.getOriginalFilename()+" wurde erfolgreich hochgeladen!");
            return "redirect:/bilder";
      }
      
      
      
}
