package com.interno.bookshelf.book;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class BookController {

    @GetMapping("/api/books")
    public Map<String, String> findAll() {
        return Map.of(
                "title", "Effective Java",
                "author", "Joshua Bloch"
        );
    }

    @PostMapping("/api/books")
    public Book createBook(@Valid @RequestBody Book book) {
        return book;
    }

}
