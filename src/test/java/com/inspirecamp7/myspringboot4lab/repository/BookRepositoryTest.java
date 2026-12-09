package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookDetailRepository bookDetailRepository;

    private Book cleanCode() {

        Book book = Book.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("9780132350884")
                .price(45)
                .publishDate(LocalDate.of(2008, 8, 1))
                .build();

        book.setBookDetail(BookDetail.builder()
                .description("A handbook of agile software craftsmanship")
                .language("English")
                .pageCount(464)
                .publisher("Prentice Hall")
                .coverImageUrl("https://example.com/cleancode.jpg")
                .edition("1st")
                .book(book)
                .build());

        return book;
    }

    @Test
    void createBookWithBookDetail() {

        Book saved = bookRepository.save(cleanCode());

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Clean Code");
        assertThat(saved.getIsbn()).isEqualTo("9780132350884");

        assertThat(saved.getBookDetail().getPublisher())
                .isEqualTo("Prentice Hall");

        assertThat(saved.getBookDetail().getPageCount())
                .isEqualTo(464);
    }

    @Test
    void findBookByIsbn() {

        bookRepository.save(cleanCode());

        assertThat(bookRepository.findByIsbn("9780132350884")
                .orElseThrow().getTitle())
                .isEqualTo("Clean Code");
    }

    @Test
    void findByIdWithBookDetail() {

        Book saved = bookRepository.save(cleanCode());

        assertThat(bookRepository.findByIdWithBookDetail(saved.getId())
                .orElseThrow().getBookDetail().getPublisher())
                .isEqualTo("Prentice Hall");
    }

    @Test
    void findBooksByAuthor() {

        bookRepository.saveAll(List.of(
                cleanCode(),

                Book.builder()
                        .title("Clean Architecture")
                        .author("Robert C. Martin")
                        .isbn("9780134494166")
                        .build(),

                Book.builder()
                        .title("Effective Java")
                        .author("Joshua Bloch")
                        .isbn("9780134685991")
                        .build()
        ));

        assertThat(bookRepository.findByAuthorContainingIgnoreCase("martin"))
                .hasSize(2)
                .extracting(Book::getTitle)
                .containsExactlyInAnyOrder(
                        "Clean Code",
                        "Clean Architecture");
    }

    @Test
    void findBookDetailByBookId() {

        Book saved = bookRepository.save(cleanCode());

        assertThat(bookDetailRepository.findByBookId(saved.getId())
                .orElseThrow().getDescription())
                .contains("agile software craftsmanship");
    }
}