package com.skytex.repository;

import com.skytex.entity.ClothImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClothImageRepository extends JpaRepository<ClothImage, Long> {

    List<ClothImage> findAllByOrderByCreatedAtDesc();
}
