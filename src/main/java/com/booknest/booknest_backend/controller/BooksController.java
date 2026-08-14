package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.dto.BookRequest;
import com.booknest.booknest_backend.entity.Books;
import com.booknest.booknest_backend.service.BooksService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BooksController {

    private final BooksService booksService;

    public BooksController(BooksService booksService) {
        this.booksService = booksService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Books createBook(
            @Valid @RequestBody BookRequest request) {

        return booksService.createBook(request);
    }

    @GetMapping
    public List<Books> getAllBooks() {
        return booksService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Books getBook(
            @PathVariable Long id) {

        return booksService.getBook(id);
    }

    @GetMapping("/search")
    public List<Books> searchBooks(
            @RequestParam String keyword) {

        return booksService.searchBooks(keyword);
    }

    @GetMapping("/category/{category}")
    public List<Books> getBooksByCategory(
            @PathVariable String category) {

        return booksService.getBooksByCategory(category);
    }
}