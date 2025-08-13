package com.blogsite.olofofo.security;


import com.blogsite.olofofo.model.AppRole;
import com.blogsite.olofofo.model.Role;
import com.blogsite.olofofo.model.User;
import com.blogsite.olofofo.repository.RoleRepository;
import com.blogsite.olofofo.repository.UserRepository;
import com.blogsite.olofofo.security.Jwt.AuthEntryPointJwt;
import com.blogsite.olofofo.security.Jwt.AuthTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.LocalDateTime;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;


    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // --- The Main Security Rules (FilterChain) ---
    // This is the core of your security rules – it's like setting up all the gates and checkpoints.

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF (Cross-Site Request Forgery) protection is disabled here.
                // For APIs that use JWTs, CSRF is often disabled because JWTs
                // are typically sent in headers, not cookies, reducing CSRF risk.
                // However, be aware of the implications.
                .csrf(csrf -> csrf.disable())

                // If an unauthenticated user tries to access a protected resource,
                // our 'unauthorizedHandler' (the bouncer) will step in.
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))

                // This is crucial for JWT! It tells Spring Security: "Don't create or use
                // traditional HTTP sessions." Each request should carry its own JWT token
                // for authentication, making the server "stateless."
                .sessionManagement(Session ->
                        Session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))


                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/blog/admin/**").hasRole("ADMIN")
                                .requestMatchers("/blog/author/**").hasRole("AUTHOR")
                                .requestMatchers("/blog/auth/**").permitAll()  // Anyone can access login/signup (auth) endpoints.
                                .requestMatchers("/h2-console/**").permitAll()  // Allow access to H2 database console (useful for development).
                                .requestMatchers("/swagger-ui/**").permitAll()  //  Allow access to Swagger UI for API documentation.
                                .requestMatchers("/blog/user/**").permitAll()
                                .requestMatchers("/blog/test/**").permitAll()  // Allow access to test endpoints
                                .anyRequest().authenticated());  // ALL OTHER requests need to be authenticated (user must be logged in).

        // Tell Spring to use our custom authentication provider.
        http.authenticationProvider(authenticationProvider());

        // This line is important! It inserts our JWT token checking filter
        // *before* Spring's default username/password filter. This means JWTs
        // are checked first for authentication.
        http.addFilterBefore(authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        // This helps prevent clickjacking attacks, especially important for H2 console.
        http.headers(headers -> headers.frameOptions(
                frameOptions -> frameOptions.sameOrigin()
        ));

        // Build and return our complete security rule set.
        return http.build();
    }


    // This is like saying: "For these specific paths, don't even bother with the security filters."
    // It's often used for static resources or API documentation paths that don't need any security checks.
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web -> web.ignoring().requestMatchers("/v2/api-docs",
                "/configuration/ui",
                "/swagger-resources/**",
                "/configuration/security",
                "/swagger-ui.html",
                "/webjars/**"));
    }


    /**
     * This method is a CommandLineRunner bean, which means it will be executed
     * automatically by Spring Boot once the application context is loaded.
     * Its purpose is to initialize the database with some essential data
     * (e.g., user roles and a few default users) if it doesn't already exist.
     * This is very useful for development and testing environments.
     *
     * It uses constructor-based dependency injection to get instances of:
     * - RoleRepository: To interact with the 'Role' table.
     * - UserRepository: To interact with the 'User' table.
     * - PasswordEncoder: To securely hash passwords before saving them.
     */

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {

            // --- 1. Retrieve or create roles ---
            // This section ensures that the necessary roles (USER, SELLER, ADMIN) exist in the database.
            // It uses findByRole() to check if a role exists.
            // If the role is not found (orElseGet), it creates a new Role object and saves it to the database.
            Role userRole = roleRepository.findByRole(AppRole.ROLE_USER)
                    .orElseGet(() -> {
                        Role newUserRole = new Role(AppRole.ROLE_USER);
                        return roleRepository.save(newUserRole);
                    });

            Role authorRole = roleRepository.findByRole(AppRole.ROLE_AUTHOR)
                    .orElseGet(() -> {
                        Role newSellerRole = new Role(AppRole.ROLE_AUTHOR);
                        return roleRepository.save(newSellerRole);
                    });

            Role adminRole = roleRepository.findByRole(AppRole.ROLE_ADMIN)
                    .orElseGet(() -> {
                        Role newAdminRole = new Role(AppRole.ROLE_ADMIN);
                        return roleRepository.save(newAdminRole);
                    });

            Set<Role> userRoles = Set.of(userRole);
            Set<Role> sellerRoles = Set.of(authorRole);
            Set<Role> adminRoles = Set.of(userRole, authorRole, adminRole);


            // Create users if not already present
            if (!userRepository.existsByUsername("user1")) {
                User user1 = new User("user1", "user1@example.com", passwordEncoder.encode("password1"), "ridwan", "osein", LocalDateTime.now(), LocalDateTime.now(), true);
                userRepository.save(user1);
            }

            if (!userRepository.existsByUsername("author1")) {
                User author1 = new User("author1", "author1@example.com", passwordEncoder.encode("password2"), "motun","akeu",  LocalDateTime.now(), LocalDateTime.now(), true);
                userRepository.save(author1);
            }

            if (!userRepository.existsByUsername("admin")) {
                User admin = new User("admin", "admin@example.com", passwordEncoder.encode("adminPass"), "abdul", "osein", LocalDateTime.now(), LocalDateTime.now(), true);
                userRepository.save(admin);
            }

            // Update roles for existing users
            userRepository.findByUsername("user1").ifPresent(user -> {
                user.setRoles(userRoles);
                userRepository.save(user);
            });

            userRepository.findByUsername("author1").ifPresent(seller -> {
                seller.setRoles(sellerRoles);
                userRepository.save(seller);
            });

            userRepository.findByUsername("admin").ifPresent(admin -> {
                admin.setRoles(adminRoles);
                userRepository.save(admin);
            });
        };
    }


}
