package com.example.demo.model;

public class SqlSolution {
    private String query;

    public SqlSolution() {}

    public SqlSolution(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}