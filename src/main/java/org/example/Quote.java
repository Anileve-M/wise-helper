package org.example;

public class Quote {
    private String text;
    private String author;
    private String[] tags;
    private String contextHint;

    public Quote(String text, String author, String[] tags, String contextHint) {
        this.text = text;
        this.author = author;
        this.tags = tags;
        this.contextHint = contextHint;
    }

    public String getText() {
        return text;
    }

    public String getAuthor() {
        return author;
    }

    public String[] getTags() {
        return tags;
    }

    public String getContextHint() {
        return contextHint;
    }
}