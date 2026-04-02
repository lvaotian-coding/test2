package com.example.mapper;

import com.example.entity.Repairer;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RepairerMapper {

    int insert(Repairer repairer);

    void updateById(Repairer repairer);

    void deleteById(Integer id);

    @Select("select * from `repairer` where id = #{id}")
    Repairer selectById(Integer id);

    @Select("select * from `repairer` where username = #{username}")
    Repairer selectByUsername(String username);

    List<Repairer> selectAll(Repairer repairer);

}
