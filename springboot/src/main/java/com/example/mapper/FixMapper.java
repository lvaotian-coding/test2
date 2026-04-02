package com.example.mapper;

import com.example.entity.Fix;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FixMapper {

    int insert(Fix fix);

    void updateById(Fix fix);

    void deleteById(Integer id);

    @Select("select * from `fix` where id = #{id}")
    Fix selectById(Integer id);

    List<Fix> selectAll(Fix fix);

}
