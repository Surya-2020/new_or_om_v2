package com.mercedesbenz.om.common.service.impl;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.service.GsonCloneFactory;
import org.springframework.stereotype.Service;

@Service
public record GsonCloneFactoryImpl(Gson gson) implements GsonCloneFactory {
    @Override
    public <S> S deepClone(S source, Class<S> clazz) {
        return gson.fromJson(gson.toJson(source), clazz);
    }
}
