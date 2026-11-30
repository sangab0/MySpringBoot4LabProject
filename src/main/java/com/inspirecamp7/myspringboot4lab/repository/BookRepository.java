package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // ISBN으로 도서 한 권 조회
    Optional<Book> findByIsbn(String isbn);

    // 저자가 일치하는 도서 목록 조회
    List<Book> findByAuthor(String author);
}