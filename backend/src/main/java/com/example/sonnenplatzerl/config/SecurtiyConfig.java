package com.example.sonnenplatzerl.config;


import com.example.sonnenplatzerl.components.JwtRequestFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurtiyConfig {

  //explanation: which URLs are allowed what kind of clearance do they have

  private final JwtRequestFilter jwtRequestFilter;
  private final UserDetailsService detailsService;

  public SecurtiyConfig(JwtRequestFilter jwtRequestFilter, UserDetailsService detailsService) {
    this.jwtRequestFilter = jwtRequestFilter;
    this.detailsService = detailsService;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http ) throws Exception {
    return http.csrf( csrf -> csrf.disable() )
            //TODO delete header, will only allow h2 this way, change before final upload
            .headers(headers -> headers
                    .frameOptions(frame -> frame.sameOrigin())  // iframes von gleicher Origin erlauben
            )
            //which urls are allowed -> and with what clearance
            .authorizeHttpRequests( auth -> auth
                    .requestMatchers( "/api/auth/login", "/api/auth/register", "/api/locale", "/api/locale/outlines", "/api/locale/category", "/api/locale/search" ).permitAll()
                    .requestMatchers("/h2/**").permitAll()
                    .requestMatchers("/lieblingsLokale", "/updateLieblingsLokale").hasAuthority("USER")//TODO: Pauline, ändern auf ROLE_USER?
                    .requestMatchers( "/admin" ).hasAuthority( "ADMIN" )  //TODO: Pauline, ändern auf ROLE_ADMIN?
                    .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN") //for checking submitted outlines
                    .anyRequest().authenticated() )
            .sessionManagement( s -> s.sessionCreationPolicy( SessionCreationPolicy.STATELESS ) )
            .addFilterBefore( jwtRequestFilter, UsernamePasswordAuthenticationFilter.class )
            .build();
  }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
      DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(detailsService);
      daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
      return daoAuthenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
      return configuration.getAuthenticationManager();
    }





}
