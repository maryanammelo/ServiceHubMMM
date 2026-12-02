package com.servicehub.servicehub_api.v1;

import static com.servicehub.servicehub_api.v1.HubDtos.*;
import java.math.BigDecimal;
import java.net.URI;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name="bearerAuth")
@io.swagger.v3.oas.annotations.responses.ApiResponses({
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Dados inválidos",content=@io.swagger.v3.oas.annotations.media.Content(mediaType="application/problem+json",schema=@io.swagger.v3.oas.annotations.media.Schema(implementation=org.springframework.http.ProblemDetail.class))),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="401",description="Não autenticado"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="403",description="Sem permissão para o recurso"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="404",description="Recurso não encontrado"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="409",description="Regra de negócio ou transição inválida")
})
public class HubController {
 private final HubService hub;
 public HubController(HubService hub) {this.hub=hub;}
 @GetMapping("/info") @io.swagger.v3.oas.annotations.security.SecurityRequirements()
 public Map<String,String> info() {return Map.of("status","OK","version","1.0.0","message","ServiceHub MMM — API de contratação de serviços");}
 @PostMapping("/auth/register") @io.swagger.v3.oas.annotations.security.SecurityRequirements()
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Recurso criado; Location aponta para a consulta")
 public ResponseEntity<UserView> register(@Valid @RequestBody Register dto) {var u=hub.register(dto);return created("/api/v1/users/"+u.id(),u);}
 @PostMapping("/auth/login") @io.swagger.v3.oas.annotations.security.SecurityRequirements()
 public Token login(@Valid @RequestBody Login dto) {return hub.login(dto);}
 @GetMapping("/auth/me") public UserView me() {return hub.me();}
 @GetMapping("/users") @PreAuthorize("hasRole('ADMIN')")
 public PageView<UserView> users(Pageable page) {return hub.users(page(page,"id","fullName","createdAt","email"));}
 @GetMapping("/users/{id}") public UserView user(@PathVariable Long id) {return hub.user(id);}
 @PutMapping("/users/{id}") public UserView editUser(@PathVariable Long id,@Valid @RequestBody UserEdit dto) {return hub.updateUser(id,dto);}
 @DeleteMapping("/users/{id}") @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<Void> deleteUser(@PathVariable Long id) {hub.activateUser(id,false);return ResponseEntity.noContent().build();}
 @PatchMapping("/users/{id}/role") @PreAuthorize("hasRole('ADMIN')")
 public UserView role(@PathVariable Long id,@Valid @RequestBody RoleEdit dto) {return hub.changeRole(id,dto.role());}
 @PatchMapping("/users/{id}/active") @PreAuthorize("hasRole('ADMIN')")
 public UserView active(@PathVariable Long id,@Valid @RequestBody ActiveEdit dto) {return hub.activateUser(id,dto.active());}
 @GetMapping("/services") @io.swagger.v3.oas.annotations.security.SecurityRequirements()
 public PageView<ServiceView> services(Pageable page,@RequestParam(required=false) ServiceCategory category,
  @RequestParam(required=false) Long providerId,@RequestParam(required=false) BigDecimal minPrice,
  @RequestParam(required=false) BigDecimal maxPrice,@RequestParam(required=false) String q) {
  return hub.services(page(page,"id","title","price","createdAt","category"),category,providerId,minPrice,maxPrice,q);
 }
 @GetMapping("/services/{id}") @io.swagger.v3.oas.annotations.security.SecurityRequirements() public ServiceView service(@PathVariable Long id) {return hub.service(id);}
 @PostMapping("/services") @PreAuthorize("hasRole('PROVIDER')")
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Recurso criado; Location aponta para a consulta")
 public ResponseEntity<ServiceView> createService(@Valid @RequestBody ServiceCreate dto) {var s=hub.createService(dto);return created("/api/v1/services/"+s.id(),s);}
 @PutMapping("/services/{id}") public ServiceView editService(@PathVariable Long id,@Valid @RequestBody ServiceEdit dto) {return hub.updateService(id,dto);}
 @DeleteMapping("/services/{id}") public ResponseEntity<Void> deleteService(@PathVariable Long id) {hub.deleteService(id);return ResponseEntity.noContent().build();}
 @GetMapping("/services/{id}/reviews") @io.swagger.v3.oas.annotations.security.SecurityRequirements()
 public PageView<ReviewView> reviews(@PathVariable Long id,Pageable page) {return hub.reviews(id,page(page,"id","createdAt","rating"));}
 @PostMapping("/service-requests") @PreAuthorize("hasAnyRole('CLIENT','PROVIDER')")
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Recurso criado; Location aponta para a consulta")
 public ResponseEntity<OrderView> createOrder(@Valid @RequestBody OrderCreate dto) {var r=hub.createOrder(dto);return created("/api/v1/service-requests/"+r.id(),r);}
 @GetMapping("/service-requests") public PageView<OrderView> orders(Pageable page,
  @RequestParam(required=false) RequestStatus status,@RequestParam(required=false) String role) {return hub.orders(page(page,"id","createdAt","status","scheduledAt"),status,role);}
 @GetMapping("/service-requests/{id}") public OrderView order(@PathVariable Long id) {return hub.order(id);}
 @PatchMapping("/service-requests/{id}/status") public OrderView status(@PathVariable Long id,@Valid @RequestBody StatusEdit dto) {return hub.changeStatus(id,dto.status());}
 @PostMapping("/service-requests/{id}/reviews") @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Recurso criado; Location aponta para a consulta")
 public ResponseEntity<ReviewView> review(@PathVariable Long id,@Valid @RequestBody ReviewCreate dto) {var r=hub.createReview(id,dto);return created("/api/v1/reviews/"+r.id(),r);}
 @GetMapping("/reviews/{id}") @io.swagger.v3.oas.annotations.security.SecurityRequirements() public ReviewView review(@PathVariable Long id) {return hub.review(id);}
 private static <T> ResponseEntity<T> created(String path,T body) {return ResponseEntity.created(URI.create(path)).body(body);}
 private static Pageable page(Pageable page,String...allowed) {
  var fields=Set.of(allowed);
  for(var order:page.getSort()) if(!fields.contains(order.getProperty()))throw new HubProblem(400,"validation-error","Ordenação não permitida: "+order.getProperty());
  return PageRequest.of(page.getPageNumber(),Math.min(page.getPageSize(),100),page.getSort().isSorted()?page.getSort():Sort.by(Sort.Direction.DESC,"createdAt"));
 }
}
