package com.superassistant.module.bookmark.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.superassistant.module.bookmark.entity.Bookmark;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BookmarkMapper extends BaseMapper<Bookmark> {
}
