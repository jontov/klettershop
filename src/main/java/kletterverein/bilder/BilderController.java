package kletterverein.bilder;

import java.util.concurrent.TimeUnit;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;


/**
 * regelt Anfragen, die mit der Bilder-Verwaltung zu tun haben
 * @since 3.0
 */
@PreAuthorize("hasAnyRole('ADMIN', 'SHOP', 'VERLEIHMANAGER', 'CEO')")
@Controller
public class BilderController {
      private final BilderRepository bilderRepository;

      public BilderController(BilderRepository bilderRepository){
            this.bilderRepository = bilderRepository;
      }

      @GetMapping("/bilder")
      public String bilderAnzeigen(Model model) {
            model.addAttribute("files", bilderRepository.loadAllPicturesWithExtras());
            return "bilder";
      }

      @GetMapping("/bilder/{filename:.+}")
      @ResponseBody
      public ResponseEntity<Resource> bildDownloaden(@PathVariable String filename) {
            Resource file = bilderRepository.loadAsResource(filename);
            if(file == null){
                  return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+//
                  file.getFilename()+"\"").body(file);
      }

      @PostMapping("/bilder")
      public String dateiHochladen(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes){
            bilderRepository.store(file);
            try {
                  TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException ie) {
                  Thread.currentThread().interrupt();
            }
            redirectAttributes.addFlashAttribute("message", "Die Datei "+file.getOriginalFilename()+//
                  " wurde erfolgreich hochgeladen!");
            return "redirect:/bilder";
      }

      @GetMapping("/deleteBild/{filename:.+}")
      public String deleteBild(@PathVariable String filename, RedirectAttributes redirectAttributes) {
            if(bilderRepository.delete(filename)){
                  redirectAttributes.addFlashAttribute("message", "Die Datei "+filename+//
                        " wurde erfolgreich gelöscht!");
                  return "redirect:/bilder";
            }
            return "redirect:/";
      }
      
}
