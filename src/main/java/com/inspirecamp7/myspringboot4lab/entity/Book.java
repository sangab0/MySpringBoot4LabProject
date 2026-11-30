package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity // JPA 엔티티로 지정
@Table(name = "books") // 연결할 테이블 이름
@Getter
@Setter
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB에서 ID 자동 증가
    private Long id;

    private String title;
    private String author;

    @Column(unique = true) // ISBN 중복 제한
    private String isbn;

    private LocalDate publishDate;
    private Integer price;
}
