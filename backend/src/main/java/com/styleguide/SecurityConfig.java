package com.styleguide;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.*;
import org.springframework.jdbc.core.JdbcTemplate;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean UserDetailsService users(JdbcTemplate db){return email -> db.query("SELECT email,password_hash FROM accounts WHERE email=?", (rs,n)->User.withUsername(rs.getString(1)).password(rs.getString(2)).roles("USER").build(),email).stream().findFirst().orElseThrow(()->new UsernameNotFoundException("Unknown account"));}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
 return http.csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
 .authorizeHttpRequests(a->a.requestMatchers("/api/health","/api/csrf","/api/register","/api/login").permitAll().requestMatchers("/api/**").authenticated().anyRequest().permitAll())
 .formLogin(f->f.loginProcessingUrl("/api/login").successHandler((q,r,a)->r.setStatus(204)).failureHandler((q,r,e)->r.setStatus(401)))
 .logout(l->l.logoutUrl("/api/logout").logoutSuccessHandler((q,r,a)->r.setStatus(204))
 .deleteCookies("JSESSIONID"))
 .exceptionHandling(e->e.authenticationEntryPoint((q,r,x)->r.setStatus(401))).build();
 }
}