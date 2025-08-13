package com.blogsite.olofofo.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name="roles")
public class Role {


    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name= "role_id", unique=true, nullable=false, updatable=false)
    private UUID roleId;


    @ToString.Exclude
    @Enumerated(EnumType.STRING)
    @Column(name="role", length=20)
    private AppRole role;

    public Role(AppRole role) {
        this.role = role;
    }

}
