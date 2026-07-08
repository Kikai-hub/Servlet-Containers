package ru.netology.crud.repository;

import ru.netology.crud.model.Post;

import java.util.List;

public interface PostRepository {
    List<Post> all();

    Post getById(long id);

    Post save(Post post);

    void removeById(long id);
}
