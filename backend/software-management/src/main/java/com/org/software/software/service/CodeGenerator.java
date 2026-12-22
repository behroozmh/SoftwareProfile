package com.org.software.software.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CodeGenerator {

    private final JdbcTemplate jdbcTemplate;

    public CodeGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextSoftwareCode() {
        Long value = jdbcTemplate.queryForObject("select nextval('software_code_seq')", Long.class);
        long number = value == null ? 1L : value;
        return String.format("SW-%06d", number);
    }
}
