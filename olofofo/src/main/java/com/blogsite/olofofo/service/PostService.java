package com.blogsite.olofofo.service;


import com.blogsite.olofofo.payload.PostDTO;
import com.blogsite.olofofo.payload.PostResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface PostService {
    PostDTO createPost(@Valid PostDTO postDTO, UUID categoryId);

    PostResponse getAllPosts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    PostDTO getPostById(UUID postId);

    PostResponse findPostByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    PostDTO updatePost(UUID postId, PostDTO postDTO);

    PostDTO deletePost(UUID postId);
}
