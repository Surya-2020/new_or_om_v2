package com.mercedesbenz.om.common.mapper.base;

import java.util.List;

public interface Mappable<E, D> {

    E toModel(D dto);

    D toDto(E entity);

    List<E> toModel(List<D> dtos);

    List<D> toDto(List<E> entities);
}
