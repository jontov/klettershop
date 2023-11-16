/*
 * Copyright 2014-2023 the original author or authors.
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
package kickstart.verleih;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.inventory.UniqueInventoryItem;

import java.util.List;
import java.util.Optional;

@Controller
public class VerleihKatalogController {

    private final VerleihKatalog katalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BusinessTime businessTime;

    public VerleihKatalogController(VerleihKatalog katalog, UniqueInventory<UniqueInventoryItem> inventory, BusinessTime businessTime) {
        this.katalog = katalog;
        this.inventory = inventory;
        this.businessTime = businessTime;
    }

    @GetMapping("/verleih")
    public String showCatalog(Model model) {
        model.addAttribute("items", katalog.findAll().toList());
        return "verleihkatalog";
    }

    @GetMapping("/search")
    public String searchItems(@RequestParam(name = "query") String query, Model model) {
        List<Item> items = katalog.findByNameContainingIgnoreCase(query);
        model.addAttribute("items", items);
        return "verleihkatalog";
    }
    
    @GetMapping("/verleih/{itemId}")
    String artikelDetail(@PathVariable ProductIdentifier itemId, Model model) {
    Optional<Item> item = katalog.findById(itemId);
        if(item.isPresent()){
            model.addAttribute("item", item.get());
            return "itemdetail";
      }
      return "redirect:/verleihkatalog";
      
    }
}