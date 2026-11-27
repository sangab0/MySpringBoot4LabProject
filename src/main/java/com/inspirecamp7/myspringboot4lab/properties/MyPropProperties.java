package com.inspirecamp7.myspringboot4lab.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// myprop으로 시작하는 설정을 필드에 바인딩하는 Bean이다.
@Component
@ConfigurationProperties(prefix = "myprop")
@Getter
@Setter
public class MyPropProperties {
    private String username;
    private int port;
}
