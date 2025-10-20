package com.reactive.blog.services;

import com.reactive.blog.dto.CommentDto;
import com.reactive.blog.dto.PostDto;
import com.reactive.blog.entities.Comment;
import com.reactive.blog.entities.Post;
import com.reactive.blog.repositories.CommentRepository;
import com.reactive.blog.repositories.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }


    public Flux<PostDto> getPosts() {
        return postRepository.findAllByOrderByCreationDateDesc()
                .flatMap(this::mapToPostDtoWithComments);
    }

    public Mono<PostDto> getPostById(Long id) {
        return postRepository.findById(id)
                .flatMap(this::mapToPostDtoWithComments);
    }

    @Transactional
    public Mono<PostDto> createPost(PostDto postDto) {
        Post post = new Post(postDto.title(), postDto.content());
        return postRepository.save(post)
                .flatMap(this::mapToPostDto);
    }

    @Transactional
    public Mono<PostDto> updatePost(Long id, PostDto postDto) {
        return postRepository.findById(id)
                .flatMap(existingPost -> {
                    existingPost.setTitle(postDto.title());
                    existingPost.setContent(postDto.content());
                    existingPost.setUpdatedDate(LocalDateTime.now());
                    return postRepository.save(existingPost);
                })
                .flatMap(this::mapToPostDtoWithComments);
    }

    @Transactional
    public Mono<Void> deletePost(Long id) {
        return commentRepository.deleteByPostId(id)
                .then(postRepository.deleteById(id));
    }

    @Transactional
    public Mono<PostDto> addCommentToPost(Long postId, String content) {
        return postRepository.findById(postId)
                .flatMap(post -> {
                    Comment comment = new Comment(content, postId);
                    return commentRepository.save(comment)
                            .thenReturn(post);
                })
                .flatMap(this::mapToPostDtoWithComments);
    }

    private Mono<PostDto> mapToPostDtoWithComments(Post post) {
        return commentRepository.findByPostIdOrderByCreationDateAsc(post.getId())
                .collectList()
                .flatMap(comments -> {
                    post.setComments(comments);
                    return mapToPostDto(post);
                });
    }

    private Mono<PostDto> mapToPostDto(Post post) {
        return Mono.just(new PostDto(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreationDate(),
                post.getUpdatedDate(),
                post.getComments().stream()
                        .map(comment -> new CommentDto(
                                comment.getId(),
                                comment.getContent(),
                                comment.getCreationDate(),
                                comment.getUpdatedDate(),
                                comment.getPostId()
                        ))
                        .toList()
        ));
    }
}
