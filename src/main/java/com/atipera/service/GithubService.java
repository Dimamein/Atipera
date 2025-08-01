package com.atipera.service;

import com.atipera.dto.BranchResponse;
import com.atipera.dto.RepoResponse;
import com.atipera.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GithubService {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public GithubService(RestTemplate restTemplate,
                         @Value("${github.api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<RepoResponse> getRepos(String username) {
        try {
            // Fetch repos
            String reposUrl = String.format("%s/users/%s/repos", baseUrl, username);
            GithubRepo[] repos = restTemplate.getForObject(reposUrl, GithubRepo[].class);

            return Arrays.stream(repos)
                    .filter(repo -> !repo.fork())
                    .map(repo -> {
                        String branchesUrl = String.format("%s/repos/%s/%s/branches",
                                baseUrl, repo.owner().login(), repo.name());
                        GithubBranch[] branches = restTemplate.getForObject(branchesUrl, GithubBranch[].class);
                        List<BranchResponse> branchResponses = Arrays.stream(branches)
                                .map(b -> new BranchResponse(b.name(), b.commit().sha()))
                                .collect(Collectors.toList());
                        return new RepoResponse(repo.name(), repo.owner().login(), branchResponses);
                    })
                    .collect(Collectors.toList());
        } catch (HttpClientErrorException e) {
            // propagate 404 from GitHub API as user not found
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new UserNotFoundException("User " + username + " not found");
            }
            throw e;
        }
    }

    // Internal DTOs to map GitHub API
    private static record GithubRepo(String name, Owner owner, boolean fork) {}
    private static record Owner(String login) {}
    private static record GithubBranch(String name, Commit commit) {}
    private static record Commit(String sha) {}
}
