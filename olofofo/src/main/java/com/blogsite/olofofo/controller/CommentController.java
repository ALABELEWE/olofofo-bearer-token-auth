package com.blogsite.olofofo.controller;


import com.blogsite.olofofo.config.AppConstants;
import com.blogsite.olofofo.payload.CommentDTO;
import com.blogsite.olofofo.payload.CommentResponse;
import com.blogsite.olofofo.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("blog")
public class CommentController {

    @Autowired
    private CommentService commentService;

    //User can create comment
    @PostMapping("/user/{postId}/comment")
    public ResponseEntity<CommentDTO> createComment(@RequestBody CommentDTO commentDTO, @PathVariable UUID postId){
        CommentDTO createCommentDTO = commentService.createComment(commentDTO, postId);
        return new ResponseEntity<>(createCommentDTO,HttpStatus.CREATED);
    }
    //User can get all comments
    @GetMapping("/user/comment")
    public ResponseEntity<CommentResponse> getAllComments(
            @RequestParam(name="pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name="sortBy", defaultValue = AppConstants.SORT_COMMENTS, required = false) String sortBy,
            @RequestParam(name="sortOrder", defaultValue = AppConstants.SORT_DIRECTION, required = false) String sortOrder
    ){
        CommentResponse commentResponse = commentService.getAllComments(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(commentResponse,HttpStatus.OK);
    }
    //Delete Comment
    @DeleteMapping("/user/comment/{commentId}")
    public ResponseEntity<CommentDTO> deleteComment(@PathVariable("commentId") UUID commentId){
        CommentDTO commentDTO = commentService.deleteComment(commentId);
        return new ResponseEntity<>(commentDTO,HttpStatus.OK);
    }

    //Update comment
    @PutMapping("/user/comment/{commentId}")
    public ResponseEntity<CommentDTO> updateComment(@PathVariable("commentId") UUID commentId, @RequestBody CommentDTO commentDTO){
        CommentDTO commentDTO1 = commentService.updateComment(commentId, commentDTO);
        return new ResponseEntity<>(commentDTO1,HttpStatus.OK);
    }



}
