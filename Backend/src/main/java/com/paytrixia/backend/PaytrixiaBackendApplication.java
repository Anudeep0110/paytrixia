package com.paytrixia.backend;

import com.paytrixia.backend.config.EnvFileLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaytrixiaBackendApplication {

    public static void main(String[] args) {
        EnvFileLoader.load();
        SpringApplication.run(PaytrixiaBackendApplication.class, args);
    }
}
