package com.mercedesbenz.om.common;

import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.repository.OrderAmendmentSettingsRepository;
import com.mercedesbenz.om.common.view.provider.ViewProvider;
import com.mercedesbenz.om.common.view.provider.impl.BaseViewService;
import com.mercedesbenz.om.common.view.provider.impl.OrderAmendmentView;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
class BaseViewTest {

  @Mock
  private ViewProvider viewProvider1;
  @Mock
  private ViewProvider viewProvider2;

  BaseViewService baseViewService;
  @BeforeEach
  void setUp(){
        baseViewService = new BaseViewService(List.of(viewProvider1, viewProvider2));
  }

  @Test
  void verifyAmendmentProvider() {
    when(viewProvider1.provide(anyLong())).thenReturn(List.of("A"));
    when(viewProvider2.provide(anyLong())).thenReturn(List.of("B"));
    var result = baseViewService.getApplicableViews(9L);
    assertEquals(2, result.size());
  }
}
