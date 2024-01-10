package kletterverein.post;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Streamable;

@ExtendWith(MockitoExtension.class)
class PostInitialisiererTest {
      @Mock
      PostKatalog postKatalog;
      @Test
      void initializeDoesNothingWhenKatalogNotEmpty(){
            PostInitialisierer postInitialisierer = new PostInitialisierer(postKatalog);
            when(postKatalog.findAll()).thenReturn(Streamable.of(new Post("titel", "inhalt", "bild",//
                  	LocalDate.now())));
            assertAll(() -> postInitialisierer.initialize());
      }
}
