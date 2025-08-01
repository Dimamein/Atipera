package com.atipera.dto;

import java.util.List;

public class RepoResponse {
    private String repositoryName;
    private String ownerLogin;
    private List<BranchResponse> branches;

    public RepoResponse() {}

    public RepoResponse(String repositoryName, String ownerLogin, List<BranchResponse> branches) {
        this.repositoryName = repositoryName;
        this.ownerLogin = ownerLogin;
        this.branches = branches;
    }

    public String getRepositoryName() {
        return repositoryName;
    }

    public String getOwnerLogin() {
        return ownerLogin;
    }

    public List<BranchResponse> getBranches() {
        return branches;
    }
}