package com.blogsite.olofofo.controller;


import com.blogsite.olofofo.config.AppConstants;
import com.blogsite.olofofo.payload.PostDTO;
import com.blogsite.olofofo.payload.PostResponse;
import com.blogsite.olofofo.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.UUID;

@RestController
@RequestMapping("blog")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/author/{categoryId}/post")
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody PostDTO postDTO, @PathVariable("categoryId") UUID categoryId) {
        PostDTO createPost = postService.createPost(postDTO, categoryId);
        return new ResponseEntity<>(createPost,HttpStatus.CREATED);
    }

    @GetMapping("/user/post")
    public ResponseEntity<PostResponse> getAllPosts(
            @RequestParam(name="pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name="sortBy", defaultValue = AppConstants.SORT_PRODUCT, required = false) String sortBy,
            @RequestParam(name="sortOrder", defaultValue = AppConstants.SORT_DIRECTION, required = false) String sortOrder
    ){

        PostResponse postResponse = postService.getAllPosts(pageNumber,pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(postResponse,HttpStatus.OK);
    }

    @GetMapping("/user/post/{postId}")
    public ResponseEntity<PostDTO> getPost(@PathVariable("postId") UUID postId){
        PostDTO postDTO = postService.getPostById(postId);
        return new ResponseEntity<>(postDTO,HttpStatus.FOUND);
    }

    @GetMapping("/user/post-by-keyword/{keyword}")
    public ResponseEntity<PostResponse> getPost(@PathVariable("keyword") String keyword,
                                                @RequestParam(name="pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
                                                @RequestParam(name="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
                                                @RequestParam(name="sortBy", defaultValue = AppConstants.SORT_PRODUCT, required = false) String sortBy,
                                                @RequestParam(name="sortOrder", defaultValue = AppConstants.SORT_DIRECTION, required = false) String sortOrder){
        PostResponse postResponse = postService.findPostByKeyword(keyword, pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(postResponse,HttpStatus.OK);
    }

    @PutMapping("/author/post/{postId}")
    public ResponseEntity<PostDTO> updatePost(@Valid @PathVariable("postId") UUID postId, @RequestBody  PostDTO postDTO){
        PostDTO updatedPostDTO = postService.updatePost(postId, postDTO);
        return new ResponseEntity<>(updatedPostDTO,HttpStatus.OK);
    }

    @DeleteMapping("/author/post/{postId}")
    public ResponseEntity<PostDTO> deletePost(@PathVariable("postId") UUID postId){
        PostDTO postDTO = postService.deletePost(postId);
        return new ResponseEntity<>(postDTO,HttpStatus.OK);
    }



}
