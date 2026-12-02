package com.servicehub.servicehub_api.v1;

import jakarta.persistence.*;
import com.servicehub.servicehub_api.model.Role;
@Entity @Table(name="users")
public class HubUser extends Timestamped {
 @Column(nullable=false,length=100) public String fullName;
 @Column(nullable=false,unique=true,length=255) public String email;
 @Column(nullable=false,length=255) public String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) public Role role;
 @Column(length=20) public String phone;
 @Column(columnDefinition="text") public String bio;
 @Column(length=500) public String avatarUrl;
 @Column(name="is_active",nullable=false) public boolean active=true;
 public String getFullName() {return fullName;}
 public String getEmail() {return email;}
 public String getPasswordHash() {return passwordHash;}
 public Role getRole() {return role;}
 public String getPhone() {return phone;}
 public String getBio() {return bio;}
 public String getAvatarUrl() {return avatarUrl;}
 public boolean isActive() {return active;}
}
