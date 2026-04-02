package com.example.mapper;

import com.example.entity.Info;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface InfoMapper {

    int insert(Info info);

    void updateById(Info info);

    void deleteById(Integer id);

    @Select("select * from `info` where id = #{id}")
    Info selectById(Integer id);

    List<Info> selectAll(Info info);

}
