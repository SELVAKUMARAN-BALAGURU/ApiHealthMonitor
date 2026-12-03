package com.apisentinel.dto.incident;

import jakarta.validation.constraints.NotBlank;

public class CreateCommentRequest {
    @NotBlank(message = "Comment text cannot be blank")
    private String comment;

    public CreateCommentRequest() {}
    public CreateCommentRequest(String comment) { this.comment = comment; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
