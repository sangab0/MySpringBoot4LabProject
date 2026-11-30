package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        Book firstBook = new Book();
        firstBook.setTitle("스프링 부트 입문");
        firstBook.setAuthor("홍길동");
        firstBook.setIsbn("9788956746425");
        firstBook.setPrice(30000);
        firstBook.setPublishDate(LocalDate.of(2025, 5, 7));

        Book secondBook = new Book();
        secondBook.setTitle("JPA 프로그래밍");
        secondBook.setAuthor("박둘리");
        secondBook.setIsbn("9788956746432");
        secondBook.setPrice(35000);
        secondBook.setPublishDate(LocalDate.of(2025, 4, 30));

        bookRepository.saveAllAndFlush(List.of(firstBook, secondBook));
        entityManager.clear();
    }

    // 1. 도서 등록 테스트
    @Test
    void testCreateBook() {
        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSize(2);
        assertThat(books)
                .extracting(Book::getId)
                .doesNotContainNull();

        Book book = bookRepository.findByIsbn("9788956746425")
                .orElseThrow();

        assertThat(book.getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(book.getAuthor()).isEqualTo("홍길동");
        assertThat(book.getPrice()).isEqualTo(30000);
        assertThat(book.getPublishDate())
                .isEqualTo(LocalDate.of(2025, 5, 7));
    }

    // 2. ISBN으로 도서 조회 테스트
    @Test
    void testFindByIsbn() {
        Book book = bookRepository.findByIsbn("9788956746432")
                .orElseThrow();

        assertThat(book.getIsbn()).isEqualTo("9788956746432");
        assertThat(book.getTitle()).isEqualTo("JPA 프로그래밍");
        assertThat(book.getAuthor()).isEqualTo("박둘리");
        assertThat(book.getPrice()).isEqualTo(35000);
        assertThat(book.getPublishDate())
                .isEqualTo(LocalDate.of(2025, 4, 30));
    }

    // 3. 저자명으로 도서 목록 조회 테스트
    @Test
    void testFindByAuthor() {
        // 같은 저자의 도서를 추가해 목록 조회를 검증한다.
        Book anotherBook = new Book();
        anotherBook.setTitle("스프링 부트 활용");
        anotherBook.setAuthor("홍길동");
        anotherBook.setIsbn("9788956746449");
        anotherBook.setPrice(40000);
        anotherBook.setPublishDate(LocalDate.of(2025, 6, 1));

        bookRepository.saveAndFlush(anotherBook);
        entityManager.clear();

        List<Book> books = bookRepository.findByAuthor("홍길동");

        assertThat(books).hasSize(2);
        assertThat(books)
                .extracting(Book::getAuthor)
                .containsOnly("홍길동");
        assertThat(books)
                .extracting(Book::getTitle)
                .containsExactlyInAnyOrder(
                        "스프링 부트 입문",
                        "스프링 부트 활용"
                );
    }

    // 4. 도서 정보 수정 테스트
    @Test
    void testUpdateBook() {
        Book book = bookRepository.findByIsbn("9788956746425")
                .orElseThrow();

        Long id = book.getId();

        book.setTitle("스프링 부트 입문 개정판");
        book.setPrice(32000);

        // 변경 감지로 수정 내용을 DB에 반영한다.
        bookRepository.flush();

        // 메모리에 있는 객체가 아닌 DB에서 다시 조회한다.
        entityManager.clear();

        Book updatedBook = bookRepository.findById(id)
                .orElseThrow();

        assertThat(updatedBook.getTitle())
                .isEqualTo("스프링 부트 입문 개정판");
        assertThat(updatedBook.getPrice()).isEqualTo(32000);
        assertThat(updatedBook.getIsbn()).isEqualTo("9788956746425");
    }

    // 5. 도서 삭제 테스트
    @Test
    void testDeleteBook() {
        Book book = bookRepository.findByIsbn("9788956746425")
                .orElseThrow();

        Long id = book.getId();

        bookRepository.delete(book);
        bookRepository.flush();
        entityManager.clear();

        assertThat(bookRepository.findById(id)).isEmpty();
        assertThat(bookRepository.findByIsbn("9788956746425")).isEmpty();

        // 다른 도서는 삭제되지 않았는지 확인
        assertThat(bookRepository.findByIsbn("9788956746432")).isPresent();
    }
}