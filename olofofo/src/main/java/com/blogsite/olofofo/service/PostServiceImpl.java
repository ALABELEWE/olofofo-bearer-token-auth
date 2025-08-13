package com.blogsite.olofofo.service;


import com.blogsite.olofofo.exception.APIException;
import com.blogsite.olofofo.exception.ResourceNotFoundException;
import com.blogsite.olofofo.model.Category;
import com.blogsite.olofofo.model.Post;
import com.blogsite.olofofo.payload.PostDTO;
import com.blogsite.olofofo.payload.PostResponse;
import com.blogsite.olofofo.repository.CategoryRepository;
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

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PostDTO createPost(PostDTO postDTO, UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "CategoryId", categoryId));

        boolean isPostNotPresent = true;

        List<Post> posts = category.getPosts();
        for(Post post : posts ){
            if(post.getTitle().equals(postDTO.getTitle())){
                isPostNotPresent = false;
                break;
            }
        }
        if(isPostNotPresent){
            Post post = modelMapper.map(postDTO,Post.class);
            post.setCategory(category);
            post.setTitle(postDTO.getTitle());
            post.setContent(postDTO.getContent());
            Post savedPost = postRepository.save(post);
            return modelMapper.map(savedPost,PostDTO.class);
        }else {
            throw new APIException("Post already exists");
        }
    }

    @Override
    public PostResponse getAllPosts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Post> page = postRepository.findAll(pageable);
        List<Post> posts = page.getContent();

        List<PostDTO> postDTOs = posts.stream()
                .map(p -> modelMapper.map(p,PostDTO.class))
                .toList();

        if(posts.isEmpty()){
            throw new APIException("No posts found");
        }

        PostResponse postResponse = new PostResponse();
        postResponse.setPosts(postDTOs);
        postResponse.setPageNumber(page.getNumber());
        postResponse.setPageSize(page.getSize());
        postResponse.setTotalPages(page.getTotalPages());
        postResponse.setTotalElements(page.getTotalElements());
        postResponse.setLastPage(page.isLast());

        return postResponse;
    }

    @Override
    public PostDTO getPostById(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "PostId", postId));
        return modelMapper.map(post,PostDTO.class);
    }

    @Override
    public PostResponse findPostByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Post> page = postRepository.findByTitleLikeIgnoreCase(pageable, '%' + keyword + '%');
        List<Post> posts = page.getContent();

        List<PostDTO> postDTOS = posts.stream()
                .map(p -> modelMapper.map(p,PostDTO.class))
                .toList();

        if(posts.isEmpty()){
            throw new APIException("No posts found");
        }

        PostResponse postResponse = new PostResponse();
        postResponse.setPosts(postDTOS);
        postResponse.setPageNumber(page.getNumber());
        postResponse.setPageSize(page.getSize());
        postResponse.setTotalPages(page.getTotalPages());
        postResponse.setTotalElements(page.getTotalElements());
        postResponse.setLastPage(page.isLast());
        return postResponse;
    }

    @Override
    public PostDTO updatePost(UUID postId, PostDTO postDTO) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "PostId", postId));

        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());
        post.setImage(postDTO.getImage());
        Post savedPost = postRepository.save(post);

        return modelMapper.map(savedPost,PostDTO.class);
    }

    @Override
    public PostDTO deletePost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "PostId", postId));
        postRepository.delete(post);
        return modelMapper.map(post,PostDTO.class);
    }
}
