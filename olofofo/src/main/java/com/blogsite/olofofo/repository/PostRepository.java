package com.blogsite.olofofo.repository;


import com.blogsite.olofofo.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    Page<Post> findByTitleLikeIgnoreCase(Pageable pageable, String title);

    //Spring DataJPA
}
