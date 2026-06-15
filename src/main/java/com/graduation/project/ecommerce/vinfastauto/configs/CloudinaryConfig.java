package com.graduation.project.ecommerce.vinfastauto.configs;

import com.cloudinary.Cloudinary;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(EnvConfig.getRequired("CLOUDINARY_URL"));
    }
}
