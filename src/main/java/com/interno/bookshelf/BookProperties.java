package com.interno.bookshelf;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "book")
public record BookProperties(

        @NotBlank
        String title,

        @NotBlank
        String author,

        @Min(1)
        int year,

        @NotBlank
        String publisher
) {
}
