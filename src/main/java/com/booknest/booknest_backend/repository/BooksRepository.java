package com.booknest.booknest_backend.repository;

import com.booknest.booknest_backend.entity.Books;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface BooksRepository extends JpaRepository<Books, Long> {

    List<Books> findByCategoryIgnoreCase(String category);

    List<Books> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title,
            String author
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Books> findWithLockById(Long id);
}