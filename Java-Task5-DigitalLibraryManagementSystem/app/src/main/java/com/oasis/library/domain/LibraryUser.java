package com.oasis.library.domain;
import jakarta.persistence.*;import java.time.LocalDateTime;
@Entity @Table(name="library_users") public class LibraryUser{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String username;@Column(nullable=false) private String fullName;@Column(nullable=false) private String password;@Column(nullable=false) private String role="MEMBER";@Column(nullable=false) private boolean enabled=true;private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;}public String getUsername(){return username;}public void setUsername(String v){username=v;}public String getFullName(){return fullName;}public void setFullName(String v){fullName=v;}public String getPassword(){return password;}public void setPassword(String v){password=v;}public String getRole(){return role;}public void setRole(String v){role=v;}public boolean isEnabled(){return enabled;}public void setEnabled(boolean v){enabled=v;}public LocalDateTime getCreatedAt(){return createdAt;}
}