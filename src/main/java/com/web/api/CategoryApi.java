package com.web.api;

import com.web.dto.CategoryProductCountDTO;
import com.web.dto.CategoryResponse;
import com.web.entity.Category;
import com.web.mapper.CategoryMapper;
import com.web.repository.CategoryRepository;
import com.web.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@CrossOrigin
public class CategoryApi {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/public/all-category")
    public ResponseEntity<?> findAllCategory() {
        List<Category> result = categoryRepository.findAll();
        List<CategoryResponse> categoryResponses = categoryMapper.listCategoryToListCategoryResponse(result);
        return new ResponseEntity(categoryResponses, HttpStatus.CREATED);
    }

    @GetMapping("/public/sub-category")
    public ResponseEntity<?> categorySub(@RequestParam Long parentCategory) {
        Category category = categoryRepository.findById(parentCategory).get();
        if(category.getIsPrimary() == true) {
            List<Category> result = categoryRepository.findByParent(parentCategory);
            Category parent = categoryRepository.findById(parentCategory).get();
            result.add(0, parent);
            return new ResponseEntity(result, HttpStatus.CREATED);
        }
       else{
            List<Category> result = categoryRepository.findByParent(category.getCategory().getId());
            Category parent = category.getCategory();
            result.add(0, parent);
            return new ResponseEntity(result, HttpStatus.CREATED);
       }
    }


    @PostMapping("/admin/create")
    public ResponseEntity<?> save(@RequestBody Category category){
        Category result = categoryRepository.save(category);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @DeleteMapping("/admin/delete")
    public ResponseEntity<?> delete(@RequestParam("id") Long id){
        categoryRepository.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/admin/findById")
    public ResponseEntity<?> findById(@RequestParam("id") Long id){
        CategoryResponse result = categoryMapper.categoryToCategoryResponse(categoryRepository.findById(id).get());
        return new ResponseEntity<>(result,HttpStatus.OK);
    }

    @GetMapping("/public/findPrimaryCategory")
    public ResponseEntity<?> findPrimaryCategory(){
        List<Category> result = categoryRepository.primaryCategory();
        List<CategoryResponse> categoryResponses = categoryMapper.listCategoryToListCategoryResponse(result);
        return new ResponseEntity<>(categoryResponses,HttpStatus.OK);
    }

    @GetMapping("/admin/primary-with-product-count")
    public List<CategoryProductCountDTO> getPrimaryCategory() {
        return categoryService.getPrimaryCategoryWithProductCount();
    }
}
