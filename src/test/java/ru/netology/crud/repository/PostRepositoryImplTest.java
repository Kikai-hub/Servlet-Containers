package ru.netology.crud.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.crud.exception.NotFoundException;
import ru.netology.crud.model.Post;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostRepositoryImplTest {
    private PostRepository repository;

    @BeforeEach
    void setUp() {
        repository = new PostRepositoryImpl();
    }

    @Test
    void saveWithZeroIdCreatesNewPostWithGeneratedId() {
        Post saved = repository.save(new Post(0, "hello"));

        assertEquals(1, saved.getId());
        assertEquals("hello", repository.getById(1).getContent());
    }

    @Test
    void saveWithExistingIdUpdatesPost() {
        Post created = repository.save(new Post(0, "hello"));

        Post updated = repository.save(new Post(created.getId(), "updated"));

        assertEquals(created.getId(), updated.getId());
        assertEquals("updated", repository.getById(created.getId()).getContent());
    }

    @Test
    void saveWithUnknownIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> repository.save(new Post(42, "ghost")));
    }

    @Test
    void removeByIdDeletesPost() {
        Post created = repository.save(new Post(0, "hello"));

        repository.removeById(created.getId());

        assertEquals(null, repository.getById(created.getId()));
    }

    @Test
    void removeByUnknownIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> repository.removeById(999));
    }

    @Test
    void allReturnsPostsSortedById() {
        repository.save(new Post(0, "a"));
        repository.save(new Post(0, "b"));
        repository.save(new Post(0, "c"));

        List<Long> ids = repository.all().stream().map(Post::getId).collect(Collectors.toList());

        assertEquals(List.of(1L, 2L, 3L), ids);
    }

    @Test
    void concurrentSavesProduceUniqueSequentialIds() throws InterruptedException {
        int threads = 20;
        int postsPerThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    for (int j = 0; j < postsPerThread; j++) {
                        repository.save(new Post(0, "content"));
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        pool.shutdown();

        List<Post> all = repository.all();
        long uniqueIds = all.stream().map(Post::getId).distinct().count();

        assertEquals(threads * postsPerThread, all.size());
        assertEquals(threads * postsPerThread, uniqueIds);
    }
}
