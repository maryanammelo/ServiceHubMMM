package com.servicehub.servicehub_api.v1;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="services")
public class Offering extends Timestamped {
 @Column(nullable=false,length=150) public String title;
 @Column(columnDefinition="text") public String description;
 @Column(nullable=false,precision=10,scale=2) public BigDecimal price;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=50) public ServiceCategory category;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="provider_id") public HubUser provider;
 @Column(name="is_active",nullable=false) public boolean active=true;
 public String getTitle() {return title;}
 public String getDescription() {return description;}
 public BigDecimal getPrice() {return price;}
 public ServiceCategory getCategory() {return category;}
 public HubUser getProvider() {return provider;}
 public boolean isActive() {return active;}
}
