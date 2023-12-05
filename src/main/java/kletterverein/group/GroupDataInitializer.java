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

import java.util.ArrayList;

import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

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

  GroupDataInitializer(GroupRepository groupRepository) {

    Assert.notNull(groupRepository, "groupRepository must not be null!");

    this.groupRepository = groupRepository;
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

    // groupRepository.save(new Group("Group 1", new ArrayList<>()));
    // groupRepository.save(new Group("Group 2", new ArrayList<>()));
    // groupRepository.save(new Group("Group 3", new ArrayList<>()));
    // groupRepository.save(new Group("Group 4", new ArrayList<>()));
    // groupRepository.save(new Group("Group 5", new ArrayList<>()));
    // groupRepository.save(new Group("Group 6", new ArrayList<>()));
    // groupRepository.save(new Group("Group 7", new ArrayList<>()));

    LOG.info("Created default catalog entries.");
  }
}
