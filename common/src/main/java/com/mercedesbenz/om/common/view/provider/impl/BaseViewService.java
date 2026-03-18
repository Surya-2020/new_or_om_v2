package com.mercedesbenz.om.common.view.provider.impl;

import com.mercedesbenz.om.common.view.provider.ViewProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BaseViewService {

    @Autowired
    private final List<ViewProvider> providers;

    public List<String> getApplicableViews(Long brandId){
        return providers.stream()
                .flatMap(provider -> provider.provide(brandId).stream())
                .toList();
    }
}
