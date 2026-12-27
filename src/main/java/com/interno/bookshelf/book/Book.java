package com.interno.bookshelf.book;

import jakarta.validation.constraints.NotBlank;

public record Book(

        @NotBlank
        String title,

        @NotBlank
        String author
) {
}
