package com.akash.ai_classroom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cloudinary.Cloudinary;
import java.util.*;
@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {

        Map<String, String> config = new HashMap<>();

        config.put("cloud_name", "dqeusfzwc");
        config.put("api_key", "984496351417518");
        config.put("api_secret", "xKKxR0mkbka0YLO7PkZwDCY294A");

        return new Cloudinary(config);
    }
}
