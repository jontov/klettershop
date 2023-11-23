package kletterverein.post;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;

public interface PostKatalog extends Catalog<Post> {
      
      default Streamable<Post> findSortedByDatum(boolean descending){
            if(descending){
                  return findAll(Sort.by(Sort.Direction.DESC, "datum"));
            }
            return findAll(Sort.by(Sort.Direction.ASC, "datum"));
      }
}
