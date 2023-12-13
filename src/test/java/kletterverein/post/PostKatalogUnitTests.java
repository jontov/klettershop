package kletterverein.post;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;

@SpringBootTest
class PostKatalogUnitTests {
      @Autowired PostKatalog katalog;

      @Test
      void findSortedByDatumAbsteigend(){
            Streamable<Post> postStream = katalog.findSortedByDatum(true);
            Iterator<Post> iter = postStream.iterator();
            if(iter.hasNext()){
                  Post oldPost = iter.next();
                  while (iter.hasNext()) {
                        Post nextPost = iter.next();
                        assertTrue(nextPost.getDatum().isBefore(oldPost.getDatum()), "der Post ist jünger als der vorherige");
                        oldPost = nextPost;
                  }
            }   
      }

      @Test
      void findSortedByDatumAufsteigend(){
            Streamable<Post> postStream = katalog.findSortedByDatum(false);
            Iterator<Post> iter = postStream.iterator();
            if(iter.hasNext()){
                  Post oldPost = iter.next();
                  while (iter.hasNext()) {
                        Post nextPost = iter.next();
                        assertTrue(nextPost.getDatum().isAfter(oldPost.getDatum()), "der Post ist älter als der Vorherige");
                        oldPost = nextPost;
                  }
            }   
      }
}
