package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.UserCreateRequest;

import java.util.Map;
import java.util.Set;

public interface UserService {

    Map<String, Set<String>> get(String subject);

    Map<String, Set<String>> create(UserCreateRequest request);

    void remove(String subject);

}
