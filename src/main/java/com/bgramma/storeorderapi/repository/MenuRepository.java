package com.bgramma.storeorderapi.repository;

import com.bgramma.storeorderapi.entity.Category;
import com.bgramma.storeorderapi.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findByCategory(Category category);

    @Query("SELECT DISTINCT m FROM Menu m LEFT JOIN FETCH m.options WHERE m.category.id = :categoryId")
    List<Menu> findByCategoryIdWithOption(@Param("categoryId") Long categoryId);
}
