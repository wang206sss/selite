package com.instrument;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@ComponentScan(basePackages = "com.instrument")
@EnableAspectJAutoProxy
public class InstrumentApplication {

    private static final Logger logger = LoggerFactory.getLogger(InstrumentApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Instrument Application...");
        SpringApplication.run(InstrumentApplication.class, args);
        logger.info("Instrument Application started successfully!");
    }

}