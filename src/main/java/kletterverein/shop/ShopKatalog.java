package kletterverein.shop;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;


public interface ShopKatalog extends Catalog<Produkt> {
      default Streamable<Produkt> findSortedByPreis(boolean descending){
            if(descending){
                  return findAll(Sort.by(Sort.Direction.DESC, "price"));
            }
            return findAll(Sort.by(Sort.Direction.ASC, "price"));
      }
}
