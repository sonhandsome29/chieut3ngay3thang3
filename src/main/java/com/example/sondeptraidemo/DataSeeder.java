package com.example.sondeptraidemo;

import com.example.sondeptraidemo.model.Category;
import com.example.sondeptraidemo.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepo;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() == 0) {
            categoryRepo.save(new Category(null, "điện thoại"));
            categoryRepo.save(new Category(null, "laptop"));
        }
    }
}
