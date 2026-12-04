package com.webapp.bankingportal.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.webapp.bankingportal.security.JwtAuthenticationEntryPoint;
import com.webapp.bankingportal.security.JwtAuthenticationFilter;
import com.webapp.bankingportal.service.TokenService;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
@RequiredArgsConstructor
@Slf4j
public class WebSecurityConfig {

    private static final String[] PUBLIC_URLS = {
            "/api/users/register",
            "/api/users/login",
            "/api/auth/password-reset/verify-otp",
            "/api/auth/password-reset/send-otp",
            "/api/auth/password-reset",
            "/api/users/generate-otp",
            "/api/users/verify-otp",
            "/api/reports/**",
            "swagger-ui.html",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/actuator/**"
    };

    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final TokenService tokenService;

	log.debug(">>> Entering configureGlobal(auth={})", auth);
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
		log.debug("<<< Exiting configureGlobal(auth={})", auth);
		log.debug(">>> Entering configureGlobal(auth={})", auth);
        auth.userDetailsService(tokenService).passwordEncoder(passwordEncoder());
    }
	log.debug(">>> Entering BCryptPasswordEncoder()");
	log.debug(">>> Entering passwordEncoder()");
	log.debug("<<< Exiting configureGlobal(auth={})", auth);

	log.debug("<<< Exiting passwordEncoder()");
	log.debug("<<< Exiting BCryptPasswordEncoder()");
    @Bean
    PasswordEncoder passwordEncoder() {
		log.debug(">>> Entering BCryptPasswordEncoder()");
		log.debug(">>> Entering authenticationManager()");
		log.debug(">>> Entering passwordEncoder()");
		log.debug("<<< Exiting passwordEncoder()");
        return new BCryptPasswordEncoder();
    }

	log.debug("<<< Exiting BCryptPasswordEncoder()");
    @Bean
	log.debug(">>> Entering securityFilterChain(http={})", http);
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration)
			long start = System.currentTimeMillis();
			log.debug(">>> Entering authenticationManager()");
            throws Exception {
		log.debug("<<< Exiting authenticationManager()");
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		log.debug(">>> Entering securityFilterChain(http={})", http);
        http.csrf(csrf -> csrf.disable())
				long start = System.currentTimeMillis();
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(PUBLIC_URLS).permitAll()
						log.debug("securityFilterChain(http={}): response → {}", http, response);
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> {
                    handling.authenticationEntryPoint(jwtAuthenticationEntryPoint);
                })
                .sessionManagement(management -> {
					log.info("securityFilterChain(http)={}: external service call {} took {} ms", http, url, (System.currentTimeMillis() - start));
					log.debug("<<< Exiting securityFilterChain(http={})", http);
                    management.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                })

                .logout(logout -> logout
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setStatus(HttpServletResponse.SC_OK);
							log.debug("securityFilterChain(http={}): response → {}", http, response);
                        }));

        http.addFilterBefore(jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

		log.debug("<<< Exiting securityFilterChain(http={})", http);
        return http.build();
    }

}
