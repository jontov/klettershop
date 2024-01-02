package kletterverein.shop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;
import static org.salespointframework.core.Currencies.EURO;

import java.math.BigDecimal;
import java.util.Optional;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import kletterverein.AbstractIntegrationTests;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopFormular;
import kletterverein.shop.ShopInventar;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;
import kletterverein.shop.UniqueShopInventarItem;

@SpringBootTest
class ShopManagementIntegrationTests extends AbstractIntegrationTests{
      @Autowired
      private ShopKatalog shopKatalog;
      @Autowired
      private ShopInventar shopInventar;
      @Autowired
      private ShopManagement shopManagement;

      @BeforeAll
      void setUp(){
            Produkt produkt = shopKatalog.save(new Produkt(Money.of(10, EURO), "einTitel", "eineBeschreibung", "einBild"));
            shopInventar.save(new UniqueShopInventarItem(produkt, Quantity.of(10)));
            
            Produkt produkt2 = shopKatalog.save(new Produkt(Money.of(20, EURO), "einZweiTitel", "zweiBeschreibungen", "einZweiBilder"));
            shopInventar.save(new UniqueShopInventarItem(produkt2, Quantity.of(20)));
      }

      @Test
      void createProduktTest(){
            ShopFormular shopFormular = new ShopFormular("titel", "beschreibung", "bild", 1, 1);

            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();

            UniqueShopInventarItem newInventarItem = shopManagement.createProdukt(shopFormular);
            if(!(newInventarItem.getProduct() instanceof Produkt)){
                  fail("newInventarItem.product ist nicht vom Typ Produkt");
            }
            Produkt newProdukt = (Produkt) newInventarItem.getProduct();
            
            assertEquals(shopFormular.getTitel(), newProdukt.getName());
            assertEquals(shopFormular.getBeschreibung(), newProdukt.getBeschreibung());
            assertEquals(shopFormular.getBild(), newProdukt.getBild());
            assertEquals(shopFormular.getPreis().doubleValue(), newProdukt.getPrice().getNumber().doubleValue());
            assertEquals(shopFormular.getQuantity(), newInventarItem.getQuantity().getAmount().intValue());
            assertEquals(sizeInventarBefore+1, shopInventar.count());
            assertEquals(sizeKatalogBefore+1, shopKatalog.count());
      }

      @Test
      void deleteProduktTest(){
            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();
            Produkt toDelete = shopKatalog.findAll().iterator().next();

            shopManagement.deleteProdukt(toDelete.getId());

            assertFalse(shopKatalog.findById(toDelete.getId()).isPresent());
            assertFalse(shopInventar.findByProduct(toDelete).isPresent());
            assertEquals(sizeInventarBefore-1, shopInventar.count());
            assertEquals(sizeKatalogBefore-1, shopKatalog.count());
      }

      @Test
      void changeProduktTest(){
            ShopFormular shopFormular = new ShopFormular("titel2", "beschreibung2", "bild2", 2, 2);
            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();
            ProductIdentifier toChangeId = shopKatalog.findAll().iterator().next().getId();

            shopManagement.changeProdukt(toChangeId, shopFormular);
            Optional<Produkt> optProdukt = shopKatalog.findById(toChangeId);
            if (!(optProdukt.isPresent())) {
                  fail("optProdukt ist empty");
            }
            Produkt toChange = optProdukt.get();

            assertEquals(shopFormular.getTitel(), toChange.getName());
            assertEquals(shopFormular.getBeschreibung(), toChange.getBeschreibung());
            assertEquals(shopFormular.getBild(), toChange.getBild());
            assertEquals(shopFormular.getPreis().doubleValue(), toChange.getPrice().getNumber().doubleValue());
            assertEquals(sizeInventarBefore, shopInventar.count());
            assertEquals(sizeKatalogBefore, shopKatalog.count());
      }

      @Test
      void findInInventorySortedByMengeTest(){
            assertEquals(shopInventar.findSortedByMenge(false).toList(), shopManagement.findInInventorySortedByMenge(false).toList());
            assertEquals(shopInventar.findSortedByMenge(true).toList(), shopManagement.findInInventorySortedByMenge(true).toList());
      }

      @Test
      void findProduktAusKatalogTest(){
            Produkt toFind = shopKatalog.findAll().iterator().next();
            Optional<Produkt> optProdukt = shopManagement.findProduktAusKatalog(toFind.getId());
            if(optProdukt.isPresent()){
                  assertEquals(toFind, optProdukt.get());
            } else{
                  fail("das Produkt wurde nicht gefunden");
            }
      }

      @Test
      void findItemAusInventarTest(){
            UniqueShopInventarItem toFind = shopInventar.findAll().iterator().next();
            UniqueShopInventarItem item = shopManagement.findItemAusInventar(toFind.getProduct().getId());
            if(item != null){
                  assertEquals(toFind, item);
            } else{
                  fail("das Produkt wurde nicht gefunden");
            }
      }

      @Test
      void validateAndGenerateStringTest(){

      }

      @Test
      void increaseQuantityTest(){
            UniqueShopInventarItem toIncrease = shopInventar.findAll().iterator().next();
            Quantity quantityBefore = toIncrease.getQuantity();

            shopManagement.increaseQuantity(toIncrease, 3);
            assertEquals(quantityBefore.add(Quantity.of(3)), toIncrease.getQuantity());
      }

      @Test
      void getQuantityTest(){
            UniqueShopInventarItem item = shopInventar.findAll().iterator().next();
            assertEquals(item.getQuantity().getAmount().intValue(), shopManagement.getQuantity(item.getProduct()));
            assertEquals(0, shopManagement.getQuantity(new Product("newName", Money.of(41, EURO))));
      }

      @Test
      void findAllInKatalogTest(){
            assertEquals(shopKatalog.findAll().toList(), shopManagement.findAllInKatalog().toList());
      }

      @Test
      void getIbanTest(){

      }

      @Test
      void setIbanTest(){

      }

      @Test
      void createDebitCardFromUserTest(){

      }

      @Test
      void generateBestellungenTest(){
            
      }
}
