package com.example.sondeptraidemo.controller;

import com.example.sondeptraidemo.model.Category;
import com.example.sondeptraidemo.model.Product;
import com.example.sondeptraidemo.repository.CategoryRepository;
import com.example.sondeptraidemo.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private static final String UPLOAD_DIR = "uploads";

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productRepo.findAll());
        return "product/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepo.findAll());
        return "product/create";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Product> productOptional = productRepo.findById(id);
        if (productOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy sản phẩm cần sửa.");
            return "redirect:/products";
        }

        model.addAttribute("product", productOptional.get());
        model.addAttribute("categories", categoryRepo.findAll());
        return "product/edit";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            @RequestParam("file") MultipartFile file,
            Model model,
            RedirectAttributes redirectAttributes
    ) throws IOException {

        Category selectedCategory = resolveCategory(product, result);

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            return "product/create";
        }

        String uploadedFileName = storeUploadedFile(file, result);
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            return "product/create";
        }

        product.setCategory(selectedCategory);
        if (uploadedFileName != null) {
            product.setImage(uploadedFileName);
        }

        productRepo.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công.");
        return "redirect:/products";
    }

    @PostMapping("/update/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") Product formProduct,
            BindingResult result,
            @RequestParam("file") MultipartFile file,
            Model model,
            RedirectAttributes redirectAttributes
    ) throws IOException {

        Optional<Product> productOptional = productRepo.findById(id);
        if (productOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy sản phẩm cần cập nhật.");
            return "redirect:/products";
        }

        Category selectedCategory = resolveCategory(formProduct, result);

        if (result.hasErrors()) {
            formProduct.setId(id);
            formProduct.setImage(productOptional.get().getImage());
            model.addAttribute("categories", categoryRepo.findAll());
            return "product/edit";
        }

        String uploadedFileName = storeUploadedFile(file, result);
        if (result.hasErrors()) {
            formProduct.setId(id);
            formProduct.setImage(productOptional.get().getImage());
            model.addAttribute("categories", categoryRepo.findAll());
            return "product/edit";
        }

        Product product = productOptional.get();
        product.setName(formProduct.getName());
        product.setPrice(formProduct.getPrice());
        product.setCategory(selectedCategory);

        if (uploadedFileName != null) {
            if (!uploadedFileName.equals(product.getImage())) {
                deleteImageIfExists(product.getImage());
            }
            product.setImage(uploadedFileName);
        }

        productRepo.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công.");
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Product> productOptional = productRepo.findById(id);
        if (productOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại.");
            return "redirect:/products";
        }

        Product product = productOptional.get();
        deleteImageIfExists(product.getImage());
        productRepo.delete(product);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công.");
        return "redirect:/products";
    }

    private Category resolveCategory(Product product, BindingResult result) {
        Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;

        if (categoryId == null) {
            result.rejectValue("category", "category.empty", "Vui lòng chọn danh mục");
            return null;
        }

        Optional<Category> categoryOptional = categoryRepo.findById(categoryId);
        if (categoryOptional.isEmpty()) {
            result.rejectValue("category", "category.invalid", "Danh mục không hợp lệ");
            return null;
        }

        return categoryOptional.get();
    }

    private String storeUploadedFile(MultipartFile file, BindingResult result) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String rawFileName = file.getOriginalFilename();
        String fileName = StringUtils.cleanPath(rawFileName == null ? "" : rawFileName);

        if (fileName.isBlank()) {
            result.rejectValue("image", "image.empty", "Tên hình ảnh không hợp lệ");
            return null;
        }

        if (fileName.length() > 200) {
            result.rejectValue("image", "image.tooLong", "Tên hình ảnh không quá 200 ký tự");
            return null;
        }

        if (fileName.contains("..")) {
            result.rejectValue("image", "image.invalid", "Tên hình ảnh không hợp lệ");
            return null;
        }

        Path uploadDir = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadDir);
        Path filePath = uploadDir.resolve(fileName);
        Files.write(filePath, file.getBytes());
        return fileName;
    }

    private void deleteImageIfExists(String imageName) {
        if (imageName == null || imageName.isBlank()) {
            return;
        }

        try {
            Path filePath = Paths.get(UPLOAD_DIR).resolve(imageName);
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }
}

