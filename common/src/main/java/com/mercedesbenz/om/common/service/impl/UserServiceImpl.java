package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.UserCreateRequest;
import com.mercedesbenz.om.common.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserServiceImpl implements UserService {

    public final Map<String, Map<String, Set<String>>> roles = new ConcurrentHashMap<>();


    @Override
    public Map<String, Set<String>> get(String subject) {
        return roles.get(subject);
    }

    @Override
    public Map<String, Set<String>> create(UserCreateRequest request) {
        return roles.put(request.getSubject(), request.getClaims());
    }

    @Override
    public void remove(String subject) {
        roles.remove(subject);
    }
}
