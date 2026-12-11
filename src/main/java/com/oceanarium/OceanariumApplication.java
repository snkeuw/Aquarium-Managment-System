package com.oceanarium;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = "com.oceanarium")
public class OceanariumApplication {
    public static void main(String[] args) {
        SpringApplication.run(OceanariumApplication.class, args);
    }
}