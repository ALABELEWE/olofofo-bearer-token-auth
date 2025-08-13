package com.blogsite.olofofo.repository;


import com.blogsite.olofofo.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Category findByDescription(String description);

    //JPA will do the rest
}
