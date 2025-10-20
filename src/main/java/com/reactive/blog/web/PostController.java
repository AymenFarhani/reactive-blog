package com.reactive.blog.web;

import com.reactive.blog.dto.PostDto;
import com.reactive.blog.services.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public Flux<PostDto> getAllPosts() {
        return postService.getPosts();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PostDto>> getPostById(@PathVariable Long id) {
        return postService.getPostById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PostDto> createPost(@Valid @RequestBody PostDto postDto) {
        return postService.createPost(postDto);
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<PostDto>> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostDto postDto) {
        return postService.updatePost(id, postDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deletePost(@PathVariable Long id) {
        return postService.deletePost(id);
    }

    @PostMapping("/{id}/comments")
    public Mono<ResponseEntity<PostDto>> addComment(
            @PathVariable Long id,
            @RequestBody String content) {
        return postService.addCommentToPost(id, content)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
