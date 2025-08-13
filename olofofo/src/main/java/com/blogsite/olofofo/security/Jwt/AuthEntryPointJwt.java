package com.blogsite.olofofo.security.Jwt;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * This class handles unauthorized requests in a Spring Security application.
 * It implements the AuthenticationEntryPoint interface, which is a key component
 * in the security filter chain. Its 'commence' method is triggered whenever an
 * unauthenticated user tries to access a protected resource.
 *
 * Instead of redirecting to a login page (the default behavior for a web app),
 * this entry point is designed for REST APIs. It returns a JSON response with
 * a 401 Unauthorized status code, which is what a client application (like a
 * mobile app or a Single Page Application) would expect.
 */

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    /**
     * This method is invoked when an unauthenticated user attempts to access a protected endpoint.
     * It's where you define the custom response for an authentication failure.
     *
     * @param request The HttpServletRequest that caused the authentication failure.
     * @param response The HttpServletResponse to which the error response will be written.
     * @param authException The AuthenticationException that was thrown (e.g., due to a missing or invalid JWT).
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {


        logger.debug("Authentication required: {}", authException.getMessage());
        // Set the response content type to JSON to inform the client what to expect.
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Set the HTTP status code to 401 Unauthorized. This is the correct status
        // for an unauthenticated request to a protected resource.
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // Create a custom JSON response body to provide more details to the client.
        final Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("message", authException.getMessage());
        body.put("path", request.getServletPath());

        // Use ObjectMapper from Jackson to convert the map to a JSON string.
        final ObjectMapper mapper = new ObjectMapper();
        // Write the JSON body directly to the servlet's output stream.
        // This sends the structured error response back to the client.
        mapper.writeValue(response.getOutputStream(), body);

    }
}
