package com.doconnect.controller;


import com.doconnect.dto.AppDtos;
import com.doconnect.entity.BlogComment;
import com.doconnect.entity.BlogPost;
import com.doconnect.service.BlogService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/blog")
public class BlogController {
    private final BlogService blogs;

    public BlogController(BlogService blogs) {
        this.blogs = blogs;
    }

    @GetMapping
    public List<BlogPost> all(@RequestParam(required = false) String category) {
        return blogs.all(category);
    }

    @GetMapping("/{id}")
    public BlogPost get(@PathVariable Long id) {
        return blogs.get(id);
    }

    @PostMapping
    public BlogPost create(@RequestBody AppDtos.BlogRequest request) {
        return blogs.create(request);
    }

    @GetMapping("/{id}/comments")
    public List<BlogComment> comments(@PathVariable Long id) {
        return blogs.comments(id);
    }

    @PostMapping("/{id}/comments")
    public BlogComment comment(@PathVariable Long id, @RequestBody AppDtos.CommentRequest request) {
        return blogs.comment(id, request);
    }
}

