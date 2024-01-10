package kletterverein.post;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;

class PostFormularTests {
      private static Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
      private PostFormular postFormular;

      @Test
      void KonstruktorTest(){
            PostFormular postFormular = new PostFormular("titel", "inhalt", "bild", LocalDate.of(2000, 1, 1));
            assertEquals("titel", postFormular.getTitel());
            assertEquals("inhalt", postFormular.getInhalt());
            assertEquals("bild", postFormular.getBild());
            assertEquals(LocalDate.of(2000, 1, 1), postFormular.getDatum());
      }

      @Test
      void titelDarfNichtNullOderLeerSein(){
            // Test für null
            postFormular = new PostFormular(null, "inhalt", "bild", LocalDate.now());
            Set<ConstraintViolation<PostFormular>> violations = validator.validate(postFormular);
            assertFalse(violations.isEmpty());
            // Test für leer
            postFormular = new PostFormular("", "inhalt", "bild", LocalDate.now());
            violations = validator.validate(postFormular);
            assertFalse(violations.isEmpty());
      }
}
