package com.example.qlsanpham.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final StringToCategoryConverter stringToCategoryConverter;

    public WebConfig(StringToCategoryConverter stringToCategoryConverter) {
        this.stringToCategoryConverter = stringToCategoryConverter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(stringToCategoryConverter);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded images from uploads directory
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:uploads/");
    }
}
