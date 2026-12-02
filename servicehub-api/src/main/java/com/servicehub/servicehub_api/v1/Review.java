package com.servicehub.servicehub_api.v1;

import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="reviews")
public class Review {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",unique=true) public WorkOrder request;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reviewer_id") public HubUser reviewer;
 @Column(nullable=false) public Short rating;
 @Column(columnDefinition="text") public String comment;
 @Column(nullable=false,updatable=false) public LocalDateTime createdAt;
 @PrePersist void created() { createdAt=LocalDateTime.now(); }
 public Long getId() {return id;}
 public WorkOrder getRequest() {return request;}
 public HubUser getReviewer() {return reviewer;}
 public Short getRating() {return rating;}
 public String getComment() {return comment;}
 public LocalDateTime getCreatedAt() {return createdAt;}
}
