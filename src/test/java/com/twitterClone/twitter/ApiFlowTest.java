package com.twitterClone.twitter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void protectedEndpoint_returns401_withoutOrWithInvalidToken() throws Exception {
        mvc.perform(get("/tweet/findAll")).andExpect(status().isUnauthorized());
        mvc.perform(get("/tweet/findAll").header("Authorization", "Bearer not-a-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_rejectsShortPassword() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"shorty\",\"password\":\"1234\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyTheAuthorCanEditOrDeleteATweet() throws Exception {
        String alice = registerAndLogin("alice");
        String bob = registerAndLogin("bob");

        String tweet = mvc.perform(post("/tweet").header("Authorization", alice)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.username").value("alice"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String id = tweet.replaceAll("^\\{\"id\":(\\d+).*", "$1");

        mvc.perform(put("/tweet/" + id).header("Authorization", bob)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"hacked\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/tweet/" + id).header("Authorization", bob))
                .andExpect(status().isBadRequest());

        // Liking twice counts once
        mvc.perform(post("/like").param("tweetId", id).header("Authorization", bob)).andExpect(status().isOk());
        mvc.perform(post("/like").param("tweetId", id).header("Authorization", bob)).andExpect(status().isOk());
        mvc.perform(get("/like/count").param("tweetId", id).header("Authorization", bob))
                .andExpect(content().string("1"));
    }

    private String registerAndLogin(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"password-123\"}";
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        String response = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + response.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }
}
