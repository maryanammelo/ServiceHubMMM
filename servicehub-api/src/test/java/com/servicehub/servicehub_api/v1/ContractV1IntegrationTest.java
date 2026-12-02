package com.servicehub.servicehub_api.v1;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import com.servicehub.servicehub_api.PostgresIntegrationSupport;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.security.JwtService;
import java.math.BigDecimal;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest @ActiveProfiles("test")
class ContractV1IntegrationTest extends PostgresIntegrationSupport {
 @Autowired WebApplicationContext context;
 @Autowired HubUserRepository users;
 @Autowired OfferingRepository services;
 @Autowired WorkOrderRepository orders;
 @Autowired ReviewRepository reviews;
 @Autowired PasswordEncoder encoder;
 @Autowired JwtService jwt;
 MockMvc mvc;
 private final JsonMapper json=JsonMapper.builder().build();
 private static final String SERVICE="{\"title\":\"Instalação elétrica\",\"description\":\"<b>Segura</b>\",\"price\":150,\"category\":\"ELETRICA\",\"providerId\":99999}";
 @BeforeEach void setup() {
  mvc=MockMvcBuilders.webAppContextSetup(context).addFilters(context.getBean(com.servicehub.servicehub_api.config.RequestIdFilter.class)).apply(springSecurity()).build();
  reviews.deleteAll();orders.deleteAll();services.deleteAll();users.deleteAll();
 }
 @Test @DisplayName("RN01 - email único normalizado, inclusive cadastro concorrente protegido por UNIQUE")
 void rn01() throws Exception {
  call(post("/api/v1/auth/register"),null,registerBody(" CLIENTE@teste.local ","CLIENT"),201);
  var response=call(post("/api/v1/auth/register"),null,registerBody("cliente@teste.local","CLIENT"),409);
  assertEquals("urn:servicehub:problem:email-already-exists",response.path("type").asText());
 }
 @Test @DisplayName("RN02 - BCrypt, nenhum hash na resposta e login real")
 void rn02() throws Exception {
  var body=call(post("/api/v1/auth/register"),null,registerBody("cliente@teste.local","CLIENT"),201);
  assertFalse(body.toString().toLowerCase().contains("password"));
  var user=users.findByEmailIgnoreCase("cliente@teste.local").orElseThrow();
  assertTrue(encoder.matches("Senha123",user.passwordHash));assertNotEquals("Senha123",user.passwordHash);
  var token=call(post("/api/v1/auth/login"),null,"{\"email\":\"cliente@teste.local\",\"password\":\"Senha123\"}",200);
  assertFalse(token.path("accessToken").asText().isBlank());
  assertEquals("Bearer",token.path("tokenType").asText());
  call(post("/api/v1/auth/login"),null,"{\"email\":\"cliente@teste.local\",\"password\":\"errada\"}",401);
 }
 @Test @DisplayName("RN03 - cadastro aceita PROVIDER, recusa ADMIN e só ADMIN muda papel")
 void rn03() throws Exception {
  call(post("/api/v1/auth/register"),null,registerBody("admin@teste.local","ADMIN"),400);
  var provider=call(post("/api/v1/auth/register"),null,registerBody("provider@teste.local","PROVIDER"),201);
  assertEquals("PROVIDER",provider.path("role").asText());
  var client=seed(Role.CLIENT);call(patch("/api/v1/users/"+provider.path("id").asLong()+"/role"),client,"{\"role\":\"ADMIN\"}",403);
 }
 @Test @DisplayName("RN04 e RN05 - providerId vem do token; apenas dono ou ADMIN altera")
 void rn04rn05() throws Exception {
  var owner=seed(Role.PROVIDER);var other=seed(Role.PROVIDER);var s=create(owner);
  assertEquals(owner.id.longValue(),s.path("providerId").asLong());
  String id=s.path("id").asText();call(put("/api/v1/services/"+id),other,SERVICE,403);
  call(delete("/api/v1/services/"+id),other,null,403);
  call(put("/api/v1/services/"+id),seed(Role.ADMIN),SERVICE,200);
 }
 @Test @DisplayName("RN06 - não contrata serviço próprio/inativo, ADMIN não abre ordens")
 void rn06() throws Exception {
  var p=seed(Role.PROVIDER);long id=create(p).path("id").asLong();
  call(post("/api/v1/service-requests"),p,"{\"serviceId\":"+id+"}",409);
  call(post("/api/v1/service-requests"),seed(Role.ADMIN),"{\"serviceId\":"+id+"}",403);
  call(delete("/api/v1/services/"+id),p,null,204);
  call(post("/api/v1/service-requests"),seed(Role.CLIENT),"{\"serviceId\":"+id+"}",409);
 }
 @Test @DisplayName("RN07 - preço congelado na ordem")
 void rn07() throws Exception {
  var p=seed(Role.PROVIDER);var c=seed(Role.CLIENT);long id=create(p).path("id").asLong();long order=order(c,id);
  call(put("/api/v1/services/"+id),p,SERVICE.replace("150","300"),200);
  assertEquals(150,call(get("/api/v1/service-requests/"+order),c,null,200).path("totalPrice").asInt());
 }
 @Test @DisplayName("RN08 - ciclo válido, BOLA, cliente não aceita e estado terminal retorna 409")
 void rn08() throws Exception {
  var p=seed(Role.PROVIDER);var c=seed(Role.CLIENT);long order=order(c,create(p).path("id").asLong());
  transition(order,seed(Role.PROVIDER),"ACCEPTED",403);transition(order,c,"ACCEPTED",403);
  transition(order,p,"COMPLETED",409);
  transition(order,p,"ACCEPTED",200);transition(order,p,"IN_PROGRESS",200);transition(order,p,"COMPLETED",200);
  assertEquals("urn:servicehub:problem:invalid-transition",transition(order,p,"PENDING",409).path("type").asText());
 }
 @Test @DisplayName("RN09 - apenas cliente da ordem concluída pode avaliar, uma vez")
 void rn09() throws Exception {
  var p=seed(Role.PROVIDER);var c=seed(Role.CLIENT);long id=create(p).path("id").asLong();long order=order(c,id);
  String path="/api/v1/service-requests/"+order+"/reviews";String dto="{\"rating\":5,\"comment\":\"<script>teste</script>\"}";
  call(post(path),c,dto,409);call(post(path),p,dto,403);
  transition(order,p,"ACCEPTED",200);transition(order,p,"IN_PROGRESS",200);transition(order,p,"COMPLETED",200);
  var review=call(post(path),c,dto,201);assertTrue(review.path("comment").asText().contains("&lt;script&gt;"));
  call(post(path),c,dto,409);
  assertEquals(1,call(get("/api/v1/services/"+id+"/reviews"),null,null,200).path("content").size());
 }
 @Test @DisplayName("RN10 - ordens ativas bloqueiam exclusão de serviço e usuário")
 void rn10() throws Exception {
  var p=seed(Role.PROVIDER);var c=seed(Role.CLIENT);var admin=seed(Role.ADMIN);long id=create(p).path("id").asLong();order(c,id);
  call(delete("/api/v1/services/"+id),p,null,409);call(delete("/api/v1/users/"+p.id),admin,null,409);
  call(delete("/api/v1/users/"+c.id),admin,null,409);
 }
 @Test @DisplayName("RN11 - desativação em cascata lógica e token revogado pela conta inativa")
 void rn11() throws Exception {
  var p=seed(Role.PROVIDER);var admin=seed(Role.ADMIN);long id=create(p).path("id").asLong();String token=jwt.gerarV1(p.email,p.id,p.role.name());
  call(delete("/api/v1/users/"+p.id),admin,null,204);
  assertFalse(services.findById(id).orElseThrow().active);
  mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isUnauthorized());
  call(post("/api/v1/auth/login"),null,"{\"email\":\""+p.email+"\",\"password\":\"Senha123\"}",401);
 }
 @Test @DisplayName("RN12 - inativo some do catálogo; dono e ADMIN ainda consultam")
 void rn12() throws Exception {
  var p=seed(Role.PROVIDER);long id=create(p).path("id").asLong();call(delete("/api/v1/services/"+id),p,null,204);
  call(get("/api/v1/services/"+id),null,null,404);call(get("/api/v1/services/"+id),p,null,200);
  assertEquals(0,call(get("/api/v1/services"),null,null,200).path("content").size());
 }
 @Test @DisplayName("RN13 - perfil e ordens de outra pessoa não são expostos")
 void rn13() throws Exception {
  var p=seed(Role.PROVIDER);var c=seed(Role.CLIENT);var other=seed(Role.CLIENT);long id=order(c,create(p).path("id").asLong());
  call(get("/api/v1/users/"+c.id),other,null,403);call(get("/api/v1/service-requests/"+id),other,null,403);
  assertEquals(0,call(get("/api/v1/service-requests"),other,null,200).path("content").size());
 }
 @Test void rotasProtegidasSemTokenRetornam401ProblemDetail() throws Exception {
  MockHttpServletRequestBuilder[] routes={get("/api/v1/auth/me"),get("/api/v1/users"),get("/api/v1/users/1"),put("/api/v1/users/1"),delete("/api/v1/users/1"),patch("/api/v1/users/1/role"),patch("/api/v1/users/1/active"),post("/api/v1/services"),put("/api/v1/services/1"),delete("/api/v1/services/1"),get("/api/v1/service-requests"),get("/api/v1/service-requests/1"),post("/api/v1/service-requests"),patch("/api/v1/service-requests/1/status"),post("/api/v1/service-requests/1/reviews"),get("/actuator/metrics"),get("/actuator/prometheus")};
  for(var route:routes) assertEquals("urn:servicehub:problem:unauthorized",call(route,null,"{}",401).path("type").asText());
 }
 @Test void corsRequestIdEMetricasProtegidas() throws Exception {
  mvc.perform(options("/api/v1/services").header("Origin","http://localhost:5173").header("Access-Control-Request-Method","POST").header("Access-Control-Request-Headers","Authorization,Content-Type"))
   .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));
  mvc.perform(get("/api/v1/info").header("X-Request-Id","teste_123")).andExpect(status().isOk()).andExpect(header().string("X-Request-Id","teste_123"));
  call(get("/actuator/health"),null,null,200);call(get("/actuator/prometheus"),seed(Role.CLIENT),null,403);
  var p=seed(Role.PROVIDER);long serviceId=create(p).path("id").asLong();order(seed(Role.CLIENT),serviceId);var admin=seed(Role.ADMIN);
  String metrics=mvc.perform(get("/actuator/prometheus").header("Authorization","Bearer "+jwt.gerarV1(admin.email,admin.id,"ADMIN"))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
  assertTrue(metrics.contains("servicehub_services_publications_total"),metrics.lines().filter(line->line.contains("servicehub")).toList().toString());
  assertTrue(metrics.contains("servicehub_service_requests_transitions_total"));
 }
 @Test void openApiV1PublicaRotasECriacao201() throws Exception {
  var api=call(get("/api-docs/v1"),null,null,200);
  assertTrue(api.path("paths").has("/api/v1/services"));
  assertTrue(api.path("paths").path("/api/v1/services").path("post").path("responses").has("201"));
  assertFalse(api.path("paths").has("/api/servicos"));
 }
 @Test void tamanhoDoTituloConsideraTextoNormalizado() throws Exception {
  call(post("/api/v1/services"),seed(Role.PROVIDER),SERVICE.replace("Instalação elétrica"," a "),400);
  assertEquals(0,services.count());
 }
 @Test void paginaLimitadaEnumInvalidoEOrdenacaoRejeitada() throws Exception {
  assertEquals(100,call(get("/api/v1/services?size=500"),null,null,200).path("page").path("size").asInt());
  call(get("/api/v1/services?sort=provider.passwordHash,asc"),null,null,400);
  call(get("/api/v1/services?category=INVALIDA"),null,null,400);
 }
 private HubUser seed(Role role) {
  var u=new HubUser();u.fullName="Usuário de teste";u.email=UUID.randomUUID()+"@teste.local";u.role=role;u.passwordHash=encoder.encode("Senha123");return users.saveAndFlush(u);
 }
 private JsonNode create(HubUser p) throws Exception {return call(post("/api/v1/services"),p,SERVICE,201);}
 private long order(HubUser c,long service) throws Exception {return call(post("/api/v1/service-requests"),c,"{\"serviceId\":"+service+"}",201).path("id").asLong();}
 private JsonNode transition(long id,HubUser actor,String to,int expected) throws Exception {return call(patch("/api/v1/service-requests/"+id+"/status"),actor,"{\"status\":\""+to+"\"}",expected);}
 private String registerBody(String email,String role) {return "{\"fullName\":\"Pessoa Teste\",\"email\":\""+email+"\",\"password\":\"Senha123\",\"role\":\""+role+"\"}";}
 private JsonNode call(MockHttpServletRequestBuilder builder,HubUser actor,String body,int expected) throws Exception {
  if(actor!=null)builder.header("Authorization","Bearer "+jwt.gerarV1(actor.email,actor.id,actor.role.name()));
  if(body!=null)builder.contentType(MediaType.APPLICATION_JSON).content(body);
  var result=mvc.perform(builder).andExpect(status().is(expected)).andExpect(header().exists("X-Request-Id"));
  if(expected>=400)result.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
  String response=result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
  return response.isBlank()?json.nullNode():json.readTree(response);
 }
}
