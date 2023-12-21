package kletterverein.post;

import java.time.LocalDate;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mysema.commons.lang.Assert;

@Component
@Order(10)
public class PostInitialisierer implements DataInitializer {

      private final PostKatalog postKatalog;

      public PostInitialisierer(PostKatalog postKatalog){
            Assert.notNull(postKatalog, "postKatalog darf nicht null sein");
            
            this.postKatalog = postKatalog;
      }
      
      @Override
      public void initialize() {
            if (postKatalog.findAll().iterator().hasNext()) {
			return;
		}
            postKatalog.save(new Post("test", "das ist nur ein Test", "bild", LocalDate.of(2023, 10, 29)));
            postKatalog.save(new Post("test2", "das sollte über dem anderen stehen, da es einen Tag jünger ist",//
                  "bild", LocalDate.of(2023, 10, 30)));
            postKatalog.save(new Post("test3", "das sollte unter dem anderen stehen, da es einen Tag jünger ist",//
                  "bild", LocalDate.of(2023, 9, 30)));
            postKatalog.save(new Post("test100", "das ist sehr weit in der Vergangenheit", "bild",//
                  LocalDate.of(2003, 9, 30)));
      }
}
