package com.web.repository;

import com.web.dto.CategoryProductCountDTO;
import com.web.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    @Query("select c from Category c where LOWER(c.name) = lower(?1) ")
    Optional<Category> findByName(String namedm);

    @Query("select c from Category c where c.isPrimary = true")
    public List<Category> primaryCategory();

    @Query("select c from Category c where c.category.id = ?1")
    List<Category> findByParent(Long parentCategory);


    @Query("SELECT c.id as id, c.name as name, " +
            "(SELECT COUNT(p) FROM Product p WHERE p.category = c OR p.category.category = c) as productCount " +
            "FROM Category c " +
            "WHERE c.isPrimary = true")
    List<CategoryProductCountDTO> findPrimaryCategoryWithProductCount();

}
