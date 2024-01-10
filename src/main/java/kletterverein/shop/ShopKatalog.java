package kletterverein.shop;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/**
 * ist ein Catalog, hat aber zusätzliche Funktionen, wie sortieren nach Preis
 * @since 1.0
 */
public interface ShopKatalog extends Catalog<Produkt> {
      default Streamable<Produkt> findSortedByPreis(boolean descending){
            if(descending){
                  return findByOrderByPreisvalueDesc();
            }
            return findByOrderByPreisvalueAsc();
      }

      Streamable<Produkt> findByOrderByPreisvalueDesc();

      Streamable<Produkt> findByOrderByPreisvalueAsc();
}
