package com.superassistant.module.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.superassistant.module.note.entity.NoteCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoteCategoryMapper extends BaseMapper<NoteCategory> {
}
