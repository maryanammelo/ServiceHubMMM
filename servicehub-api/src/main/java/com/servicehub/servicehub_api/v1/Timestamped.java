package com.servicehub.servicehub_api.v1;

import jakarta.persistence.*;
import java.time.LocalDateTime;
@MappedSuperclass
public abstract class Timestamped {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,updatable=false) public LocalDateTime createdAt;
 @Column(nullable=false) public LocalDateTime updatedAt;
 @PrePersist void created() { createdAt=LocalDateTime.now(); updatedAt=createdAt; }
 @PreUpdate void updated() { updatedAt=LocalDateTime.now(); }
 public Long getId() {return id;}
 public LocalDateTime getCreatedAt() {return createdAt;}
 public LocalDateTime getUpdatedAt() {return updatedAt;}
}
