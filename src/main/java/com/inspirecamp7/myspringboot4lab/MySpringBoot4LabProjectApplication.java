package com.inspirecamp7.myspringboot4lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 하위 패키지의 Bean과 설정을 찾아 애플리케이션을 시작한다.
@SpringBootApplication
public class MySpringBoot4LabProjectApplication {
    public static void main(String[] args) {
        SpringApplication.run(MySpringBoot4LabProjectApplication.class, args);
    }
}
