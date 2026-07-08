package ru.netology.crud.controller;

import ru.netology.crud.model.Post;
import ru.netology.crud.service.PostService;

import java.util.List;

public class PostController {
    private final PostService service;

    public PostController(PostService service) {
        this.service = service;
    }

    public List<Post> all() {
        return service.all();
    }

    public Post getById(long id) {
        return service.getById(id);
    }

    public Post save(Post post) {
        return service.save(post);
    }

    public void removeById(long id) {
        service.removeById(id);
    }
}
