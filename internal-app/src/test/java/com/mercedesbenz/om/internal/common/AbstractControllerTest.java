package com.mercedesbenz.om.internal.common;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

public abstract class AbstractControllerTest {

    protected MockMvc mockMvc;
    @InjectMocks
    protected MockHttpServletRequest mockHttpServletRequest;
    @InjectMocks
    private MockHttpSession sessionMock;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        configureMockMvc();

        mockHttpServletRequest.setSession(sessionMock);

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockHttpServletRequest));
    }

    public abstract Object getController();

    protected void configureMockMvc() {
        this.mockMvc = standaloneSetup(getController())
                .alwaysDo(print())
                .build();
    }

}
