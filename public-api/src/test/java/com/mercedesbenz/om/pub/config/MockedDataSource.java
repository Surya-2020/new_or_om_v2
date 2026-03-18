package com.mercedesbenz.om.pub.config;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.mockito.Mock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;


@Configuration
public class MockedDataSource {

    @Mock
    private DataSource dataSource;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Bean
    public DataSource dataSource() {
        return dataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate() {
        return jdbcTemplate;
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Bean
    public XmlMapper xmlMapper() {
        return new XmlMapper();
    }
}

