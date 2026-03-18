package com.mercedesbenz.om.common.service;

public interface GsonCloneFactory {
    <S> S deepClone(S source, Class<S> clazz);
}
