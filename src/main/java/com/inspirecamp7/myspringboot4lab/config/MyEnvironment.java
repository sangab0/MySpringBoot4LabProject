package com.inspirecamp7.myspringboot4lab.config;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

// 프로파일별 환경 정보를 담는 객체
@Getter
@Builder
@ToString
public class MyEnvironment {
    private String mode;
}
