package kletterverein.bilder;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

@Service
public class BilderRepositoryImpl implements BilderRepository{
      private final Path rootLocation;

      public BilderRepositoryImpl(){
            SpeicherEigenschaften eigenschaften = new SpeicherEigenschaften();
            if(eigenschaften.getLocation().isBlank()){
                  throw new IllegalArgumentException("Upload-Location darf nicht leer sein");
            }
            this.rootLocation = Paths.get(eigenschaften.getLocation());
      }

      @Override
      public void init() {
            try {
                  Files.createDirectories(rootLocation);
            } catch (IOException e) {
                  throw new StorageException("Datenbank konnte nicht initialisiert werden");
            }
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
                        throw new StorageException("Datei kann nicht außerhalb des aktuellen Verzeichnisses gespeichert werden");
                  }
                  try(InputStream inputStream = file.getInputStream()){
                        Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
                  }
            } catch (IOException e) {
                  throw new StorageException("Datei nicht gespeichert", e);
            }
      }

      @Override
      public Stream<Path> loadAll() {
            try {
                  return Files.walk(this.rootLocation, 1)
                        .filter(path -> !path.equals(this.rootLocation))
                        .map(this.rootLocation::relativize);
            } catch (IOException e) {
                  throw new StorageException("Datei konnte nicht gelesen werden", e);
            }
      }

      @Override
      public List<BildMitInformationen> loadAllPicturesWithExtras(){
            // List<BildMitInformationen> result = new LinkedList<>();
            // loadAll().forEach(path ->{
            //       result.add(new BildMitInformationen(MvcUriComponentsBuilder.fromMethodName(BilderController.class, "bildAnzeigen",//
            //       path.getFileName().toString()).build().toUri().toString()));
            // });
            return loadAll().map(path -> 
                  new BildMitInformationen(MvcUriComponentsBuilder.fromMethodName(BilderController.class, //
                  "bildAnzeigen", path.getFileName().toString()).build().toUri().toString(), path.getFileName().toString()))
                  .collect(Collectors.toList());
            // .map(
            //       path -> MvcUriComponentsBuilder.fromMethodName(BilderController.class, "bildAnzeigen",//
            //       path.getFileName().toString()).build().toUri().toString())
            //       .collect(Collectors.toList()));
      }

      @Override
      public Path load(String fileName) {
            return rootLocation.resolve(fileName);
      }

      @Override
      public Resource loadAsResource(String fileName) {
            try{
                  Path file = load(fileName);
                  Resource resource = new UrlResource(file.toUri());
                  if(resource.exists() || resource.isReadable()){
                        return resource;
                  } else{
                        throw new StorageException("Datei konnte nicht gelesen");
                  }
            } catch (MalformedURLException e){
                  throw new StorageException("Datei konnte nicht gelesen werden", e);
            }
      }

      @Override
      public void deleteAll() {
            FileSystemUtils.deleteRecursively(rootLocation.toFile());
      }

      @Override
      public boolean delete(String fileName) {
            try{
                  FileSystemUtils.deleteRecursively(load(fileName));
                  return true;
            } catch(IOException e){
                  return false;
            }
      }
      
}
