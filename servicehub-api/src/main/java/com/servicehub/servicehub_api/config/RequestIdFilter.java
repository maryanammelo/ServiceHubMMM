package com.servicehub.servicehub_api.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component @Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {
 private static final Logger log=LoggerFactory.getLogger(RequestIdFilter.class);
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
  String received=request.getHeader("X-Request-Id");
  String id=received!=null && received.matches("[A-Za-z0-9_-]{1,64}")?received:UUID.randomUUID().toString();
  MDC.put("requestId",id);response.setHeader("X-Request-Id",id);long start=System.nanoTime();
  try {chain.doFilter(request,response);}
  finally {
   log.info("http_request method={} path={} status={} durationMs={}",request.getMethod(),request.getRequestURI(),response.getStatus(),(System.nanoTime()-start)/1_000_000);
   MDC.remove("requestId");
  }
 }
}
