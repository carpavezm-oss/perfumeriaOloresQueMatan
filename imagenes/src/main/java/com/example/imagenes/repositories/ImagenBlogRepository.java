package com.example.imagenes.repositories;

import com.example.imagenes.models.ImagenBlogModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImagenBlogRepository
        extends JpaRepository<ImagenBlogModel, Long> {
}
