/*
 * Copyright 2013-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package kletterverein.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.salespointframework.core.Currencies.EURO;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.javamoney.moneta.Money;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;

import jakarta.transaction.Transactional;

/**
 * Integration tests for {@link VideoCatalog}.
 *
 * @author Oliver Gierke
 * @author Andreas Zaschka
 */
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
class ShopKatalogUnitTests {
      @Autowired
      private ShopKatalog katalog;

      @BeforeAll
      void setUp(){
            katalog.save(new Produkt(Money.of(1, EURO), "1", "beschreibung", "bild"));
            katalog.save(new Produkt(Money.of(2, EURO), "2", "beschreibung", "bild"));
            katalog.save(new Produkt(Money.of(3, EURO), "3", "beschreibung", "bild"));
            katalog.save(new Produkt(Money.of(10, EURO), "10", "beschreibung", "bild"));

      }

      @Test
      void findSortedByPreisAbsteigend(){
            Streamable<Produkt> produktStream = katalog.findSortedByPreis(true);
            Iterator<Produkt> iter = produktStream.iterator();
            if(iter.hasNext()){
                  Produkt oldProdukt = iter.next();
                  while (iter.hasNext()) {
                        Produkt nextProdukt = iter.next();
                        assertTrue(nextProdukt.getPrice().isLessThanOrEqualTo(oldProdukt.getPrice()), "der Preis wurde größer");
                        oldProdukt = nextProdukt;
                  }
            }   
      }

      @Test
      void findSortedByPreisAufsteigend(){
            Streamable<Produkt> produktStream = katalog.findSortedByPreis(false);
            Iterator<Produkt> iter = produktStream.iterator();
            if(iter.hasNext()){
                  Produkt oldProdukt = iter.next();
                  while (iter.hasNext()) {
                        Produkt nextProdukt = iter.next();
                        assertTrue(nextProdukt.getPrice().isGreaterThanOrEqualTo(oldProdukt.getPrice()), "der Preis wurde geringer");
                        oldProdukt = nextProdukt;
                  }
            }    
      }
}
