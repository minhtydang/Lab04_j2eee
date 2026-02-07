package com.example.qlsanpham.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import com.example.qlsanpham.model.Category;
import com.example.qlsanpham.service.CategoryService;

@Component
public class StringToCategoryConverter implements Converter<String, Category> {

    @Autowired
    private CategoryService categoryService;

    @Override
    public Category convert(String id) {
        try {
            int categoryId = Integer.parseInt(id);
            return categoryService.get(categoryId);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
