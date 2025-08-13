package com.blogsite.olofofo.security.Jwt;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * This class is a custom filter that intercepts all incoming HTTP requests to validate a JWT token.
 * It extends OncePerRequestFilter to ensure that the filter is executed only once per request.
 * The primary purpose is to authenticate the user for each request without needing a session.
 */
@Component
public class AuthTokenFilter extends OncePerRequestFilter {


    // Injecting the utility class for JWT operations (creating, validating, parsing).
    @Autowired
    private JwtUtils jwtUtils;

    // Injecting the service that loads user details from a data source
    @Autowired
    private UserDetailsService userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    /**
     * This is the main method of the filter, called for every incoming request.
     * It contains the core logic for JWT authentication.
     * @param request The incoming HTTP request.
     * @param response The HTTP response.
     * @param filterChain The chain of filters to be executed.
     * @throws IOException
     * @throws ServletException
     */
    public void doFilterInternal(HttpServletRequest request,
                                 HttpServletResponse response,
                                 FilterChain filterChain) throws IOException, ServletException {

        logger.debug("AuthTokenFilter called for URI {}", request.getRequestURI());


        try{
            // 1. Get the JWT token from the Authorization header of the request.
            String jwt = parseJwt(request);

            // 2. Validate the token and check if it's not null.
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                // 3. Extract the username from the validated JWT token.
                String username = jwtUtils.getUsernameFromJWTToken(jwt);
                // 4. Load the user's details (username, roles, etc.) from the database using the username.
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 5. Create an Authentication object. This object represents the authenticated user.
                // The parameters are:
                // - userDetails: The principal (the user details).
                // - null: Credentials (not needed for JWT after validation, as the token itself is the credential).
                // - userDetails.getAuthorities(): The user's roles/authorities.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // 6. Set the authentication details from the request (e.g., source IP address, session ID).
                // This adds more context to the authentication object.
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 7. Store the Authentication object in the SecurityContextHolder.
                // This is the most crucial step. Spring Security uses this context to determine if a user
                // is authenticated and what their permissions are for subsequent requests.
                // It makes the user's security context available throughout the application for the current thread.
                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("Roles from JWT: {}", authentication.getAuthorities());

            }
        }catch (Exception e){
            logger.debug("Can not set user authentication: {}", e);
        }
        filterChain.doFilter(request, response);

    }

    /**
     * Helper method to extract the JWT token from the HTTP request.
     * This is a simple delegation to a JwtUtils method.
     * @param request The incoming HTTP request.
     * @return The JWT string, or null if not found or invalid.
     */
    private String parseJwt(HttpServletRequest request) {
        String jwt = jwtUtils.getJwtFromHeader(request);
        logger.debug("AuthTokenFilter.java: {}", jwt);
        return jwt;
    }


}
