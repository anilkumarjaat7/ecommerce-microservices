package com.p1.userservice.entity;
import jakarta.persistence.*;
import jakarta.persistence.Column;
@Entity
@Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true) private String email;
    private String fullName;
    private String phone;
    @Column(length=1000) private String address;
 public User() {} public User(String email,String fullName,String phone,String address){this.email=email;this.fullName=fullName;this.phone=phone;this.address=address;}
 public Long getId(){return id;}
 public String getEmail(){return email;} public void setEmail(String value){this.email=value;}
 public String getFullName(){return fullName;} public void setFullName(String value){this.fullName=value;}
 public String getPhone(){return phone;} public void setPhone(String value){this.phone=value;}
 public String getAddress(){return address;} public void setAddress(String value){this.address=value;}
}
