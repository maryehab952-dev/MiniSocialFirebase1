
package com.example.minisocialfirebase;

public class Post {

    private String authorName;
    private String content;

    public Post() {
    }

    public Post(String authorName, String content) {
        this.authorName = authorName;
        this.content = content;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getContent() {
        return content;
    }
}

