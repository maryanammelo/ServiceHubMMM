package com.servicehub.servicehub_api.v1;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="service_requests")
public class WorkOrder extends Timestamped {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="service_id") public Offering service;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="client_id") public HubUser client;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) public RequestStatus status=RequestStatus.PENDING;
 public LocalDateTime scheduledAt;
 @Column(columnDefinition="text") public String notes;
 @Column(nullable=false,precision=10,scale=2) public BigDecimal totalPrice;
 public Offering getService() {return service;}
 public HubUser getClient() {return client;}
 public RequestStatus getStatus() {return status;}
 public LocalDateTime getScheduledAt() {return scheduledAt;}
 public String getNotes() {return notes;}
 public BigDecimal getTotalPrice() {return totalPrice;}
}
