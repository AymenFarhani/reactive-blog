package com.reactive.blog.repositories;

import com.reactive.blog.entities.Comment;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CommentRepository extends ReactiveCrudRepository<Comment, Long> {

    Flux<Comment> findByPostIdOrderByCreationDateAsc(Long postId);

    @Query("DELETE FROM comment WHERE post_id = :postId")
    Mono<Void> deleteByPostId(Long postId);

    Mono<Long> countByPostId(Long postId);
}
