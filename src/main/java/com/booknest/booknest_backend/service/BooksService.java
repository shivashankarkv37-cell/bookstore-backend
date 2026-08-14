package com.booknest.booknest_backend.service;

import com.booknest.booknest_backend.dto.BookRequest;
import com.booknest.booknest_backend.entity.Books;
import com.booknest.booknest_backend.exception.ResourceNotFoundException;
import com.booknest.booknest_backend.repository.BooksRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BooksService {

    private final BooksRepository booksRepository;

    public BooksService(BooksRepository booksRepository) {
        this.booksRepository = booksRepository;
    }

    public List<Books> getAllBooks() {
        return booksRepository.findAll();
    }

    public Books getBook(Long id) {

        return booksRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found"
                        ));
    }

    public List<Books> searchBooks(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllBooks();
        }

        return booksRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                        keyword,
                        keyword
                );
    }

    public List<Books> getBooksByCategory(
            String category) {

        return booksRepository
                .findByCategoryIgnoreCase(category);
    }

    @Transactional
    public Books createBook(BookRequest request) {

        validatePrice(request.price());
        validateStock(request.stock());

        Books book = new Books();

        mapRequest(book, request);

        return booksRepository.save(book);
    }

    @Transactional
    public Books updateBook(
            Long id,
            BookRequest request) {

        Books book = getBook(id);

        validatePrice(request.price());
        validateStock(request.stock());

        mapRequest(book, request);

        return booksRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {

        Books book = getBook(id);

        /*
         * A production bookstore should not remove a book
         * from historical orders. Since our schema does not
         * contain an "active" column, we make the book
         * unavailable instead.
         */
        book.setStock(0);

        booksRepository.save(book);
    }

    private void mapRequest(
            Books book,
            BookRequest request) {

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setCategory(request.category());
        book.setPrice(request.price());
        book.setOriginalPrice(request.originalPrice());
        book.setDescription(request.description());
        book.setImageUrl(request.imageUrl());
        book.setStock(request.stock());

        book.setFeatured(
                Boolean.TRUE.equals(request.featured())
        );

        book.setBestseller(
                Boolean.TRUE.equals(request.bestseller())
        );

        book.setNewest(
                Boolean.TRUE.equals(request.newest())
        );
    }

    private void validatePrice(BigDecimal price) {

        if (price == null
                || price.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Price cannot be negative"
            );
        }
    }

    private void validateStock(Integer stock) {

        if (stock == null || stock < 0) {

            throw new IllegalArgumentException(
                    "Stock cannot be negative"
            );
        }
    }
}