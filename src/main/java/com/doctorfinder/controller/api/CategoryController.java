package com.doctorfinder.controller.api;

import com.doctorfinder.responses.CategoryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<CategoryResponse> categories = List.of(
                new CategoryResponse(1,  "Cardiology",       "heart-pulse",       "#FF6B6B"),
                new CategoryResponse(2,  "Orthopedics",      "bone",              "#96CEB4"),
                new CategoryResponse(3,  "Neurology",        "brain",             "#4ECDC4"),
                new CategoryResponse(4,  "Gastroenterology", "stomach-outline",   "#32CD32"),
                new CategoryResponse(5,  "Obstetrics & Gynecology", "baby-outline","#FFEEAD"),
                new CategoryResponse(6,  "Ophthalmology",    "eye-outline",       "#D4A5A5"),
                new CategoryResponse(7,  "Dermatology",      "skin-outline",      "#FFD700"),
                new CategoryResponse(8,  "Pediatrics",       "baby-face-outline", "#45B7D1"),
                new CategoryResponse(9,  "Pulmonology",      "lungs-outline",     "#00CED1"),
                new CategoryResponse(10, "Psychiatry",       "head-outline",      "#8A2BE2")
        );
        return ResponseEntity.ok(categories);
    }
}

