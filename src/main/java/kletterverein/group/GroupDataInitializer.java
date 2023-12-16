/*
 * Copyright 2013-2017 the original author or authors.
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.time.Interval;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;

/**
 * A {@link DataInitializer} implementation that will create dummy data for the
 * application on application startup.
 *
 * @author Paul Henke
 * @author Oliver Gierke
 * @see DataInitializer
 */
@Component
@Order(20)
class GroupDataInitializer implements DataInitializer {

  private static final Logger LOG = LoggerFactory.getLogger(GroupDataInitializer.class);

  private final GroupRepository groupRepository;
  private final MitgliederManagement customerManagement;
  private final GroupTrainingSessionInvoiceRepository groupTrainingSessionInvoiceRepository;

  GroupDataInitializer(GroupRepository groupRepository, MitgliederManagement customerManagement,
      GroupTrainingSessionInvoiceRepository groupTrainingSessionInvoiceRepository) {

    Assert.notNull(groupRepository, "groupRepository must not be null!");

    this.groupRepository = groupRepository;
    this.customerManagement = customerManagement;
    this.groupTrainingSessionInvoiceRepository = groupTrainingSessionInvoiceRepository;

  }

  /*
   * (non-Javadoc)
   * 
   * @see org.salespointframework.core.DataInitializer#initialize()
   */
  @Override
  public void initialize() {

    if (groupRepository.findAll().iterator().hasNext()) {
      return;
    }

    LOG.info("Creating default catalog entries.");

    List<Mitglied> m1 = customerManagement.findAll().toList();
    // GroupMember gm1 = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, true,
    // m1.next());
    // GroupMember gm2 = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE,
    // false, m1.next());
    // GroupMember gm3 = new GroupMember(GroupMember.GroupMemberStatus.ACTIVE,
    // false, m1.next());
    ArrayList<GroupMember> members = new ArrayList<>();
    // add three random members to the group
    for (int i = 0; i < 3; i++) {
      members.add(new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, m1.get(i)));
    }
    members.get(0).setGroupLeader(true);
    ArrayList<GroupMember> members2 = new ArrayList<>();
    // add three random members to the group
    for (int i = 3; i < 6; i++) {
      members2.add(new GroupMember(GroupMember.GroupMemberStatus.ACTIVE, false, m1.get(i)));
    }
    members2.get(0).setGroupLeader(true);

    Group group1 = new Group("Group 1", members);
    GroupTrainingSession session1 = new GroupTrainingSession(
        Interval.from(LocalDateTime.now()).to(LocalDateTime.now().plusHours(1)));
    GroupTrainingSession session2 = new GroupTrainingSession(
        Interval.from(LocalDateTime.now().plusHours(2)).to(LocalDateTime.now().plusHours(3)));
    group1.addSession(session1);
    group1.addSession(session2);

    Group group2 = new Group("Group 2", members2);
    GroupTrainingSession session3 = new GroupTrainingSession(
        Interval.from(LocalDateTime.now()).to(LocalDateTime.now().plusHours(1)));
    GroupTrainingSession session4 = new GroupTrainingSession(
        Interval.from(LocalDateTime.now().plusHours(2)).to(LocalDateTime.now().plusHours(3)));
    group2.addSession(session3);
    group2.addSession(session4);

    groupRepository.save(group1);
    groupRepository.save(group2);
    GroupTrainingSessionInvoice invoice1 = new GroupTrainingSessionInvoice(group1, group1.getSessions());
    groupTrainingSessionInvoiceRepository.save(invoice1);
    LOG.info("Created default catalog entries.");
  }
}
