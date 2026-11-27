package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MyPropRunner implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(MyPropRunner.class);

    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private int port;

    @Autowired
    private MyPropProperties properties;

    @Autowired
    private MyEnvironment myEnvironment;

    @Override
    public void run(ApplicationArguments args) {
        logger.debug("@Value username = {}", username);
        logger.debug("@Value port = {}", port);
        logger.debug("MyEnvironment = {}", myEnvironment);

        logger.info("MyPropProperties username = {}", properties.getUsername());
        logger.info("MyPropProperties port = {}", properties.getPort());
        logger.info("현재 환경 = {}", myEnvironment.getMode());
    }
}
