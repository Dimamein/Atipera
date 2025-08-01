package com.atipera;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "github.api.base-url=http://localhost:${mock.server.port}"
})
public class IntegrationTest {

    private static MockWebServer mockWebServer;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeAll
    static void setup() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        System.setProperty("mock.server.port", String.valueOf(mockWebServer.getPort()));
    }

    @AfterAll
    static void teardown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testListReposHappyPath() {
        // 1) Repos
        mockWebServer.enqueue(new MockResponse()
                .setBody("[{'name':'repo1','fork':false,'owner':{'login':'alice'}}]".replace('\'','\"'))
                .addHeader("Content-Type","application/json"));
        // 2) Branches
        mockWebServer.enqueue(new MockResponse()
                .setBody("[{'name':'main','commit':{'sha':'abc123'}}]".replace('\'','\"'))
                .addHeader("Content-Type","application/json"));

        String url = "http://localhost:" + port + "/users/alice/repos";
        List<?> response = restTemplate.getForObject(url, List.class);

        assertThat(response).isNotEmpty();
        @SuppressWarnings("unchecked")
        var repo = (java.util.Map<String,Object>)response.get(0);
        assertThat(repo.get("repositoryName")).isEqualTo("repo1");
        assertThat(repo.get("ownerLogin")).isEqualTo("alice");

        @SuppressWarnings("unchecked")
        var branches = (java.util.List<java.util.Map<String,String>>)repo.get("branches");
        assertThat(branches).hasSize(1);
        assertThat(branches.get(0).get("name")).isEqualTo("main");
        assertThat(branches.get(0).get("lastCommitSha")).isEqualTo("abc123");
    }
}
