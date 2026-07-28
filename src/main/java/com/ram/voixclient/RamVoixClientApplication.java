package com.ram.voixclient;

import com.ram.voixclient.config.AdminInitializationProperties;
import com.ram.voixclient.config.RateLimitProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AdminInitializationProperties.class, RateLimitProperties.class})
public class RamVoixClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(RamVoixClientApplication.class, args);
    }
}
