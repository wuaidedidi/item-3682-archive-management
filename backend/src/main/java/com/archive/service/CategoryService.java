package com.archive.service;

import com.archive.common.Result;
import com.archive.entity.Archive;
import com.archive.entity.Category;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.CategoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryMapper categoryMapper;
    private final ArchiveMapper archiveMapper;

    public CategoryService(CategoryMapper categoryMapper, ArchiveMapper archiveMapper) {
        this.categoryMapper = categoryMapper;
        this.archiveMapper = archiveMapper;
    }

    public Result<List<Category>> listAll() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        List<Category> categories = categoryMapper.selectList(wrapper);
        return Result.success(categories);
    }

    public Result<List<Map<String, Object>>> tree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        List<Category> all = categoryMapper.selectList(wrapper);
        List<Map<String, Object>> tree = buildTree(all, 0L);
        return Result.success(tree);
    }

    public Result<Void> create(Category category) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getCode, category.getCode());
        if (categoryMapper.selectCount(wrapper) > 0) {
            return Result.error("分类编码已存在");
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        category.setStatus(1);
        category.setDeleted(0);
        categoryMapper.insert(category);
        logger.info("创建档案分类: {}", category.getName());
        return Result.success("创建成功", null);
    }

    public Result<Void> update(Long id, Category category) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getCode, category.getCode()).ne(Category::getId, id);
        if (categoryMapper.selectCount(wrapper) > 0) {
            return Result.error("分类编码已存在");
        }
        existing.setName(category.getName());
        existing.setCode(category.getCode());
        existing.setParentId(category.getParentId());
        existing.setSort(category.getSort());
        existing.setDescription(category.getDescription());
        if (category.getStatus() != null) {
            existing.setStatus(category.getStatus());
        }
        categoryMapper.updateById(existing);
        logger.info("更新档案分类: {}", existing.getName());
        return Result.success("更新成功", null);
    }

    public Result<Void> delete(Long id) {
        LambdaQueryWrapper<Category> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Category::getParentId, id);
        long childCount = categoryMapper.selectCount(childWrapper);
        if (childCount > 0) {
            return Result.error("该分类下有 " + childCount + " 个子分类，无法删除");
        }

        LambdaQueryWrapper<Archive> archiveWrapper = new LambdaQueryWrapper<>();
        archiveWrapper.eq(Archive::getCategoryId, id);
        long archiveCount = archiveMapper.selectCount(archiveWrapper);
        if (archiveCount > 0) {
            return Result.error("该分类下有 " + archiveCount + " 份档案，无法删除");
        }

        categoryMapper.deleteById(id);
        logger.info("删除档案分类: id={}", id);
        return Result.success("删除成功", null);
    }

    private List<Map<String, Object>> buildTree(List<Category> all, Long parentId) {
        return all.stream()
                .filter(c -> Objects.equals(c.getParentId(), parentId))
                .map(c -> {
                    Map<String, Object> node = new LinkedHashMap<>();
                    node.put("id", c.getId());
                    node.put("name", c.getName());
                    node.put("code", c.getCode());
                    node.put("parentId", c.getParentId());
                    node.put("sort", c.getSort());
                    node.put("description", c.getDescription());
                    node.put("status", c.getStatus());
                    node.put("createTime", c.getCreateTime());
                    List<Map<String, Object>> children = buildTree(all, c.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                })
                .collect(Collectors.toList());
    }
}
