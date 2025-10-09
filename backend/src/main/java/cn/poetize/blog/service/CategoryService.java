package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.CategorySaveRequest;
import cn.poetize.blog.service.dto.TagDTO;
import cn.poetize.blog.service.dto.TagSaveRequest;

import java.util.List;

/**
 * 分类与标签业务接口。
 */
public interface CategoryService {

    /** 获取全部分类 */
    List<CategoryDTO> getAllCategories();

    /** 获取全部标签 */
    List<TagDTO> getAllTags();

    /** 新建分类 */
    CategoryDTO createCategory(CategorySaveRequest request);

    /** 更新分类 */
    CategoryDTO updateCategory(Long id, CategorySaveRequest request);

    /** 删除分类 */
    void deleteCategory(Long id);

    /** 新建标签 */
    TagDTO createTag(TagSaveRequest request);

    /** 更新标签 */
    TagDTO updateTag(Long id, TagSaveRequest request);

    /** 删除标签 */
    void deleteTag(Long id);
}
