package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Category;
import com.svalero.warehouse.dto.CategoryInDto;
import com.svalero.warehouse.dto.CategoryOutDto;
import com.svalero.warehouse.dto.CategoryPatchDto;
import com.svalero.warehouse.exception.CategoryNotFoundException;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.repository.CategoryRepository;
import com.svalero.warehouse.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<CategoryOutDto> getCategories(String name, Boolean active, Integer priority) {
        List<Category> categories = categoryRepository.findByFilters(name, active, priority);
        return categories.stream()
                .map(category -> modelMapper.map(category, CategoryOutDto.class))
                .toList();
    }

    public CategoryOutDto getCategory(long categoryId) throws CategoryNotFoundException {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
        return modelMapper.map(category, CategoryOutDto.class);
    }

    public CategoryOutDto addCategory(CategoryInDto categoryInDto) throws ConflictException {
        if (categoryRepository.existsByName(categoryInDto.getName())) {
            throw new ConflictException("A category with that name already exists");
        }

        Category category = modelMapper.map(categoryInDto, Category.class);
        category.setCreationDate(LocalDate.now());
        Category newCategory = categoryRepository.save(category);

        return modelMapper.map(newCategory, CategoryOutDto.class);
    }

    public CategoryOutDto updateCategory(long categoryId, CategoryInDto categoryInDto)
            throws CategoryNotFoundException, ConflictException {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);

        if (categoryRepository.existsByNameAndIdNot(categoryInDto.getName(), categoryId)) {
            throw new ConflictException("A category with that name already exists");
        }

        modelMapper.map(categoryInDto, category);
        Category updatedCategory = categoryRepository.save(category);

        return modelMapper.map(updatedCategory, CategoryOutDto.class);
    }

    public CategoryOutDto patchCategory(long categoryId, CategoryPatchDto categoryPatchDto)
            throws CategoryNotFoundException, ConflictException {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);

        if (categoryPatchDto.getName() != null
                && categoryRepository.existsByNameAndIdNot(categoryPatchDto.getName(), categoryId)) {
            throw new ConflictException("A category with that name already exists");
        }

        modelMapper.map(categoryPatchDto, category);
        Category patchedCategory = categoryRepository.save(category);

        return modelMapper.map(patchedCategory, CategoryOutDto.class);
    }

    public void deleteCategory(long categoryId) throws CategoryNotFoundException, ConflictException {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new ConflictException("The category has products and cannot be deleted");
        }
        categoryRepository.delete(category);
    }
}
