package com.blogsite.olofofo.security.services;


import com.blogsite.olofofo.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * This class is a custom implementation of the UserDetails interface provided by Spring Security.
 * UserDetails is a core interface that represents the principal (the user) in the application.
 * Spring Security uses the information from this class for authentication and authorization checks.
 *
 * It holds essential user data like ID, username, email, password, and authorities (roles).
 * The `@Data` and `@NoArgsConstructor` annotations are from Lombok, which automatically
 * generates boilerplate code like getters, setters, constructors, and a no-argument constructor.
 */

@Data
@NoArgsConstructor
public class UserDetailImpl implements UserDetails {

    // A constant for serializing the object, required for the Serializable interface which UserDetails extends.
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String username;
    private String email;


    /**
     * The user's password.
     * The `@JsonIgnore` annotation ensures that the password field is not
     * included in any JSON serialization, which is crucial for security.
     * This prevents the password from being exposed in API responses.
     */
    @JsonIgnore
    private String password;
    // The collection of authorities (roles) granted to the user.
    private Collection<? extends GrantedAuthority> authorities;


    /**
     * A constructor to create a UserDetailImpl object.
     * This is used by the UserDetailsServiceImpl to build the user object
     * after fetching user data from the database.
     *
     * @param id The user's unique ID.
     * @param username The user's username.
     * @param email The user's email.
     * @param password The user's hashed password.
     * @param authorities The user's roles/authorities.
     */

    public UserDetailImpl(UUID id, String username, String email, String password, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }


    public static UserDetailImpl build(User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getRole().name()))
                .collect(Collectors.toList());

        return new UserDetailImpl(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Custom equals method to compare two UserDetailImpl objects based on all their fields.
     * This is useful for Spring Security's internal checks and for comparing user objects.
     * It ensures that two objects are considered equal only if all their fields match.
     *
     * @param o The object to compare with.
     * @return `true` if the objects are equal, `false` otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailImpl that = (UserDetailImpl) o;
        return Objects.equals(id, that.id) && Objects.equals(username, that.username) && Objects.equals(email, that.email) && Objects.equals(password, that.password) && Objects.equals(authorities, that.authorities);
    }

}
