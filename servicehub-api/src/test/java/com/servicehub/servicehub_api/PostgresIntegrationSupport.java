package com.servicehub.servicehub_api;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Um banco real por JVM; não pula testes quando o Docker está indisponível. */
public abstract class PostgresIntegrationSupport {
 private static final PostgreSQLContainer POSTGRES=new PostgreSQLContainer("postgres:16-alpine");
 static {POSTGRES.start();}
 @DynamicPropertySource static void database(DynamicPropertyRegistry properties) {
  properties.add("spring.datasource.url",POSTGRES::getJdbcUrl);
  properties.add("spring.datasource.username",POSTGRES::getUsername);
  properties.add("spring.datasource.password",POSTGRES::getPassword);
 }
}
