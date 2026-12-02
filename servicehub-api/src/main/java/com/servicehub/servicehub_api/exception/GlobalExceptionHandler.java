package com.servicehub.servicehub_api.exception;

import com.servicehub.servicehub_api.v1.HubProblem;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.Instant;
import java.util.*;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(HubProblem.class)
 ResponseEntity<ProblemDetail> domain(HubProblem ex,HttpServletRequest r) {return problem(ex.status,ex.type,ex.getMessage(),r);}
 @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
 ResponseEntity<ProblemDetail> authentication(Exception ex,HttpServletRequest r) {return problem(401,"unauthorized","Credenciais inválidas.",r);}
 @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
 ResponseEntity<ProblemDetail> denied(Exception ex,HttpServletRequest r) {return problem(403,"forbidden","Acesso negado.",r);}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException ex,HttpServletRequest r) {
  var errors=ex.getBindingResult().getFieldErrors().stream().map(e->Map.of("field",e.getField(),"message",Objects.requireNonNullElse(e.getDefaultMessage(),"Inválido"))).toList();
  var fields=new LinkedHashMap<String,String>();errors.forEach(e->fields.putIfAbsent(e.get("field"),e.get("message")));
  var response=problem(400,"validation-error","Um ou mais campos estão inválidos.",r);
  response.getBody().setProperty("errors",errors);response.getBody().setProperty("fields",fields);return response;
 }
 @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
  org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
  org.springframework.web.bind.MissingServletRequestParameterException.class,
  org.springframework.web.method.annotation.HandlerMethodValidationException.class,
  jakarta.validation.ConstraintViolationException.class})
 ResponseEntity<ProblemDetail> malformed(Exception ex,HttpServletRequest r) {return problem(400,"validation-error","Requisição inválida. Confira os campos e valores de enum no OpenAPI.",r);}
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
 ResponseEntity<ProblemDetail> integrity(Exception ex,HttpServletRequest r) {return problem(409,"business-rule","Dados em conflito com um registro existente.",r);}
 @ExceptionHandler(IllegalArgumentException.class)
 ResponseEntity<ProblemDetail> conflict(IllegalArgumentException ex,HttpServletRequest r) {return problem(409,"email-already-exists",ex.getMessage(),r);}
 @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
 ResponseEntity<ProblemDetail> status(org.springframework.web.server.ResponseStatusException ex,HttpServletRequest r) {
  int status=ex.getStatusCode().value();return problem(status,status==404?"not-found":"validation-error",Objects.requireNonNullElse(ex.getReason(),"Requisição recusada."),r);
 }
 @ExceptionHandler({org.springframework.web.servlet.resource.NoResourceFoundException.class,org.springframework.web.servlet.NoHandlerFoundException.class})
 ResponseEntity<ProblemDetail> missing(Exception ex,HttpServletRequest r) {return problem(404,"not-found","Recurso não encontrado.",r);}
 @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
 ResponseEntity<ProblemDetail> method(Exception ex,HttpServletRequest r) {return problem(405,"method-not-allowed","Método não permitido.",r);}
 @ExceptionHandler(org.springframework.web.HttpMediaTypeNotSupportedException.class)
 ResponseEntity<ProblemDetail> media(Exception ex,HttpServletRequest r) {return problem(415,"unsupported-media-type","Use Content-Type application/json.",r);}
 @ExceptionHandler(Exception.class)
 ResponseEntity<ProblemDetail> unexpected(Exception ex,HttpServletRequest r) {
  log.error("Falha inesperada no processamento da requisição",ex);
  return problem(500,"internal-error","Erro interno. Informe o X-Request-Id ao suporte.",r);
 }
 private ResponseEntity<ProblemDetail> problem(int status,String type,String detail,HttpServletRequest r) {
  var p=ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status),detail);p.setType(URI.create("urn:servicehub:problem:"+type));
  p.setTitle(switch(status) {case 400->"Dados inválidos";case 401->"Não autenticado";case 403->"Acesso negado";case 404->"Não encontrado";case 409->"invalid-transition".equals(type)?"Transição de status inválida":"Conflito";default->"Erro na requisição";});
  p.setInstance(URI.create(r.getRequestURI()));p.setProperty("timestamp",Instant.now().toString());
  p.setProperty("error",detail);return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(p);
 }
}
