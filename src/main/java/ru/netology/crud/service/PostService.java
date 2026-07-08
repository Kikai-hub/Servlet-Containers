package ru.netology.crud.service;

import ru.netology.crud.exception.NotFoundException;
import ru.netology.crud.model.Post;
import ru.netology.crud.repository.PostRepository;

import java.util.List;

public class PostService {
    private final PostRepository repository;

    public PostService(PostRepository repository) {
        this.repository = repository;
    }

    public List<Post> all() {
        return repository.all();
    }

    public Post getById(long id) {
        Post post = repository.getById(id);
        if (post == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
        return post;
    }

    public Post save(Post post) {
        return repository.save(post);
    }

    public void removeById(long id) {
        repository.removeById(id);
    }
}
