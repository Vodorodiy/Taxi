package org.example.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashSet;
import java.util.Set;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Value("${app.admin-email}")
    private String adminEmail;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                       // .requestMatchers("/taxi/call", "/taxi/save", "/taxi/all").permitAll()
                        //.requestMatchers().authenticated()
                      //  .requestMatchers("/taxi/history").hasRole("ADMIN")
                     //   .anyRequest().authenticated()
                        //)

                //.oauth2Login(withDefaults())
               // .logout(logout -> logout
               // .logoutSuccessUrl("/")
              //  .permitAll());
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
    @Bean
    public GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return (authorities) -> {
            Set<GrantedAuthority> mappedAuthorities = new HashSet<>();

            authorities.forEach(authority -> {
                mappedAuthorities.add(authority);

                if (authority instanceof OAuth2UserAuthority oauth2UserAuthority) {
                    String email = (String) oauth2UserAuthority.getAttributes().get("email");
                    if (adminEmail.equals(email)) {
                        mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    } else {
                        mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    }
                }
            });
            return mappedAuthorities;
        };
    }
}
