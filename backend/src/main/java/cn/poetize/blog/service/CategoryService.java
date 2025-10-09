package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.CategorySaveRequest;
import cn.poetize.blog.service.dto.TagDTO;
import cn.poetize.blog.service.dto.TagSaveRequest;

import java.util.List;

public interface CategoryService {

    List<CategoryDTO> getAllCategories();

    List<TagDTO> getAllTags();

    CategoryDTO createCategory(CategorySaveRequest request);

    CategoryDTO updateCategory(Long id, CategorySaveRequest request);

    void deleteCategory(Long id);

    TagDTO createTag(TagSaveRequest request);

    TagDTO updateTag(Long id, TagSaveRequest request);

    void deleteTag(Long id);
}
