package com.example.sonnenplatzerl.components;

import com.example.sonnenplatzerl.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

  //explanation: checks if there is a token in the header -> if there is, checks if it is valid

  private final UserDetailsService userDetailsService;
  private final JwtUtil jwtUtil;

  public JwtRequestFilter( UserDetailsService userDetailsService,
                           JwtUtil jwtUtil ) {
    this.userDetailsService = userDetailsService;
    this.jwtUtil = jwtUtil;
  }

  @Override
  protected void doFilterInternal( HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain ) throws ServletException, IOException {

    final String authorizationHeader = request.getHeader( "Authorization" );

    String username = null;
    String jwt = null;

    if ( authorizationHeader != null && authorizationHeader.startsWith( "Bearer " ) ) {
      jwt = authorizationHeader.substring( 7 );
      try {
        username = jwtUtil.extractUsername(jwt);
      } catch (Exception e) {
        // JWT abgelaufen oder ungültig -> einfach ignorieren
        // der Request wird dann von Spring Security selbst geprüft
      }
    }

    if ( username != null && SecurityContextHolder.getContext().getAuthentication() == null ) {

      UserDetails userDetails = this.userDetailsService.loadUserByUsername( username );

      if ( jwtUtil.validateToken( jwt, userDetails ) ) {

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities() );
        SecurityContextHolder.getContext().setAuthentication( usernamePasswordAuthenticationToken );
      }
    }
    filterChain.doFilter( request, response );
  }
}
