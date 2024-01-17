package kletterverein.bilder;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Repository, welches Bilder verwaltet
 * @since 3.0
 */
public interface BilderRepository {
      void init();

      void store(MultipartFile file);

      Stream<Path> loadAll();

      List<BildMitInformationen> loadAllPicturesWithExtras();

      Path load(String fileName);

      Resource loadAsResource(String fileName);

      void deleteAll();

      boolean delete(String fileName);
}
