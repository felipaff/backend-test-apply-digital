package com.example.hnjava.article.controller;

import com.example.hnjava.article.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ArticleController.class)
@AutoConfigureMockMvc(addFilters = false)
class ArticleControllerDeleteTest {

    @Autowired private MockMvc mvc;
    @MockBean private ArticleService service;

    @Test
    void delete_returns_204_and_calls_service() throws Exception {
        String hnId = "abc123";
        mvc.perform(delete("/api/articles/{hnId}", hnId))
                .andExpect(status().isNoContent());
        verify(service).deleteByHnObjectId(hnId);
    }
}
