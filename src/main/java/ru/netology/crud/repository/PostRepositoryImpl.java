package ru.netology.crud.repository;

import org.springframework.stereotype.Repository;
import ru.netology.crud.exception.NotFoundException;
import ru.netology.crud.model.Post;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepositoryImpl implements PostRepository {
    private final Map<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    @Override
    public List<Post> all() {
        List<Post> result = new ArrayList<>(posts.values());
        result.sort(Comparator.comparingLong(Post::getId));
        return result;
    }

    @Override
    public Post getById(long id) {
        return posts.get(id);
    }

    @Override
    public Post save(Post post) {
        if (post.getId() == 0) {
            long id = idCounter.incrementAndGet();
            post.setId(id);
            posts.put(id, post);
            return post;
        }

        Post updated = posts.computeIfPresent(post.getId(), (id, existing) -> post);
        if (updated == null) {
            throw new NotFoundException("Post with id " + post.getId() + " not found");
        }
        return updated;
    }

    @Override
    public void removeById(long id) {
        Post removed = posts.remove(id);
        if (removed == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
    }
}
