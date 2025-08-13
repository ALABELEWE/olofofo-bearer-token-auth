package com.blogsite.olofofo.service;


import com.blogsite.olofofo.payload.CommentDTO;
import com.blogsite.olofofo.payload.CommentResponse;

import java.util.UUID;


public interface CommentService {
    CommentDTO createComment(CommentDTO commentDTO, UUID postId);

    CommentResponse getAllComments(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CommentDTO deleteComment(UUID commentId);

    CommentDTO updateComment(UUID commentId, CommentDTO commentDTO);
}
