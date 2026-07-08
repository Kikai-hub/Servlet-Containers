package ru.netology.crud.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.netology.crud.exception.NotFoundException;
import ru.netology.crud.model.Post;
import ru.netology.crud.repository.PostRepository;
import ru.netology.crud.repository.PostRepositoryImpl;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/posts/*")
public class PostServlet extends HttpServlet {
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CHARSET_UTF8 = "UTF-8";

    private final PostRepository repository = new PostRepositoryImpl();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = parseId(req);
        if (id == null && !isRootPath(req)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
            return;
        }

        if (id == null) {
            writeJson(resp, repository.all());
            return;
        }

        Post post = repository.getById(id);
        if (post == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        writeJson(resp, post);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(CHARSET_UTF8);
        Post post = mapper.readValue(req.getReader(), Post.class);

        try {
            Post saved = repository.save(post);
            writeJson(resp, saved);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = parseId(req);
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
            return;
        }

        try {
            repository.removeById(id);
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private boolean isRootPath(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        return pathInfo == null || pathInfo.equals("/");
    }

    private Long parseId(HttpServletRequest req) {
        if (isRootPath(req)) {
            return null;
        }
        try {
            return Long.parseLong(req.getPathInfo().substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void writeJson(HttpServletResponse resp, Object value) throws IOException {
        resp.setContentType(CONTENT_TYPE_JSON);
        resp.setCharacterEncoding(CHARSET_UTF8);
        mapper.writeValue(resp.getWriter(), value);
    }
}
