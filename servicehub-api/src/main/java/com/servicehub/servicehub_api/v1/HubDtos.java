package com.servicehub.servicehub_api.v1;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import jakarta.validation.constraints.*;
import com.servicehub.servicehub_api.model.Role;
import org.springframework.data.domain.Page;
public final class HubDtos {
 private HubDtos() {}
 public record Register(@NotBlank @Size(min=2,max=100) String fullName,
  @NotBlank @Email @Size(max=255) String email,
  @NotBlank @Size(min=8,max=72) @Pattern(regexp="^(?=.*[A-Z])(?=.*[0-9]).+$",message="A senha deve conter letra maiúscula e número") String password,
  @NotNull Role role) {
  public Register { fullName=strip(fullName); email=email==null?null:email.strip().toLowerCase(Locale.ROOT); }
  @com.fasterxml.jackson.annotation.JsonIgnore
  @AssertTrue(message="Senha excede 72 bytes UTF-8") public boolean isPasswordWithinLimit() { return password==null || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72; }
 }
 public record Login(@NotBlank @Email String email,@NotBlank String password) {}
 public record UserEdit(@NotBlank @Size(min=2,max=100) String fullName,@Size(max=20) String phone,@Size(max=2000) String bio,@Size(max=500) String avatarUrl) {
  public UserEdit { fullName=strip(fullName); }
 }
 public record RoleEdit(@NotNull Role role) {}
 public record ActiveEdit(@NotNull Boolean active) {}
 public record ServiceCreate(@NotBlank @Size(min=3,max=150) String title,@Size(max=2000) String description,
  @NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") @Digits(integer=8,fraction=2) BigDecimal price,@NotNull ServiceCategory category) {
  public ServiceCreate { title=strip(title); }
 }
 public record ServiceEdit(@NotBlank @Size(min=3,max=150) String title,@Size(max=2000) String description,
  @NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") @Digits(integer=8,fraction=2) BigDecimal price,@NotNull ServiceCategory category,Boolean active) {
  public ServiceEdit { title=strip(title); }
 }
 public record OrderCreate(@NotNull @Positive Long serviceId,@Future LocalDateTime scheduledAt,@Size(max=1000) String notes) {}
 public record StatusEdit(@NotNull RequestStatus status) {}
 public record ReviewCreate(@NotNull @Min(1) @Max(5) Short rating,@Size(max=1000) String comment) {}
 public record Token(String accessToken,String tokenType,long expiresIn) {}
 public record UserView(Long id,String fullName,String email,Role role,String phone,String bio,String avatarUrl,boolean active,LocalDateTime createdAt,LocalDateTime updatedAt) {}
 public record ServiceView(Long id,String title,String description,BigDecimal price,ServiceCategory category,boolean active,Long providerId,String providerName,LocalDateTime createdAt,LocalDateTime updatedAt) {}
 public record OrderView(Long id,Long serviceId,String serviceTitle,Long clientId,String clientName,Long providerId,RequestStatus status,BigDecimal totalPrice,LocalDateTime scheduledAt,String notes,LocalDateTime createdAt,LocalDateTime updatedAt) {}
 public record ReviewView(Long id,Long requestId,Long serviceId,Long reviewerId,String reviewerName,Short rating,String comment,LocalDateTime createdAt) {}
 public record PageInfo(int size,int number,long totalElements,int totalPages) {}
 public record PageView<T>(List<T> content,PageInfo page) {
  public static <T> PageView<T> from(Page<T> p) { return new PageView<>(p.getContent(),new PageInfo(p.getSize(),p.getNumber(),p.getTotalElements(),p.getTotalPages())); }
 }
 public static String strip(String s) { return s==null?null:s.strip(); }
}
