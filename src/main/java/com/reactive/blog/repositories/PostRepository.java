package com.reactive.blog.repositories;

import com.reactive.blog.entities.Post;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PostRepository extends ReactiveCrudRepository<Post, Long> {

    @Query("SELECT p.*, c.id as comment_id, c.content, c.creation_date, c.updated_date, c.post_id " +
            "FROM post p LEFT JOIN comment c ON p.id = c.post_id " +
            "WHERE p.id = :id " +
            "ORDER BY c.creation_date ASC")
    Flux<Post> findByIdWithComments(Long id);

    @Query("SELECT * FROM post ORDER BY creation_date DESC")
    Flux<Post> findAllByOrderByCreationDateDesc();

    Mono<Post> findByTitle(String title);
}
