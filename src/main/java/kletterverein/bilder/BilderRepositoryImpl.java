package kletterverein.bilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public class BilderRepositoryImpl implements BilderRepository{
      private final Path rootLocation;

      @Autowired
      public BilderRepositoryImpl(SpeicherEigenschaften eigenschaften){
            if(eigenschaften.getLocation().isBlank()){
                  throw new IllegalArgumentException("Upload-Location darf nicht leer sein");
            }
            this.rootLocation = Paths.get(eigenschaften.getLocation());
      }

      @Override
      public void init() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'init'");
      }

      @Override
      public void store(MultipartFile file) {
            try {
                  if(file.isEmpty()){
                        throw new IllegalArgumentException("File darf nicht leer sein");
                  }
                  Path destinationFile = this.rootLocation.resolve(
                        Paths.get(file.getOriginalFilename())).normalize().toAbsolutePath();
                  if(!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())){
                        throw new RuntimeException("Datei kann nicht außerhalb des aktuellen Verzeichnisses gespeichert werden");
                  }
                  try(InputStream inputStream = file.getInputStream()){
                        Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
                  }
            } catch (IOException e) {
                  throw new RuntimeException("Datei nicht gespeichert", e);
            }
      }

      @Override
      public Stream<Path> loadAll() {
            try {
                  return Files.walk(this.rootLocation, 1)
                        .filter(path -> !path.equals(this.rootLocation))
                        .map(this.rootLocation::relativize);
            } catch (IOException e) {
                  throw new RuntimeException("DAtei konnte nicht gelesen werden", e);
            }
      }

      @Override
      public Path load(String fileName) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'load'");
      }

      @Override
      public Resource loadAsResource(String fileName) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'loadAsResource'");
      }

      @Override
      public void deleteAll() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'deleteAll'");
      }
      
}
