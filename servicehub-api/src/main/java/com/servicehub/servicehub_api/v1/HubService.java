package com.servicehub.servicehub_api.v1;

import static com.servicehub.servicehub_api.v1.HubDtos.*;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.security.JwtService;
import io.micrometer.core.instrument.MeterRegistry;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.*;
import org.springframework.web.util.HtmlUtils;

/** Regras RN01–RN13 do Mapa; nunca recebe identidade ou propriedade do body. */
@Service
@Transactional
public class HubService {
 private final HubUserRepository users;
 private final OfferingRepository services;
 private final WorkOrderRepository orders;
 private final ReviewRepository reviews;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 private final MeterRegistry meters;
 public HubService(HubUserRepository users,OfferingRepository services,WorkOrderRepository orders,
  ReviewRepository reviews,PasswordEncoder encoder,JwtService jwt,MeterRegistry meters) {
  this.users=users;this.services=services;this.orders=orders;this.reviews=reviews;
  this.encoder=encoder;this.jwt=jwt;this.meters=meters;
 }
 public UserView register(Register dto) {
  if(dto.role()==Role.ADMIN) throw new HubProblem(400,"validation-error","No cadastro, role deve ser CLIENT ou PROVIDER.");
  if(users.existsByEmailIgnoreCase(dto.email())) throw new HubProblem(409,"email-already-exists","E-mail já cadastrado.");
  var u=new HubUser();u.fullName=dto.fullName();u.email=dto.email();u.passwordHash=encoder.encode(dto.password());u.role=dto.role();
  return view(users.saveAndFlush(u));
 }
 public Token login(Login dto) {
  var u=users.findByEmailIgnoreCase(dto.email().strip()).orElseThrow(this::unauthorized);
  if(!u.isActive() || !encoder.matches(dto.password(),u.getPasswordHash())) throw unauthorized();
  return new Token(jwt.gerarV1(u.getEmail(),u.getId(),u.getRole().name()),"Bearer",jwt.getExpirationSeconds());
 }
 public HubUser current() {
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth==null || !(auth.getPrincipal() instanceof HubPrincipal p)) throw unauthorized();
  return users.findById(p.id()).filter(u->u.isActive()).orElseThrow(this::unauthorized);
 }
 public UserView me() { return view(current()); }
 public PageView<UserView> users(Pageable page) { admin(current()); return PageView.from(users.findAll(page).map(HubService::view)); }
 public UserView user(Long id) { var actor=current();ownOrAdmin(actor,id);return view(userEntity(id)); }
 public UserView updateUser(Long id,UserEdit dto) {
  var actor=current();ownOrAdmin(actor,id);var u=userEntity(id);
  u.fullName=dto.fullName().strip();u.phone=dto.phone();u.bio=escape(dto.bio());u.avatarUrl=dto.avatarUrl();
  return view(users.saveAndFlush(u));
 }
 public UserView changeRole(Long id,Role role) {
  var actor=current();admin(actor);var u=users.locked(id).orElseThrow(HubProblem::missing);
  if(actor.getId().equals(id)) throw HubProblem.rule("Não é permitido alterar o próprio papel.");
  if(u.getRole()==Role.ADMIN && role!=Role.ADMIN && users.countByRoleAndActiveTrue(Role.ADMIN)<=1) throw HubProblem.rule("O último ADMIN não pode ser removido.");
  u.role=role;return view(users.saveAndFlush(u));
 }
 public UserView activateUser(Long id,boolean active) {
  var actor=current();admin(actor);var u=users.locked(id).orElseThrow(HubProblem::missing);
  if(!active) {
   if(actor.getId().equals(id)) throw HubProblem.rule("Não é permitido desativar a própria conta.");
   if(u.getRole()==Role.ADMIN && u.isActive() && users.countByRoleAndActiveTrue(Role.ADMIN)<=1) throw HubProblem.rule("O último ADMIN não pode ser desativado.");
   if(orders.activeForUser(id)>0) throw HubProblem.rule("Usuário possui ordens ativas.");
   for(var s:services.findByProviderId(id)) { s.active=false;services.save(s); }
  }
  u.active=active;return view(users.saveAndFlush(u));
 }
 public ServiceView createService(ServiceCreate dto) {
  var actor=current();if(actor.getRole()!=Role.PROVIDER) throw HubProblem.forbidden();
  // O mesmo lock é usado na desativação: não se publica para uma conta recém-desativada.
  actor=users.locked(actor.getId()).filter(u->u.isActive()).orElseThrow(this::unauthorized);
  var s=new Offering();s.title=dto.title().strip();s.description=escape(dto.description());s.price=dto.price();s.category=dto.category();s.provider=actor;
  s=services.saveAndFlush(s);countAfterCommit("servicehub.services.publications","result","success");return view(s);
 }
 public ServiceView updateService(Long id,ServiceEdit dto) {
  var actor=current();var s=services.locked(id).orElseThrow(HubProblem::missing);ownOrAdmin(actor,s.getProvider().getId());
  if(Boolean.FALSE.equals(dto.active()) && orders.activeForService(id)>0) throw HubProblem.rule("Serviço possui ordens ativas.");
  s.title=dto.title().strip();s.description=escape(dto.description());s.price=dto.price();s.category=dto.category();
  if(dto.active()!=null) s.active=dto.active();return view(services.saveAndFlush(s));
 }
 public void deleteService(Long id) {
  var actor=current();var s=services.locked(id).orElseThrow(HubProblem::missing);ownOrAdmin(actor,s.getProvider().getId());
  if(orders.activeForService(id)>0) throw HubProblem.rule("Serviço possui ordens ativas.");s.active=false;services.save(s);
 }
 @Transactional(readOnly=true)
 public ServiceView service(Long id) { return view(visibleService(id)); }
 private Offering visibleService(Long id) {
  var s=services.findById(id).orElseThrow(HubProblem::missing);
  if(!s.isActive()) {
   var auth=SecurityContextHolder.getContext().getAuthentication();
   if(auth==null || !(auth.getPrincipal() instanceof HubPrincipal p) ||
     (!p.id().equals(s.getProvider().getId()) && !p.role().equals("ADMIN"))) throw HubProblem.missing();
  }
  return s;
 }
 @Transactional(readOnly=true)
 public PageView<ServiceView> services(Pageable page,ServiceCategory category,Long providerId,BigDecimal minPrice,BigDecimal maxPrice,String q) {
  if(minPrice!=null && maxPrice!=null && minPrice.compareTo(maxPrice)>0) throw new HubProblem(400,"validation-error","minPrice deve ser menor ou igual a maxPrice.");
  Specification<Offering> spec=(root,query,cb)-> {
   var p=new ArrayList<jakarta.persistence.criteria.Predicate>();p.add(cb.isTrue(root.get("active")));
   if(category!=null)p.add(cb.equal(root.get("category"),category));
   if(providerId!=null)p.add(cb.equal(root.get("provider").get("id"),providerId));
   if(minPrice!=null)p.add(cb.greaterThanOrEqualTo(root.get("price"),minPrice));
   if(maxPrice!=null)p.add(cb.lessThanOrEqualTo(root.get("price"),maxPrice));
   if(q!=null && !q.isBlank())p.add(cb.like(cb.lower(root.get("title")),"%"+q.toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%",'\\'));
   return cb.and(p.toArray(jakarta.persistence.criteria.Predicate[]::new));
  };
  return PageView.from(services.findAll(spec,page).map(HubService::view));
 }
 public OrderView createOrder(OrderCreate dto) {
  var actor=current();if(actor.getRole()==Role.ADMIN)throw HubProblem.forbidden();
  actor=users.locked(actor.getId()).filter(u->u.isActive()).orElseThrow(this::unauthorized);
  var s=services.locked(dto.serviceId()).orElseThrow(HubProblem::missing);
  if(!s.isActive() || !s.getProvider().isActive())throw HubProblem.rule("Serviço inativo.");
  if(s.getProvider().getId().equals(actor.getId()))throw HubProblem.rule("Não é permitido contratar o próprio serviço.");
  var r=new WorkOrder();r.service=s;r.client=actor;r.totalPrice=s.getPrice();r.scheduledAt=dto.scheduledAt();r.notes=escape(dto.notes());
  r=orders.saveAndFlush(r);transitionMetric(r.getStatus());return view(r);
 }
 @Transactional(readOnly=true)
 public OrderView order(Long id) { var r=orders.findById(id).orElseThrow(HubProblem::missing);participant(current(),r);return view(r); }
 @Transactional(readOnly=true)
 public PageView<OrderView> orders(Pageable page,RequestStatus status,String role) {
  var actor=current();
  if(role!=null && !Set.of("client","provider").contains(role))throw new HubProblem(400,"validation-error","role deve ser client ou provider.");
  Specification<WorkOrder> spec=(root,query,cb)-> {
   var p=new ArrayList<jakarta.persistence.criteria.Predicate>();
   if(actor.getRole()!=Role.ADMIN)p.add(cb.or(cb.equal(root.get("client").get("id"),actor.getId()),cb.equal(root.get("service").get("provider").get("id"),actor.getId())));
   if(status!=null)p.add(cb.equal(root.get("status"),status));
   if("client".equals(role))p.add(cb.equal(root.get("client").get("id"),actor.getId()));
   if("provider".equals(role))p.add(cb.equal(root.get("service").get("provider").get("id"),actor.getId()));
   return cb.and(p.toArray(jakarta.persistence.criteria.Predicate[]::new));
  };
  return PageView.from(orders.findAll(spec,page).map(HubService::view));
 }
 public OrderView changeStatus(Long id,RequestStatus to) {
  var actor=current();var r=orders.locked(id).orElseThrow(HubProblem::missing);participant(actor,r);
  if(actor.getRole()!=Role.ADMIN && !actor.getId().equals(r.getService().getProvider().getId()) && to!=RequestStatus.CANCELLED)throw HubProblem.forbidden();
  if(!r.getStatus().canTransitionTo(to)) throw new HubProblem(409,"invalid-transition","Não é possível mudar de "+r.getStatus()+" para "+to+".");
  r.status=to;r=orders.saveAndFlush(r);transitionMetric(to);return view(r);
 }
 public ReviewView createReview(Long id,ReviewCreate dto) {
  var actor=current();var r=orders.locked(id).orElseThrow(HubProblem::missing);
  if(!actor.getId().equals(r.getClient().getId()))throw HubProblem.forbidden();
  if(r.getStatus()!=RequestStatus.COMPLETED)throw HubProblem.rule("Só é possível avaliar ordens concluídas.");
  if(reviews.existsByRequestId(id))throw HubProblem.rule("Esta ordem já foi avaliada.");
  var review=new Review();review.request=r;review.reviewer=actor;review.rating=dto.rating();review.comment=escape(dto.comment());
  return view(reviews.saveAndFlush(review));
 }
 @Transactional(readOnly=true)
 public ReviewView review(Long id) { return view(reviews.findById(id).orElseThrow(HubProblem::missing)); }
 @Transactional(readOnly=true)
 public PageView<ReviewView> reviews(Long serviceId,Pageable page) { visibleService(serviceId);return PageView.from(reviews.findByRequestServiceId(serviceId,page).map(HubService::view)); }
 private void participant(HubUser u,WorkOrder r) { if(u.getRole()!=Role.ADMIN && !u.getId().equals(r.getClient().getId()) && !u.getId().equals(r.getService().getProvider().getId()))throw HubProblem.forbidden(); }
 private HubUser userEntity(Long id) {return users.findById(id).orElseThrow(HubProblem::missing);}
 private void ownOrAdmin(HubUser actor,Long id) { if(actor.getRole()!=Role.ADMIN && !actor.getId().equals(id))throw HubProblem.forbidden(); }
 private void admin(HubUser actor) {if(actor.getRole()!=Role.ADMIN)throw HubProblem.forbidden();}
 private HubProblem unauthorized() {return new HubProblem(401,"unauthorized","Credenciais inválidas ou conta inativa.");}
 private static String escape(String value) {return value==null?null:HtmlUtils.htmlEscape(value.strip());}
 private void transitionMetric(RequestStatus to) {countAfterCommit("servicehub.service_requests.transitions","to",to.name());}
 private void countAfterCommit(String name,String key,String value) {
  TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
   @Override public void afterCommit() {meters.counter(name,key,value).increment();}
  });
 }
 public static UserView view(HubUser u) {return new UserView(u.getId(),u.getFullName(),u.getEmail(),u.getRole(),u.getPhone(),u.getBio(),u.getAvatarUrl(),u.isActive(),u.getCreatedAt(),u.getUpdatedAt());}
 public static ServiceView view(Offering s) {return new ServiceView(s.getId(),s.getTitle(),s.getDescription(),s.getPrice(),s.getCategory(),s.isActive(),s.getProvider().getId(),s.getProvider().getFullName(),s.getCreatedAt(),s.getUpdatedAt());}
 public static OrderView view(WorkOrder r) {return new OrderView(r.getId(),r.getService().getId(),r.getService().getTitle(),r.getClient().getId(),r.getClient().getFullName(),r.getService().getProvider().getId(),r.getStatus(),r.getTotalPrice(),r.getScheduledAt(),r.getNotes(),r.getCreatedAt(),r.getUpdatedAt());}
 public static ReviewView view(Review r) {return new ReviewView(r.getId(),r.getRequest().getId(),r.getRequest().getService().getId(),r.getReviewer().getId(),r.getReviewer().getFullName(),r.getRating(),r.getComment(),r.getCreatedAt());}
}
