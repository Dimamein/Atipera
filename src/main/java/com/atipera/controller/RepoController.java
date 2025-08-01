package com.atipera.controller;

import com.atipera.dto.RepoResponse;
import com.atipera.service.GithubService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class RepoController {
    private final GithubService githubService;

    public RepoController(GithubService githubService) {
        this.githubService = githubService;
    }

    @GetMapping(value = "/{username}/repos", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<RepoResponse> listRepos(@PathVariable String username) {
        return githubService.getRepos(username);
    }
}
