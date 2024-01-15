package kletterverein.post;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.data.util.Streamable;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.Errors;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;

@ExtendWith(MockitoExtension.class)
class PostControllerUnitTests {
      @Mock
      private PostKatalog postKatalog;
      @InjectMocks
      private PostController postController;
      private ExtendedModelMap model = new ExtendedModelMap();
      private Post post1 = new Post("titel1", "inhalt1", "bild1", LocalDate.of(2000, 1, 1));
      private Post post2 = new Post("titel2", "inhalt2", "bild2", LocalDate.of(1999, 1, 1));


      @Test
      void startseiteTest(){
            when(postKatalog.findSortedByDatum(true)).thenReturn(Streamable.of(post1, post2));
            String result = postController.startseite(model);
            assertEquals("welcome", result);
            Object stream = model.getAttribute("posts");
            @SuppressWarnings("unchecked")
            Streamable<Post> streamable = (Streamable<Post>) stream;
            assertEquals(2, streamable.toList().size());
            assertEquals(Streamable.of(post1, post2).toList(), streamable.toList());
      }

      @Test
      void loeschePostTest(){
            ProductIdentifier id = post1.getId();
            assertEquals("redirect:/index", postController.loeschePost(Optional.empty()));
            assertEquals("redirect:/index", postController.loeschePost(Optional.of(id)));
      }

      @Test
      void neuerPostTest(){
            assertEquals("post_neu", postController.neuerPost(model, new PostFormular(null, null, null, null)));
      }

      @Test
      void neuenPostErstellenTest(){
            PostFormular postFormular = new PostFormular("titel", "inhalt", "bild", LocalDate.of(2000, 1, 1));
            Post post = new Post("titel", "inhalt", "bild", postFormular.getDatum());
            Errors errors = new BeanPropertyBindingResult(new Object(), "platzhalter");
            when(postKatalog.save(post)).thenReturn(post);
            assertEquals("redirect:/index", postController.neuenPostErstellen(postFormular, errors));
      }

      @Test
      void neuenPostErstellenReturnToPostNeuWhenError(){
            Errors errors = Mockito.mock(Errors.class);
            when(errors.hasErrors()).thenReturn(true);
            PostFormular postFormular = new PostFormular("titel", "inhalt", "bild", LocalDate.of(2000, 1, 1));
            assertEquals("post_neu", postController.neuenPostErstellen(postFormular, errors));
      }
}