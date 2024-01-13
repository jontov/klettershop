package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.core.io.UrlResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.FileSystemUtils;

class BilderRepositoryImplTests {
      private static SpeicherEigenschaften speicherEigenschaften;
      private BilderRepository bilderRepository = new BilderRepositoryImpl(speicherEigenschaften);
      private static Path rootLocation;

      @BeforeAll
      static void setup(){
            speicherEigenschaften = new SpeicherEigenschaften();
            speicherEigenschaften.setLocation("test-Dir/Dir");
            rootLocation = Paths.get(speicherEigenschaften.getLocation());
      }

      @BeforeEach
      void constuctDir(){
            FileSystemUtils.deleteRecursively(rootLocation.toFile());
            try{
                  Files.createDirectories(rootLocation);
            } catch(IOException e){
                  fail(e);
            }
      }

      @AfterAll
      static void deleteDir(){
            if(rootLocation.getParent().getFileName().equals(Path.of("test-Dir"))){
                  FileSystemUtils.deleteRecursively(rootLocation.getParent().toFile());
            } else{
                  FileSystemUtils.deleteRecursively(rootLocation.toFile());
            }
      }

      @Test
      void KonstruktorTest(){
            assertAll(() -> new BilderRepositoryImpl(speicherEigenschaften));
            SpeicherEigenschaften other = new SpeicherEigenschaften();
            other.setLocation("    ");
            try {
                  new BilderRepositoryImpl(other);
                  fail("other.location war blank");
            } catch (IllegalArgumentException e) {
                  assertEquals("Upload-Location darf nicht leer sein", e.getMessage());
            }
      }

      @Test
      void initTest(){
            FileSystemUtils.deleteRecursively(rootLocation.toFile());
            bilderRepository.init();
            assertTrue(Files.exists(Path.of(speicherEigenschaften.getLocation())));
      }

      @Test
      void initThrowsExceptionTest(){
            try(MockedStatic<Files> files = Mockito.mockStatic(Files.class)){
                  files.when(() -> Files.createDirectories(rootLocation)).thenThrow(StorageException.class);
                  bilderRepository.init();
            } catch (StorageException e) {
                  assertNotNull(e);
            }
      }

      @Test
      void storeThrowsExceptionWhenFileIsEmpty(){
            try{
                  bilderRepository.store(new MockMultipartFile("i", "", "text/plain", "".getBytes()));
                  fail("file ist null");
            } catch (IllegalArgumentException e){
                  assertEquals("File darf nicht leer sein", e.getMessage());
            }
      }

      @Test
      void storeThrowsExceptionWhenFileHasWrongLocation(){
            try{
                  bilderRepository.store(new MockMultipartFile("file", "../file.txt",
				"text/plain", "Spring Framework".getBytes()));
            } catch(StorageException e){
                  assertEquals("Datei kann nicht außerhalb des aktuellen Verzeichnisses gespeichert werden", e.getMessage());
            }
      }

      @Test
      void storeThrowsExceptionWhenFilesThrowsException(){
            try(MockedStatic<Files> files = Mockito.mockStatic(Files.class)){
                  MockMultipartFile file = new MockMultipartFile("name", "file.txt", "text_plain", "SpringBoot".getBytes());
                  files.when(() -> Files.copy(file.getInputStream(), rootLocation.resolve(Paths.get(file.getOriginalFilename())), StandardCopyOption.REPLACE_EXISTING)).thenThrow(IOException.class);
                  bilderRepository.store(file);
            } catch (StorageException e) {
                  assertEquals("Datei nicht gespeichert", e.getMessage());
            }
      }

      @Test
      void storeWorksForRealFile(){
            MockMultipartFile multipartFile = new MockMultipartFile("file", "test.txt",
				"text/plain", "Spring Framework".getBytes());
            bilderRepository.store(multipartFile);
            assertTrue(rootLocation.resolve(multipartFile.getOriginalFilename()).toFile().exists());
      }

      @Test
      void loadAllTest(){
            MockMultipartFile file1 = new MockMultipartFile("file1", "test1.txt",
				"text/plain", "Spring Framework 1".getBytes());
            MockMultipartFile file2 = new MockMultipartFile("file2", "test2.txt",
				"text/plain", "Spring Framework 2".getBytes());
            bilderRepository.store(file1);
            bilderRepository.store(file2);

            Stream<Path> result = bilderRepository.loadAll();
            List<Path> resultList = result.toList();
            assertEquals(2, resultList.size());
            assertEquals(Path.of("test1.txt"), resultList.get(0));
            assertEquals(Path.of("test2.txt"), resultList.get(1));
      }

      @Test
      void loadAllThrowsException(){
            try(MockedStatic<Files> files = Mockito.mockStatic(Files.class)){
                  files.when(() -> Files.walk(rootLocation, 1)).thenThrow(IOException.class);
                  bilderRepository.loadAll();
            } catch (StorageException e) {
                  assertEquals("Datei konnte nicht gelesen werden", e.getMessage());
            }
      }

      @Disabled("benötigt einen Webcontext")
      @Test
      void loadAllPicturesWithExtrasTest(){
            MockMultipartFile file1 = new MockMultipartFile("file1", "test1.txt",
				"text/plain", "Spring Framework 1".getBytes());
            MockMultipartFile file2 = new MockMultipartFile("file2", "test2.txt",
				"text/plain", "Spring Framework 2".getBytes());
            bilderRepository.store(file1);
            bilderRepository.store(file2);

            List<BildMitInformationen> result = bilderRepository.loadAllPicturesWithExtras();
            assertEquals(new BildMitInformationen("test1.txt", "test1.txt"), result.get(0));
      }

      @Test
      void loadTest(){
            MockMultipartFile file1 = new MockMultipartFile("file1", "test1.txt",
				"text/plain", "Spring Framework 1".getBytes());
            bilderRepository.store(file1);
            Path result = bilderRepository.load("file1.txt");
            assertEquals(Path.of("test-Dir/Dir/file1.txt"), result);
      }

      @Test
      void deleteAllTest(){
            bilderRepository.deleteAll();
            assertFalse(Files.exists(rootLocation));
      }

      @Test
      void deleteTest(){
            MockMultipartFile file1 = new MockMultipartFile("file1", "test1.txt",
				"text/plain", "Spring Framework 1".getBytes());
            bilderRepository.store(file1);
            assertTrue(bilderRepository.delete("test1.txt"));
            assertFalse(Files.exists(rootLocation.resolve("test1.txt")));
      }

      @Test
      void deleteReturnsFalseWhenException(){
            try(MockedStatic<FileSystemUtils> fileSystemUtils = Mockito.mockStatic(FileSystemUtils.class)){
                  fileSystemUtils.when(() -> FileSystemUtils.deleteRecursively(rootLocation.resolve("fileName"))).thenThrow(IOException.class);
                  assertFalse(bilderRepository.delete("fileName")); 
            }
      }
}
