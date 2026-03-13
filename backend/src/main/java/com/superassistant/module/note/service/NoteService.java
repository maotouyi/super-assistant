package com.superassistant.module.note.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.superassistant.common.BusinessException;
import com.superassistant.module.note.dto.NoteCategorySaveRequest;
import com.superassistant.module.note.dto.NoteSaveRequest;
import com.superassistant.module.note.entity.Note;
import com.superassistant.module.note.entity.NoteCategory;
import com.superassistant.module.note.mapper.NoteCategoryMapper;
import com.superassistant.module.note.mapper.NoteMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteCategoryMapper noteCategoryMapper;
    private final NoteMapper noteMapper;

    public NoteService(NoteCategoryMapper noteCategoryMapper, NoteMapper noteMapper) {
        this.noteCategoryMapper = noteCategoryMapper;
        this.noteMapper = noteMapper;
    }

    public List<NoteCategory> listCategories() {
        return noteCategoryMapper.selectList(new LambdaQueryWrapper<NoteCategory>().orderByDesc(NoteCategory::getId));
    }

    public void createCategory(NoteCategorySaveRequest request) {
        NoteCategory category = new NoteCategory();
        category.setName(request.getName());
        noteCategoryMapper.insert(category);
    }

    public void updateCategory(Integer id, NoteCategorySaveRequest request) {
        NoteCategory category = requireCategory(id);
        category.setName(request.getName());
        noteCategoryMapper.updateById(category);
    }

    public void deleteCategory(Integer id) {
        Long count = noteMapper.selectCount(new LambdaQueryWrapper<Note>().eq(Note::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该分类下存在笔记，无法删除");
        }
        noteCategoryMapper.deleteById(id);
    }

    public List<Note> listNotes(Integer categoryId) {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>().orderByDesc(Note::getUpdateTime);
        if (categoryId != null) {
            wrapper.eq(Note::getCategoryId, categoryId);
        }
        return noteMapper.selectList(wrapper);
    }

    public Note getNote(Integer id) {
        return requireNote(id);
    }

    public void createNote(NoteSaveRequest request) {
        requireCategory(request.getCategoryId());
        Note note = new Note();
        note.setCategoryId(request.getCategoryId());
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        noteMapper.insert(note);
    }

    public void updateNote(Integer id, NoteSaveRequest request) {
        requireCategory(request.getCategoryId());
        Note note = requireNote(id);
        note.setCategoryId(request.getCategoryId());
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        noteMapper.updateById(note);
    }

    public void deleteNote(Integer id) {
        noteMapper.deleteById(id);
    }

    private NoteCategory requireCategory(Integer id) {
        NoteCategory category = noteCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("笔记分类不存在: " + id);
        }
        return category;
    }

    private Note requireNote(Integer id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new BusinessException("笔记不存在: " + id);
        }
        return note;
    }
}
