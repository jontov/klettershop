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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import javassist.bytecode.Descriptor.Iterator;
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;

import java.time.LocalDateTime;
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
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;

import org.salespointframework.time.Interval;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@SessionAttributes({ "form", "sessionForm" })
class GroupController {

  private final GroupRepository groups;
  private final GroupTrainingInvoiceRepository groupTrainingInvoiceRepository;
  private final MitgliederManagement customerManagement;

  @ModelAttribute("form")
  public GroupCreateEditForm initForm() {
    return new GroupCreateEditForm();
  }

  @ModelAttribute("sessionForm")
  public GroupTrainingSessionForm initSessionForm() {
    return new GroupTrainingSessionForm();
  }

  private static final Logger LOG = LoggerFactory.getLogger(GroupController.class);

  GroupController(GroupRepository groups, MitgliederManagement customerManagement,
      GroupTrainingInvoiceRepository groupTrainingInvoiceRepository) {
    this.groups = groups;
    this.customerManagement = customerManagement;
    this.groupTrainingInvoiceRepository = groupTrainingInvoiceRepository;
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER', 'EHRENAMT')")
  @GetMapping("/admin/my-groups")
  String myGroups(SessionStatus status, @LoggedIn UserAccount me, Model model) {
    status.setComplete();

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
  String allGroups(SessionStatus status, Model model) {
    status.setComplete();

    model.addAttribute("groups", groups.findAll());

    return "all-groups";
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @PostMapping(path = "/create-group")
  String createGroup(SessionStatus status, @ModelAttribute("form") GroupCreateEditForm form, Model model) {
    System.out.println("createGroup");
    status.setComplete();
    Group group = groups.save(new Group(
        form.getName(),
        form.getMembers().toList()));
    System.out.println(group.getName());
    Iterable<GroupMember> it = group.getAttendees();
    List<GroupMember> members = new ArrayList<>();
    it.forEach(members::add);

    System.out.println(group.getAttendees());
    System.out.println(members.size());
    model.addAttribute("group", group);
    model.addAttribute("index", groups.count());

    return "redirect:/admin/all-groups";
  }

  @HxRequest
  @GetMapping(path = "/create-group-one")
  HtmxResponse createGroupOne(Model model, @ModelAttribute("form") GroupCreateEditForm form) {
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_create_modal_one :: modal-one").build();

  }

  @HxRequest
  @DeleteMapping(path = "/create-group-one")
  HtmxResponse deleteGroupOne(SessionStatus status) {
    status.setComplete();
    System.out.println("deleteGroupOne");

    return new HtmxResponse.Builder().build();

  }

  @HxRequest
  @PostMapping(path = "/create-group-two")
  HtmxResponse createGroupTwo(Model model, @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("createGroupOne");
    model.addAttribute("form", form);
    model.addAttribute("customers", new ArrayList<>());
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
      if (searchString.toString().toLowerCase().contains(q.toLowerCase())) {
        matches.add(customer);
      }
    }
    return matches;
  }

  @HxRequest
  @GetMapping(path = "/search-members")
  HtmxResponse searchMembers(@RequestParam(name = "q") String query, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("searchMembers" + " " + form);

    List<Mitglied> customers = customerManagement.findAll().toList();
    List<Mitglied> filteredCustomers = fuzzySearch(query, customers);
    List<GroupMember> existingMembers = form.getMembers().toList();
    filteredCustomers.removeIf(
        c -> existingMembers.stream().anyMatch(m -> m.getUserAccount().getId().equals(c.getUserAccount().getId())));
    model.addAttribute("customers", filteredCustomers);
    System.out.println("while search" + " " + form.getMembers().toList().size());

    model.addAttribute("form", form);

    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: members-search-output").build();
  }

  @HxRequest
  @DeleteMapping(path = "/remove-member")
  HtmxResponse removeMember(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("before adding" + " " + form.getMembers().toList().size());

    form.removeMember(form.getMembers().toList().stream()
        .filter(m -> m.getUserAccount().getId().toString().equals(memberId)).findFirst()
        .get());
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: members-list").build();
  }

  @HxRequest
  @PostMapping(path = "/make-leader")
  HtmxResponse makeLeader(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("before adding" + " " + form.getMembers().toList().size());

    List<GroupMember> members = form.getMembers().toList();
    Optional<GroupMember> member = members.stream().filter(m -> m.getUserAccount().getId().toString().equals(memberId))
        .findFirst();
    member.ifPresent(m -> {
      m.setGroupLeader(true);
      m.setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
      for (GroupMember otherMember : members) {
        if (otherMember.getUserAccount().getId() != m.getUserAccount().getId()) {
          otherMember.setGroupLeader(false);
        }
      }
    });
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: members-list").build();
  }

  @HxRequest
  @PostMapping(path = "/add-member")
  HtmxResponse addMember(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("before adding" + " " + form.getMembers().toList().size());

    List<Mitglied> customers = customerManagement.findAll().toList();
    Optional<Mitglied> customer = customers.stream().filter(c -> c.getId().toString().equals(memberId))
        .findFirst();
    customer.ifPresent(c -> form.addMember(new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, c)));
    if (form.getMembers().toList().size() == 1) {
      form.getMembers().toList().get(0).setGroupLeader(true);
    }
    System.out.println("while adding" + " " + form.getMembers().toList().size());
    model.addAttribute("form", form);
    model.addAttribute("customers", new ArrayList<>());

    return new HtmxResponse.Builder().view("admin_groups_create_modal_two :: modal-two").build();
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

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/edit-group-modal")
  HtmxResponse editGroup(
      @RequestParam(name = "groupId") String groupId,
      Model model) {
    System.out.println("editGroup");
    Group group = groups.findById(Long.parseLong(groupId)).get();
    List<GroupMember> members = new ArrayList<>();
    group.getAttendees().forEach(members::add);
    GroupCreateEditForm form = new GroupCreateEditForm();
    form.setMembers(members);
    form.setName(group.getName());
    form.setId(group.getId());
    System.out.println(form.getName());
    System.out.println(form.getId());
    System.out.println("/edit-group-modal " + form);
    model.addAttribute("form", form);
    model.addAttribute("customers", new ArrayList<>());
    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: modal-three").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/edit-group-name")
  HtmxResponse editGroupName(@RequestParam(name = "name") String name,
      Model model, @ModelAttribute("form") GroupCreateEditForm form) {
    form.setName(name);
    System.out.println("/edit-group-name " + form);
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: modal-three").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/edit-group")
  String editGroup(
      Model model, @ModelAttribute("form") GroupCreateEditForm form) {
    Group foundGroup = groups.findById(form.getId()).get();
    foundGroup.setName(form.getName());
    foundGroup.setAttendees(form.getMembers().toList());
    groups.save(foundGroup);
    return "redirect:/admin/all-groups";
  }

  @HxRequest
  @GetMapping(path = "/search-members-edit")
  HtmxResponse searchMembersEdit(@RequestParam(name = "q") String query, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("/search-members-edit " + " " + form);

    List<Mitglied> customers = customerManagement.findAll().toList();
    List<Mitglied> filteredCustomers = fuzzySearch(query, customers);
    List<GroupMember> existingMembers = form.getMembers().toList();
    filteredCustomers.removeIf(
        c -> existingMembers.stream().anyMatch(m -> m.getUserAccount().getId().equals(c.getUserAccount().getId())));
    model.addAttribute("customers", filteredCustomers);
    System.out.println("while search" + " " + form.getMembers().toList().size());

    model.addAttribute("form", form);

    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: members-search-output").build();
  }

  @HxRequest
  @PostMapping(path = "/toggle-member-active-edit")
  HtmxResponse removeMemberEdit(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("/toggle-member-active-edit " + " " + form);

    List<GroupMember> members = form.getMembers().toList();
    Optional<GroupMember> member = members.stream().filter(m -> m.getUserAccount().getId().toString().equals(memberId))
        .findFirst();
    member.ifPresent(m -> {
      if (m.getStatusInGroup() == GroupMember.GroupMemberStatus.ACTIVE) {
        m.setStatusInGroup(GroupMember.GroupMemberStatus.INACTIVE);
      } else {
        m.setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
      }
    });
    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: members-list").build();
  }

  @HxRequest
  @PostMapping(path = "/make-leader-edit")
  HtmxResponse makeLeaderEdit(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("/make-leader-edit " + " " + form);

    List<GroupMember> members = form.getMembers().toList();
    Optional<GroupMember> member = members.stream().filter(m -> m.getUserAccount().getId().toString().equals(memberId))
        .findFirst();
    member.ifPresent(m -> {
      m.setGroupLeader(true);
      m.setStatusInGroup(GroupMember.GroupMemberStatus.ACTIVE);
      for (GroupMember otherMember : members) {
        if (otherMember.getUserAccount().getId() != m.getUserAccount().getId()) {
          otherMember.setGroupLeader(false);
        }
      }
    });
    model.addAttribute("form", form);
    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: members-list").build();
  }

  @HxRequest
  @PostMapping(path = "/add-member-edit")
  HtmxResponse addMemberEdit(@RequestParam(name = "memberId") String memberId, Model model,
      @ModelAttribute("form") GroupCreateEditForm form) {
    System.out.println("/add-member-edit " + " " + form);

    List<Mitglied> customers = customerManagement.findAll().toList();
    Optional<Mitglied> customer = customers.stream().filter(c -> c.getId().toString().equals(memberId))
        .findFirst();
    customer.ifPresent(c -> form.addMember(new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, c)));
    if (form.getMembers().toList().size() == 1) {
      form.getMembers().toList().get(0).setGroupLeader(true);
    }
    System.out.println("while adding" + " " + form.getMembers().toList().size());
    model.addAttribute("form", form);
    model.addAttribute("customers", new ArrayList<>());

    return new HtmxResponse.Builder().view("admin_groups_edit_modal :: modal-three").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/time-tracking-modal")
  HtmxResponse timeTracking(
      @RequestParam(name = "groupId") String groupId,
      Model model) {
    System.out.println("timeTracking");
    Group group = groups.findById(Long.parseLong(groupId)).get();
    GroupTrainingSessionForm form = new GroupTrainingSessionForm(group.getId(), group.getName());
    System.out.println("/edit-group-modal " + form);
    model.addAttribute("form", form);
    model.addAttribute("sessions", group.getSessionsSorted());
    return new HtmxResponse.Builder().view("admin_groups_time_tracking_modal :: time-tracking-modal").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/add-session")
  HtmxResponse addSession(
      SessionStatus status,
      @RequestParam(name = "groupId") String groupId,
      @RequestParam(name = "start") String start,
      @RequestParam(name = "end") String end,
      Model model) {

    // convert start to LocalDateTime
    // convert end to LocalDateTime
    LocalDateTime startDateTime = LocalDateTime.parse(start);
    System.out.println("startDateTime " + startDateTime);

    LocalDateTime endDateTime = LocalDateTime.parse(end);

    System.out.println("addSession");
    Group group = groups.findById(Long.parseLong(groupId)).get();
    Interval newInterval = Interval.from(startDateTime).to(endDateTime);
    group.addSession(new GroupTrainingSession(newInterval));
    status.setComplete();
    groups.save(group);
    GroupTrainingSessionForm newForm = new GroupTrainingSessionForm(group.getId(), group.getName());
    model.addAttribute("form", newForm);
    model.addAttribute("sessions", group.getSessionsSorted());

    group.getSessions().forEach(s -> System.out.println(s.getTrainingSessionInterval().getStart()));
    return new HtmxResponse.Builder().view("admin_groups_time_tracking_modal :: time-tracking-modal").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @DeleteMapping(path = "/remove-session")
  HtmxResponse removeSession(
      @RequestParam(name = "groupId") String groupId,
      @RequestParam(name = "sessionId") String sessionId,
      Model model) {
    System.out.println("removeSession");
    Group group = groups.findById(Long.parseLong(groupId)).get();
    GroupTrainingSessionForm newForm = new GroupTrainingSessionForm(group.getId(), group.getName());

    group.removeSession(group.getSessionById(Long.parseLong(sessionId)));
    groups.save(group);
    System.out.println("/remove-session " + newForm);
    model.addAttribute("form", newForm);
    model.addAttribute("sessions", group.getSessionsSorted());

    return new HtmxResponse.Builder().view("admin_groups_time_tracking_modal :: time-tracking-modal").build();
  }

  @PreAuthorize("hasAnyRole('BOSS', 'ADMIN', 'GRUPPENMANAGER')")
  @HxRequest
  @PostMapping(path = "/generate-invoice")
  HtmxResponse generateInvoice(
      @RequestParam(name = "groupId") String groupId,
      Model model) {
    System.out.println("generateInvoice");
    Group group = groups.findById(Long.parseLong(groupId)).get();
    ArrayList<GroupTrainingSession> sessionsNotOlderThanHalfYear = new ArrayList<>();
    group.getSessions().forEach(s -> {
      if (s.getTrainingSessionInterval().getStart().isAfter(LocalDateTime.now().minusMonths(6))) {
        sessionsNotOlderThanHalfYear.add(s);
      }
    });
    GroupTrainingInvoice invoice = new GroupTrainingInvoice(group.getGroupLeader(), group.getId(),
        sessionsNotOlderThanHalfYear);
    groupTrainingInvoiceRepository.save(invoice);
    return new HtmxResponse.Builder().build();
  }

}
