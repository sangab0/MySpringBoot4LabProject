package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "books")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String author;

    @Column(unique = true)
    private String isbn;

    private LocalDate publishDate;
    private Integer price;

    // BookDetail과 1:1 양방향 연관관계
    @OneToOne(mappedBy = "book",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL)
    private BookDetail bookDetail;

    // 연관관계 편의 메서드
    public void setBookDetail(BookDetail bookDetail) {
        this.bookDetail = bookDetail;

        if (bookDetail != null) {
            bookDetail.setBook(this);
        }
    }
}