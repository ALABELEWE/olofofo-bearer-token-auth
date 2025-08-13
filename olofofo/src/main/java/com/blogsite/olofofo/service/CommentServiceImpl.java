package com.blogsite.olofofo.service;


import com.blogsite.olofofo.exception.APIException;
import com.blogsite.olofofo.exception.ResourceNotFoundException;
import com.blogsite.olofofo.model.Comment;
import com.blogsite.olofofo.model.Post;
import com.blogsite.olofofo.payload.CommentDTO;
import com.blogsite.olofofo.payload.CommentResponse;
import com.blogsite.olofofo.repository.CommentRepository;
import com.blogsite.olofofo.repository.PostRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ModelMapper modelMapper;



    @Override
    public CommentDTO createComment(CommentDTO commentDTO, UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "PostId", postId));

        boolean isCommentNotPresent = true;

        List<Comment> comments = post.getComments();
        for (Comment comment : comments) {
            if (comment.getCommentId().equals(commentDTO.getCommentId())) {
                isCommentNotPresent = false;
                break;
            }
        }
        if (isCommentNotPresent) {
            Comment comment = modelMapper.map(commentDTO, Comment.class);
            comment.setPost(post);
            comment.setContent(commentDTO.getContent());
            commentRepository.save(comment);
            return modelMapper.map(comment,CommentDTO.class);
        }else{
            throw new APIException("Comment does not exist");
        }

    }

    @Override
    public CommentResponse getAllComments(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Comment> comments = commentRepository.findAll(pageable);
        List<Comment> commentList = comments.getContent();

        List<CommentDTO> commentDTOS = commentList.stream()
                .map(comment -> modelMapper.map(comment,CommentDTO.class))
                .toList();

        if (commentList.isEmpty()) {
            throw new APIException("Empty Comments for now");
        }

        CommentResponse commentResponse = new CommentResponse();
        commentResponse.setComments(commentDTOS);
        commentResponse.setPageNumber(comments.getNumber());
        commentResponse.setPageSize(comments.getSize());
        commentResponse.setTotalElements(comments.getTotalElements());
        commentResponse.setTotalPages(comments.getTotalPages());
        commentResponse.setLastPage(comments.isLast());

        return commentResponse;
    }

    @Override
    public CommentDTO deleteComment(UUID commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "CommentId", commentId));
        commentRepository.delete(comment);
        return modelMapper.map(comment,CommentDTO.class);
    }

    @Override
    public CommentDTO updateComment(UUID commentId, CommentDTO commentDTO) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "CommentId", commentId));
        comment.setContent(commentDTO.getContent());
        commentRepository.save(comment);
        return modelMapper.map(comment,CommentDTO.class);
    }


}
