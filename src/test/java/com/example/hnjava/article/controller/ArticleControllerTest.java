package com.example.hnjava.article.controller;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web layer test for ArticleController.
 * Security filters disabled to focus on controller behavior.
 */
@WebMvcTest(controllers = ArticleController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ArticleControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ArticleService service;

    @Test
    void list_should_return_page_of_size_5() throws Exception {
        List<Article> five = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            five.add(new Article("hn-"+i, "t"+i, "u"+i, "a"+i, Instant.now(), Set.of("tag")));
        }
        Page<Article> page = new PageImpl<>(five, PageRequest.of(0, 5, Sort.by("createdAt").descending()), 10);

        Mockito.when(service.findArticles(any(), any(), anySet(), any(), any(Pageable.class)))
                .thenReturn(page);

        mvc.perform(get("/api/articles")
                        .param("author", "pg")
                        .param("title", "java")
                        .param("_tags", "story,show_hn")
                        .param("month", "September")
                        .param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(0));
    }
}
