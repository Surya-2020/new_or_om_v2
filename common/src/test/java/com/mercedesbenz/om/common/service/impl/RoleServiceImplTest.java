package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Role;
import com.mercedesbenz.om.common.repository.RoleRepository;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

  private static final Long ROLE_ID_1 = 1L;
  private static final Long ROLE_ID_2 = 2L;
  private static final Long ROLE_ID_3 = 3L;
  private static final String ROLE_NAME_ADMIN = "ADMIN";
  private static final String ROLE_NAME_USER = "USER";
  private static final String ROLE_NAME_MANAGER = "MANAGER";

  @Mock
  private RoleRepository roleRepository;

  private RoleServiceImpl roleService;

  @Test
  void should_getAllRoles() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    List<Role> roles = Arrays.asList(
        createRole(ROLE_ID_1, ROLE_NAME_ADMIN),
        createRole(ROLE_ID_2, ROLE_NAME_USER),
        createRole(ROLE_ID_3, ROLE_NAME_MANAGER)
    );
    when(roleRepository.findAll()).thenReturn(roles);

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertEquals(3, result.size());
    assertTrue(result.contains(roles.get(0)));
    assertTrue(result.contains(roles.get(1)));
    assertTrue(result.contains(roles.get(2)));
    verify(roleRepository, times(1)).findAll();
  }

  @Test
  void should_getAllRoles_emptyList() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    when(roleRepository.findAll()).thenReturn(Collections.emptyList());

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertEquals(0, result.size());
    assertTrue(result.isEmpty());
    verify(roleRepository, times(1)).findAll();
  }

  @Test
  void should_getAllRoles_singleRole() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    List<Role> roles = Arrays.asList(createRole(ROLE_ID_1, ROLE_NAME_ADMIN));
    when(roleRepository.findAll()).thenReturn(roles);

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertTrue(result.contains(roles.get(0)));
    verify(roleRepository, times(1)).findAll();
  }

  @Test
  void should_getAllRoles_returnHashSet() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    List<Role> roles = Arrays.asList(
        createRole(ROLE_ID_1, ROLE_NAME_ADMIN),
        createRole(ROLE_ID_2, ROLE_NAME_USER)
    );
    when(roleRepository.findAll()).thenReturn(roles);

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertTrue(result instanceof HashSet);
    assertEquals(2, result.size());
    verify(roleRepository, times(1)).findAll();
  }

  @Test
  void should_getAllRoles_multipleInvocations() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    List<Role> roles1 = Arrays.asList(createRole(ROLE_ID_1, ROLE_NAME_ADMIN));
    List<Role> roles2 = Arrays.asList(
        createRole(ROLE_ID_1, ROLE_NAME_ADMIN),
        createRole(ROLE_ID_2, ROLE_NAME_USER)
    );
    when(roleRepository.findAll()).thenReturn(roles1, roles2);

    // when
    Set<Role> result1 = roleService.all();
    Set<Role> result2 = roleService.all();

    // then
    assertEquals(1, result1.size());
    assertEquals(2, result2.size());
    verify(roleRepository, times(2)).findAll();
  }

  @Test
  void should_getAllRoles_withDifferentRoleNames() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    List<Role> roles = Arrays.asList(
        createRole(1L, "SUPER_ADMIN"),
        createRole(2L, "GUEST"),
        createRole(3L, "MODERATOR"),
        createRole(4L, "VIEWER"),
        createRole(5L, "EDITOR")
    );
    when(roleRepository.findAll()).thenReturn(roles);

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertEquals(5, result.size());
    verify(roleRepository, times(1)).findAll();
  }

  @Test
  void should_getAllRoles_verifyHashSetContainsAllElements() {
    // given
    roleService = new RoleServiceImpl(roleRepository);
    Role role1 = createRole(ROLE_ID_1, ROLE_NAME_ADMIN);
    Role role2 = createRole(ROLE_ID_2, ROLE_NAME_USER);
    List<Role> roles = Arrays.asList(role1, role2);
    when(roleRepository.findAll()).thenReturn(roles);

    // when
    Set<Role> result = roleService.all();

    // then
    assertNotNull(result);
    assertEquals(2, result.size());
    assertTrue(result.stream().anyMatch(r -> r.getId().equals(ROLE_ID_1) && r.getName().equals(ROLE_NAME_ADMIN)));
    assertTrue(result.stream().anyMatch(r -> r.getId().equals(ROLE_ID_2) && r.getName().equals(ROLE_NAME_USER)));
    verify(roleRepository, times(1)).findAll();
  }

  private Role createRole(Long id, String name) {
    return Role.builder()
        .id(id)
        .name(name)
        .build();
  }
}
