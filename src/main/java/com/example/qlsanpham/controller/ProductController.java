package com.example.qlsanpham.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.qlsanpham.model.Product;
import com.example.qlsanpham.service.CategoryService;
import com.example.qlsanpham.service.ProductService;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    // Hiển thị danh sách sản phẩm
    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }

    // Hiển thị form thêm mới
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    // Xử lý thêm mới sản phẩm
    @PostMapping("/create")
    public String create(@Valid Product newProduct, BindingResult result,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model,
            RedirectAttributes redirectAttributes) {
        // Kiểm tra lỗi Validation
        if (result.hasErrors()) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

        try {
            // Xử lý lưu ảnh và lưu sản phẩm nếu không có lỗi
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(newProduct, imageProduct);
            }
            productService.add(newProduct);
            redirectAttributes.addFlashAttribute("success", "Thêm sản phẩm thành công!");
        } catch (IllegalArgumentException e) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            model.addAttribute("error", e.getMessage());
            return "product/create";
        } catch (Exception e) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            model.addAttribute("error", "Lỗi khi thêm sản phẩm: " + e.getMessage());
            return "product/create";
        }
        return "redirect:/products";
    }

    // --- CÁC PHẦN BỔ SUNG ĐỂ HOÀN THIỆN ---

    // Hiển thị form chỉnh sửa (Edit GET)
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Product product = productService.get(id);
        if (product == null) {
            return "redirect:/products"; // Chuyển hướng nếu không tìm thấy ID
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    // Xử lý cập nhật sản phẩm (Edit POST)
    @PostMapping("/edit")
    public String edit(@Valid Product editProduct,
            BindingResult result,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model,
            RedirectAttributes redirectAttributes) {
        // Kiểm tra lỗi validation khi submit form edit
        if (result.hasErrors()) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }

        try {
            // Nếu có upload ảnh mới thì cập nhật, không thì giữ nguyên ảnh cũ
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(editProduct, imageProduct);
            }

            // Gọi service để cập nhật thông tin
            productService.update(editProduct);
            redirectAttributes.addFlashAttribute("success", "Cập nhật sản phẩm thành công!");
        } catch (IllegalArgumentException e) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            model.addAttribute("error", e.getMessage());
            return "product/edit";
        } catch (Exception e) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            model.addAttribute("error", "Lỗi khi cập nhật sản phẩm: " + e.getMessage());
            return "product/edit";
        }
        return "redirect:/products";
    }

    // Xử lý xóa sản phẩm (Delete) - Sử dụng POST method
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.get(id);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm!");
                return "redirect:/products";
            }
            productService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Xóa sản phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi xóa sản phẩm: " + e.getMessage());
        }
        return "redirect:/products";
    }
}