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
package kletterverein.group;

import jakarta.validation.Valid;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
class GroupController {

  private final GroupRepository groups;

  private static final Logger LOG = LoggerFactory.getLogger(GroupController.class);

  GroupController(GroupRepository groups) {
    this.groups = groups;
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER', 'EHRENAMT')")
  @GetMapping("/admin/my-groups")
  String myGroups(Model model) {
    model.addAttribute("groups", groups.findAll());
    return "my-groups";
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER', 'EHRENAMT')")
  @GetMapping("/admin/all-groups")
  String allGroups(Model model, @ModelAttribute(binding = false) GroupForm form) {

    model.addAttribute("groups", groups.findAll());
    model.addAttribute("form", form);

    return "all-groups";
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/create-group")
  HtmxResponse createGroup(@Valid GroupForm form, Model model) {
    System.out.println("createGroup");
    Group group = groups.save(form.toNewEntry());

    model.addAttribute("group", group);
    model.addAttribute("index", groups.count());

    return new HtmxResponse.Builder().view("all-groups :: group").build();

  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @DeleteMapping(path = "/groups/{entry}")
  HtmxResponse removeEntryHtmx(@PathVariable Optional<Group> entry, Model model) {

    return entry.map(it -> {

      groups.delete(it);

      model.addAttribute("groups", groups.findAll());

      return new HtmxResponse.Builder()
          .view("all-groups :: groups-list")
          .build();

    }).orElseThrow(() -> new IllegalArgumentException("Entry not found!"));
  }

}
