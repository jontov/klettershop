package kletterverein.shop;

import java.util.List;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Initialisiert Produkte und zugehörige UniqueShopInventarItems, indem es die Funktion createProduct() aus
 * @link ShopManagement aufruft
 * @since 1.3
 */
@Component
@Order(20)
public class ShopInitialisierer implements DataInitializer {

      private static final Logger LOG = LoggerFactory.getLogger(ShopInitialisierer.class);

      private final ShopManagement shopManagement;

      public ShopInitialisierer(ShopManagement shopManagement){
            Assert.notNull(shopManagement, "ShopManagement darf nicht Null sein!");
            this.shopManagement = shopManagement;
      }
      
      @Override
      public void initialize() {
            if(shopManagement.findInInventorySortedByMenge(true).isEmpty()){
                  LOG.info("Erzeuge Katalog- und Inventareinträge für Shop");

                  List.of(//
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan",//
                              "imagetag", 15.99, 15),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas",//
                              "imagetag", 16.99, 17),
                        new ShopFormular("Klettergürtelschnallenersatzteil", "Eine sehr kleines"+//
                              " Klettergürtelschnallenersatzteil aus der Türkei", "imagetag", 6.99, 40),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan",//
                              "imagetag", 9.99, 101),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas",//
                              "imagetag", 7.69, 30),
                        new ShopFormular("Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtel"+//
                              "schnallenersatzteil aus der Türkei", "imagetag", 4.99, 50),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan",//
                              "imagetag", 10.99, 30),
                        new ShopFormular("Klettergürtelschnalle", "Eine geile Klettergürtelschnalle aus Glas",//
                              "imagetag", 2.99, 100),
                        new ShopFormular("Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtel"+//
                              "schnallenersatzteil aus der Türkei", "imagetag", 5.99, 30),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan",//
                              "imagetag", 7.99, 10),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Glas",//
                              "imagetag", 4.99, 40),
                        new ShopFormular("Klettergürtelschnallenersatzteil", "Eine sehr kleines Klettergürtel"+//
                              "schnallenersatzteil aus der Türkei", "imagetag", 4.99, 20),
                        new ShopFormular("Klettergürtelschnalle", "Eine gute Klettergürtelschnalle aus Titan",//
                              "imagetag", 8.99, 46)//
                  ).forEach(shopManagement::createProdukt);
            }
      }
      
}
