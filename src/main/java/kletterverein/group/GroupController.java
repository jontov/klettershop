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
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
class GroupController {

  private final GroupRepository groups;
  private final MitgliederManagement customerManagement;

  private static final Logger LOG = LoggerFactory.getLogger(GroupController.class);

  GroupController(GroupRepository groups, MitgliederManagement customerManagement) {
    this.groups = groups;
    this.customerManagement = customerManagement;
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER', 'EHRENAMT')")
  @GetMapping("/admin/my-groups")
  String myGroups(@LoggedIn UserAccount me, Model model) {
    Iterable<Group> allGroups = groups.findAll();
    List<Group> myGroups = new ArrayList<>();
    for (Group group : allGroups) {
      for (GroupMember member : group.getAttendees()) {
        if (member.getUserAccount().getId().equals(me.getId())) {
          myGroups.add(group);
        }
      }
    }
    model.addAttribute("groups", groups.findAll());
    return "my-groups";
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER', 'EHRENAMT')")
  @GetMapping("/admin/all-groups")
  String allGroups(Model model) {

    model.addAttribute("groups", groups.findAll());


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

  @HxRequest
  @GetMapping(path = "/create-group-one")
  HtmxResponse createGroupOne(Model model, @ModelAttribute(binding = false) GroupForm form) {
    System.out.println("createGroupOne");
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_create_modal_one :: modal-one").build();

  }

  @HxRequest
  @DeleteMapping(path = "/create-group-one")
  HtmxResponse deleteGroupOne() {
    System.out.println("deleteGroupOne");

    return new HtmxResponse.Builder().build();

  }

  @HxRequest
  @PostMapping(path = "/create-group-two")
  HtmxResponse createGroupTwo(Model model, @ModelAttribute(binding = false) GroupForm form) {
    System.out.println("createGroupOne");
    System.out.println(form.getName());
    model.addAttribute("form", form);
    model.addAttribute("customers", new ArrayList<>());
    model.addAttribute("members", form.getMembers().toList());
    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: modal-two").build();
  }

  private List<Mitglied> fuzzySearch(String q, List<Mitglied> array) {
    List<Mitglied> matches = new ArrayList<>();
    if (q == null || q.equals("")) {
      return matches;
    }
    System.out.println(array.size());

    for (Mitglied customer : array) {
      StringBuilder searchString = new StringBuilder();
      if (customer.getUserAccount().getFirstname() != null) {
        searchString.append(customer.getUserAccount().getFirstname());
      }
      if (customer.getUserAccount().getLastname() != null) {
        searchString.append(" ");
        searchString.append(customer.getUserAccount().getLastname());
      }
      if (customer.getUserAccount().getUsername() != null) {
        searchString.append(" ");
        searchString.append(customer.getUserAccount().getUsername());
      }
      System.out.println(customer.getUserAccount().getUsername());
      if (searchString.toString().toLowerCase().contains(q.toLowerCase())) {
        System.out.println("match" + " " + searchString.toString());
        matches.add(customer);
      }
    }
    return matches;
  }

  @HxRequest
  @GetMapping(path = "/search-members")
  HtmxResponse searchMembers(@RequestParam(name = "q") String query, Model model,
      @ModelAttribute(binding = false) GroupForm form) {
    System.out.println("searchMembers" + " " + query);
    System.out.println(form.getName());
    List<Mitglied> customers = customerManagement.findAll().toList();
    List<Mitglied> filteredCustomers = fuzzySearch(query, customers);
    for (GroupMember member : form.getMembers()) {
      filteredCustomers.removeIf(customer -> customer.getUserAccount().getId().equals(member.getUserAccount().getId()));
    }
    System.out.println(filteredCustomers.size());
    model.addAttribute("customers", filteredCustomers);
    model.addAttribute("members", form.getMembers().toList());
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: members-search-output").build();
  }

  @HxRequest
  @PostMapping(path = "/add-member")
  HtmxResponse addMember(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute(binding = false) GroupForm form) {
    System.out.println(memberId);
    System.out.println("addMember" + " " + form.getMembers().toList().size());
    List<Mitglied> customers = customerManagement.findAll().toList();
    Optional<Mitglied> customer = customers.stream().filter(c -> c.getId().toString().equals(memberId))
        .findFirst();
    customer.ifPresent(c -> form.addMember(new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, c)));
    System.out.println(form.getMembers().toList().size());
    model.addAttribute("form", form);
    model.addAttribute("members", form.getMembers().toList());
    model.addAttribute("customers", new ArrayList<>());

    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: members-list").build();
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
