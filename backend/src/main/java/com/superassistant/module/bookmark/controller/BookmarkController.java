package com.superassistant.module.bookmark.controller;

import com.superassistant.common.ApiResponse;
import com.superassistant.module.bookmark.dto.BookmarkCategorySaveRequest;
import com.superassistant.module.bookmark.dto.BookmarkSaveRequest;
import com.superassistant.module.bookmark.entity.Bookmark;
import com.superassistant.module.bookmark.entity.BookmarkCategory;
import com.superassistant.module.bookmark.service.BookmarkService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@Validated
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<BookmarkCategory>> listCategories() {
        return ApiResponse.ok(bookmarkService.listCategories());
    }

    @PostMapping("/categories")
    public ApiResponse<Object> createCategory(@Valid @RequestBody BookmarkCategorySaveRequest request) {
        bookmarkService.createCategory(request);
        return ApiResponse.ok("创建成功", null);
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<Object> updateCategory(@PathVariable Integer id, @Valid @RequestBody BookmarkCategorySaveRequest request) {
        bookmarkService.updateCategory(id, request);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Object> deleteCategory(@PathVariable Integer id) {
        bookmarkService.deleteCategory(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping
    public ApiResponse<List<Bookmark>> listBookmarks(@RequestParam(required = false) Integer categoryId) {
        return ApiResponse.ok(bookmarkService.listBookmarks(categoryId));
    }

    @PostMapping
    public ApiResponse<Object> createBookmark(@Valid @RequestBody BookmarkSaveRequest request) {
        bookmarkService.createBookmark(request);
        return ApiResponse.ok("创建成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Object> updateBookmark(@PathVariable Integer id, @Valid @RequestBody BookmarkSaveRequest request) {
        bookmarkService.updateBookmark(id, request);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> deleteBookmark(@PathVariable Integer id) {
        bookmarkService.deleteBookmark(id);
        return ApiResponse.ok("删除成功", null);
    }
}
