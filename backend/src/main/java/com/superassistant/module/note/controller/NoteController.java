package com.superassistant.module.note.controller;

import com.superassistant.common.ApiResponse;
import com.superassistant.module.note.dto.NoteCategorySaveRequest;
import com.superassistant.module.note.dto.NoteSaveRequest;
import com.superassistant.module.note.entity.Note;
import com.superassistant.module.note.entity.NoteCategory;
import com.superassistant.module.note.service.NoteService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@Validated
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<NoteCategory>> listCategories() {
        return ApiResponse.ok(noteService.listCategories());
    }

    @PostMapping("/categories")
    public ApiResponse<Object> createCategory(@Valid @RequestBody NoteCategorySaveRequest request) {
        noteService.createCategory(request);
        return ApiResponse.ok("创建成功", null);
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<Object> updateCategory(@PathVariable Integer id, @Valid @RequestBody NoteCategorySaveRequest request) {
        noteService.updateCategory(id, request);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Object> deleteCategory(@PathVariable Integer id) {
        noteService.deleteCategory(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping
    public ApiResponse<List<Note>> listNotes(@RequestParam(required = false) Integer categoryId) {
        return ApiResponse.ok(noteService.listNotes(categoryId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Note> getNote(@PathVariable Integer id) {
        return ApiResponse.ok(noteService.getNote(id));
    }

    @PostMapping
    public ApiResponse<Object> createNote(@Valid @RequestBody NoteSaveRequest request) {
        noteService.createNote(request);
        return ApiResponse.ok("创建成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Object> updateNote(@PathVariable Integer id, @Valid @RequestBody NoteSaveRequest request) {
        noteService.updateNote(id, request);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> deleteNote(@PathVariable Integer id) {
        noteService.deleteNote(id);
        return ApiResponse.ok("删除成功", null);
    }
}
