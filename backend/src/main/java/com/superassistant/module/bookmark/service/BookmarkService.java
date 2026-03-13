package com.superassistant.module.bookmark.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.superassistant.common.BusinessException;
import com.superassistant.module.bookmark.dto.BookmarkCategorySaveRequest;
import com.superassistant.module.bookmark.dto.BookmarkSaveRequest;
import com.superassistant.module.bookmark.entity.Bookmark;
import com.superassistant.module.bookmark.entity.BookmarkCategory;
import com.superassistant.module.bookmark.mapper.BookmarkCategoryMapper;
import com.superassistant.module.bookmark.mapper.BookmarkMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkCategoryMapper bookmarkCategoryMapper;
    private final BookmarkMapper bookmarkMapper;

    public BookmarkService(BookmarkCategoryMapper bookmarkCategoryMapper, BookmarkMapper bookmarkMapper) {
        this.bookmarkCategoryMapper = bookmarkCategoryMapper;
        this.bookmarkMapper = bookmarkMapper;
    }

    public List<BookmarkCategory> listCategories() {
        return bookmarkCategoryMapper.selectList(new LambdaQueryWrapper<BookmarkCategory>().orderByDesc(BookmarkCategory::getId));
    }

    public void createCategory(BookmarkCategorySaveRequest request) {
        BookmarkCategory category = new BookmarkCategory();
        category.setName(request.getName());
        bookmarkCategoryMapper.insert(category);
    }

    public void updateCategory(Integer id, BookmarkCategorySaveRequest request) {
        BookmarkCategory category = requireCategory(id);
        category.setName(request.getName());
        bookmarkCategoryMapper.updateById(category);
    }

    public void deleteCategory(Integer id) {
        Long count = bookmarkMapper.selectCount(new LambdaQueryWrapper<Bookmark>().eq(Bookmark::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该分类下存在书签，无法删除");
        }
        bookmarkCategoryMapper.deleteById(id);
    }

    public List<Bookmark> listBookmarks(Integer categoryId) {
        LambdaQueryWrapper<Bookmark> wrapper = new LambdaQueryWrapper<Bookmark>().orderByDesc(Bookmark::getId);
        if (categoryId != null) {
            wrapper.eq(Bookmark::getCategoryId, categoryId);
        }
        return bookmarkMapper.selectList(wrapper);
    }

    public void createBookmark(BookmarkSaveRequest request) {
        requireCategory(request.getCategoryId());
        Bookmark bookmark = new Bookmark();
        bookmark.setCategoryId(request.getCategoryId());
        bookmark.setTitle(request.getTitle());
        bookmark.setUrl(request.getUrl());
        bookmark.setDescription(request.getDescription());
        bookmarkMapper.insert(bookmark);
    }

    public void updateBookmark(Integer id, BookmarkSaveRequest request) {
        requireCategory(request.getCategoryId());
        Bookmark bookmark = requireBookmark(id);
        bookmark.setCategoryId(request.getCategoryId());
        bookmark.setTitle(request.getTitle());
        bookmark.setUrl(request.getUrl());
        bookmark.setDescription(request.getDescription());
        bookmarkMapper.updateById(bookmark);
    }

    public void deleteBookmark(Integer id) {
        bookmarkMapper.deleteById(id);
    }

    private BookmarkCategory requireCategory(Integer id) {
        BookmarkCategory category = bookmarkCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("书签分类不存在: " + id);
        }
        return category;
    }

    private Bookmark requireBookmark(Integer id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null) {
            throw new BusinessException("书签不存在: " + id);
        }
        return bookmark;
    }
}
