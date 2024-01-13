package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;


@SpringBootTest
class BilderRepositoryImplIntegrationTests{
      @Autowired
      private BilderRepository bilderRepository;

      void createDummyFiles(){
            MockMultipartFile fileObj1 = new MockMultipartFile("name1", "file1.txt", "text_plain",//
                  "SpringBoot".getBytes());
            MockMultipartFile fileObj2 = new MockMultipartFile("name2", "file2.txt", "text_plain",//
                  "SpringBoot".getBytes());
            MockMultipartFile fileObj3 = new MockMultipartFile("name3", "file3.txt", "text_plain",//
                  "SpringBoot".getBytes());
            bilderRepository.store(fileObj1);
            bilderRepository.store(fileObj2);
            bilderRepository.store(fileObj3);
      }

      void deleteDummyFiles(){
            bilderRepository.delete("file1.txt");
            bilderRepository.delete("file2.txt");
            bilderRepository.delete("file3.txt");
      }
      
      @Test
      void loadAllPicturesWithExtrasTest(){
            createDummyFiles();
            List<BildMitInformationen> result = bilderRepository.loadAll().map(path -> 
            new BildMitInformationen("http://localhost/bilder/"+path.toString(), path.toString())).toList();
            assertEquals(result, bilderRepository.loadAllPicturesWithExtras());
            deleteDummyFiles();
      }
}
