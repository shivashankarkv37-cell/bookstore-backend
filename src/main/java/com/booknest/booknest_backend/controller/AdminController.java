package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.dto.BookRequest;
import com.booknest.booknest_backend.entity.Books;
import com.booknest.booknest_backend.service.BooksService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/books")
public class AdminController {

    private final BooksService booksService;

    public AdminController(BooksService booksService) {
        this.booksService = booksService;
    }

    @PostMapping
    public Books createBook(
            @Valid @RequestBody BookRequest request) {

        return booksService.createBook(request);
    }

    @PutMapping("/{id}")
    public Books updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {

        return booksService.updateBook(id, request);
    }

    @DeleteMapping("/{id}")
    public void deactivateBook(
            @PathVariable Long id) {

        booksService.deleteBook(id);
    }
}