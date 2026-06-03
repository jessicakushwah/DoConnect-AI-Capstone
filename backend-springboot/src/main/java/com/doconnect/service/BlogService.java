package com.doconnect.service;


import com.doconnect.dto.AppDtos;
import com.doconnect.exception.ApiException;
import com.doconnect.entity.BlogComment;
import com.doconnect.entity.BlogPost;
import com.doconnect.repository.BlogCommentRepository;
import com.doconnect.repository.BlogPostRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BlogService {
    private final BlogPostRepository posts;
    private final BlogCommentRepository comments;
    private final CurrentUserService current;
    private final AiService ai;
    private final ModerationService moderation;

    public BlogService(BlogPostRepository posts, BlogCommentRepository comments, CurrentUserService current, AiService ai, ModerationService moderation) {
        this.posts = posts;
        this.comments = comments;
        this.current = current;
        this.ai = ai;
        this.moderation = moderation;
    }

    public List<BlogPost> all(String category) {
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("Everything")) {
            return posts.findByCategoryIgnoreCaseOrderByCreatedAtDesc(category);
        }
        return posts.findAllByOrderByCreatedAtDesc();
    }

    public BlogPost get(Long id) {
        return posts.findById(id).orElseThrow(() -> new ApiException("Blog not found"));
    }

    public BlogPost create(AppDtos.BlogRequest request) {
        BlogPost post = new BlogPost();
        post.setTitle(request.title());
        post.setContent(request.content());
        post.setSummary(request.summary() == null || request.summary().isBlank() ? ai.summarize(request.content()) : request.summary());
        post.setCategory(request.category());
        post.setImageUrl(request.imageUrl());
        post.setAuthor(current.user());
        posts.save(post);
        moderation.scan("BLOG", post.getId(), post.getTitle() + " " + post.getContent());
        return post;
    }

    public BlogComment comment(Long postId, AppDtos.CommentRequest request) {
        BlogPost post = get(postId);
        BlogComment comment = new BlogComment();
        comment.setPost(post);
        comment.setBody(request.body());
        comment.setAuthor(current.user());
        comments.save(comment);
        post.setCommentCount(post.getCommentCount() + 1);
        posts.save(post);
        moderation.scan("BLOG_COMMENT", comment.getId(), request.body());
        return comment;
    }

    public List<BlogComment> comments(Long postId) {
        return comments.findByPostIdOrderByCreatedAtDesc(postId);
    }
}

