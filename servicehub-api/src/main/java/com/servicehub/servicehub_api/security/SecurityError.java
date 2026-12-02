package com.servicehub.servicehub_api.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import jakarta.servlet.http.*;
import tools.jackson.databind.json.JsonMapper;

final class SecurityError {
 private SecurityError() {}
 static void write(HttpServletRequest request,HttpServletResponse response,int status,String message) throws IOException {
  response.setStatus(status);response.setContentType("application/problem+json");response.setCharacterEncoding("UTF-8");
  String body=JsonMapper.builder().build().writeValueAsString(Map.of(
   "type","urn:servicehub:problem:"+(status==401?"unauthorized":"forbidden"),
   "title",status==401?"Não autenticado":"Acesso negado","status",status,"detail",message,
   "instance",request.getRequestURI(),"timestamp",Instant.now().toString(),"error",message));
  response.getWriter().write(body);
 }
}
