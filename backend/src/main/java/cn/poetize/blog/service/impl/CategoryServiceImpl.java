package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.Category;
import cn.poetize.blog.domain.article.Tag;
import cn.poetize.blog.repository.CategoryRepository;
import cn.poetize.blog.repository.TagRepository;
import cn.poetize.blog.service.CategoryService;
import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.CategorySaveRequest;
import cn.poetize.blog.service.dto.TagDTO;
import cn.poetize.blog.service.dto.TagSaveRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * 分类与标签业务实现。
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, TagRepository tagRepository) {
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(category -> new CategoryDTO(category.getId(), category.getName(), category.getDescription()))
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<TagDTO> getAllTags() {
        return tagRepository.findAll().stream()
                .sorted(Comparator.comparing(Tag::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(tag -> new TagDTO(tag.getId(), tag.getName()))
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CategoryDTO createCategory(CategorySaveRequest request) {
        categoryRepository.findByName(request.name()).ifPresent(c -> {
            throw new IllegalArgumentException("Category name already exists");
        });
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        Category saved = categoryRepository.save(category);
        return new CategoryDTO(saved.getId(), saved.getName(), saved.getDescription());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CategoryDTO updateCategory(Long id, CategorySaveRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        categoryRepository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(c -> {
                    throw new IllegalArgumentException("Category name already exists");
                });
        category.setName(request.name());
        category.setDescription(request.description());
        category.setUpdateTime(LocalDateTime.now());
        Category saved = categoryRepository.save(category);
        return new CategoryDTO(saved.getId(), saved.getName(), saved.getDescription());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Category not found");
        }
        categoryRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public TagDTO createTag(TagSaveRequest request) {
        tagRepository.findByName(request.name()).ifPresent(t -> {
            throw new IllegalArgumentException("Tag name already exists");
        });
        Tag tag = new Tag();
        tag.setName(request.name());
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());
        Tag saved = tagRepository.save(tag);
        return new TagDTO(saved.getId(), saved.getName());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public TagDTO updateTag(Long id, TagSaveRequest request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));
        tagRepository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(t -> {
                    throw new IllegalArgumentException("Tag name already exists");
                });
        tag.setName(request.name());
        tag.setUpdateTime(LocalDateTime.now());
        Tag saved = tagRepository.save(tag);
        return new TagDTO(saved.getId(), saved.getName());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteTag(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new IllegalArgumentException("Tag not found");
        }
        tagRepository.deleteById(id);
    }
}
