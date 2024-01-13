package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class BilderControllerUnitTests {
      @Mock
      private BilderRepository bilderRepository;
      @InjectMocks
      private BilderController bilderController;
      private Model model = new ExtendedModelMap();

      @Test
      void bilderAnzeigenTest(){
            List<BildMitInformationen> list = new LinkedList<>();
            BildMitInformationen bildMitInformationen = new BildMitInformationen("locationZumDownload", "dateiName");
            list.add(bildMitInformationen);
            when(bilderRepository.loadAllPicturesWithExtras()).thenReturn(list);
            assertEquals("bilder", bilderController.bilderAnzeigen(model));
            @SuppressWarnings("unchecked")
            List<BildMitInformationen> result = (List<BildMitInformationen>)model.getAttribute("files");
            assertEquals(1, result.size());
            assertEquals(bildMitInformationen, result.get(0));
      }

      @Test
      void dateiHochladenTest(){
            MockMultipartFile file1 = new MockMultipartFile("file1", "test1.txt",
		      "text/plain", "Spring Framework 1".getBytes());
            RedirectAttributes attributes = new RedirectAttributesModelMap();
            assertEquals("redirect:/bilder", bilderController.dateiHochladen(file1, attributes));
            // RedirectAttributes konnte nicht überprüft werden
      }

      @Test
      void deleteBildTest(){
            when(bilderRepository.delete("fileName")).thenReturn(true);
            RedirectAttributes attributes = new RedirectAttributesModelMap();
            assertEquals("redirect:/bilder", bilderController.deleteBild("fileName", attributes));
      }

      @Test
      void deleteBildRedirectsToIndexWhenFileWasntDeleted(){
            when(bilderRepository.delete("fileName")).thenReturn(false);
            RedirectAttributes attributes = new RedirectAttributesModelMap();
            assertEquals("redirect:/", bilderController.deleteBild("fileName", attributes));
      }

      @Test
      void bildDownloadenThrowsException(){
            when(bilderRepository.loadAsResource("test.txt")).thenThrow(StorageException.class);
            try{
                  bilderController.bildDownloaden("test.txt");
                  fail("bilderRepository hat eine StorageException geworfen");
            } catch(StorageException e){
                  assertNull(e.getMessage());
            }
      }
}
