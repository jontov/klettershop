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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import kickstart.verleih.VerleihKatalog;

import java.util.List;
import java.util.Optional;

@Controller
public class VerleihKatalogController {

    private final VerleihKatalog repository;
    private static final Logger log = LoggerFactory.getLogger(VerleihKatalogController.class);

    public VerleihKatalogController(VerleihKatalog repository) {
        this.repository = repository;
    }

    @GetMapping("/verleih")
    public String showCatalog(Model model) {
        model.addAttribute("items", repository.findAll().toList());
        return "verleihkatalog";
    }

    @GetMapping("/search")
public String searchItems(@RequestParam(name = "query") String query, Model model) {
    List<Item> items = repository.findByNameContainingIgnoreCase(query);
    model.addAttribute("items", items);
    return "verleihkatalog";
}

@GetMapping("/verleih/{itemId}")
String artikelDetail(@PathVariable ProductIdentifier itemId, Model model) {
    Optional<Item> item = repository.findById(itemId);
        if(item.isPresent()){
            model.addAttribute("item", item.get());
            return "itemdetail";
      }
      return "redirect:/verleihkatalog";
        
    }








}