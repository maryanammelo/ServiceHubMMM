package com.servicehub.servicehub_api.v1;

import com.servicehub.servicehub_api.model.Role;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements ApplicationRunner {
 private final HubUserRepository users;private final PasswordEncoder encoder;private final Validator validator;
 private final String email,password;
 public AdminBootstrap(HubUserRepository users,PasswordEncoder encoder,Validator validator,
  @Value("${servicehub.admin.email:}") String email,@Value("${servicehub.admin.password:}") String password) {
  this.users=users;this.encoder=encoder;this.validator=validator;this.email=email;this.password=password;
 }
 @Override @Transactional public void run(ApplicationArguments args) {
  if(email.isBlank() && password.isBlank())return;
  var dto=new HubDtos.Register("Administrador",email,password,Role.CLIENT);
  var violations=validator.validate(dto);
  if(!violations.isEmpty())throw new IllegalStateException("Configuração do administrador inicial inválida: "+violations.stream().map(v->v.getPropertyPath()+": "+v.getMessage()).toList());
  if(users.existsByEmailIgnoreCase(dto.email()))return;
  var u=new HubUser();u.fullName=dto.fullName();u.email=dto.email();u.passwordHash=encoder.encode(password);u.role=Role.ADMIN;users.save(u);
 }
}
