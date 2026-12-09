package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 전체 도서 조회
    public List<BookDTO.Response> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // ID로 도서 조회
    public BookDTO.Response getBookById(Long id) {

        Book book = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));

        return BookDTO.Response.fromEntity(book);
    }

    // ISBN으로 도서 조회
    public BookDTO.Response getBookByIsbn(String isbn) {

        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn));

        return BookDTO.Response.fromEntity(book);
    }

    // 저자로 도서 검색
    public List<BookDTO.Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // 제목으로 도서 검색
    public List<BookDTO.Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // 도서 등록
    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request) {

        // ISBN 중복 검사
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn());
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        // 도서 상세 정보 생성
        updateDetail(book, request.getDetailRequest());

        Book savedBook = bookRepository.saveAndFlush(book);

        return BookDTO.Response.fromEntity(savedBook);
    }

    // 도서 수정
    @Transactional
    public BookDTO.Response updateBook(
            Long id, BookDTO.Request request) {

        Book book = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));

        // ISBN이 변경된 경우 중복 검사
        if (!Objects.equals(book.getIsbn(), request.getIsbn())
                && bookRepository.existsByIsbn(request.getIsbn())) {

            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn());
        }

        // 도서 기본 정보 수정
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());

        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }

        if (request.getPublishDate() != null) {
            book.setPublishDate(request.getPublishDate());
        }

        // 도서 상세 정보 수정
        updateDetail(book, request.getDetailRequest());

        Book updatedBook = bookRepository.saveAndFlush(book);

        return BookDTO.Response.fromEntity(updatedBook);
    }

    // 도서 삭제
    @Transactional
    public void deleteBook(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));

        bookRepository.delete(book);
    }

    // 도서 상세 정보 생성 및 수정
    private void updateDetail(
            Book book, BookDTO.BookDetailDTO request) {

        if (request == null) {
            return;
        }

        BookDetail detail = book.getBookDetail();

        // 기존 상세 정보가 없는 경우 생성
        if (detail == null) {
            detail = new BookDetail();
            book.setBookDetail(detail);
        }

        detail.setDescription(request.getDescription());
        detail.setLanguage(request.getLanguage());
        detail.setPageCount(request.getPageCount());
        detail.setPublisher(request.getPublisher());
        detail.setCoverImageUrl(request.getCoverImageUrl());
        detail.setEdition(request.getEdition());
    }
}