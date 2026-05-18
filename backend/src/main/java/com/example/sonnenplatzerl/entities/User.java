package com.example.sonnenplatzerl.entities;

import com.example.sonnenplatzerl.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "app_user")
@NoArgsConstructor
@Getter
@Setter
public class User implements UserDetails {

  @Id
  @GeneratedValue()
  private int userId;

  @Column(unique = true)
  private String username;

  @Column(unique = true)
  private String email;

  @Column(length = 60) //BCrypt always stores a String of a length 60
  private String password;

  private Role role = Role.USER; //always when a new registration happens
  private boolean isExpired = true;
  private boolean isEnabled = true;
  private boolean isNotLocked = true;

  @Override
  public String getUsername() { return username; }

  @Override
  public String getPassword() { return password; }

  @Override
  public Collection<?extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name())); //spring has a prefix where it look for ROLE_ADMIN when you use the method hasRole.
  }

  @Override
  public boolean isAccountNonExpired() { return isExpired; }

  @Override
  public boolean isAccountNonLocked() { return isNotLocked; }

  @Override
  public boolean isEnabled() { return isEnabled; }

  @Override
  public boolean isCredentialsNonExpired() { return true; }

  @OneToMany(mappedBy = "user")
  private List<PersonalPin> personalPins;

  @ManyToMany
  @JoinTable(name = "fav_locale",
          joinColumns = @JoinColumn(name = "user_id"),
          inverseJoinColumns = @JoinColumn(name = "locale_id"))
  private List<Locale> favLocales;

  public User(String username, String email, String password, Role role, boolean isExpired, boolean isEnabled, boolean isNotLocked){
    this.username = username;
    this.email = email;
    this.password = password;
    this.role = role;
    this.isExpired = isExpired;
    this.isEnabled = isEnabled;
    this.isNotLocked = isNotLocked;
  }


  public User(String username, String email, String password){
    this.username = username;
    this.email = email;
    this.password = password;
  }
}







