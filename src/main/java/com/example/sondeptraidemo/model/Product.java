package com.example.sondeptraidemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Giá sản phẩm không được để trống và cho phép nhập từ 1 - 9999999")
    @Min(value = 1, message = "Giá sản phẩm không được để trống và cho phép nhập từ 1 - 9999999")
    @Max(value = 9999999, message = "Giá sản phẩm không được để trống và cho phép nhập từ 1 - 9999999")
    private Integer price;

    @Size(max = 200, message = "Tên hình ảnh không quá 200 ký tự")
    private String image; // lưu tên file

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
