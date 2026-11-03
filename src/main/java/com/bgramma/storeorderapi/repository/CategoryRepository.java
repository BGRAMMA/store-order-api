package com.bgramma.storeorderapi.repository;

import com.bgramma.storeorderapi.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}
