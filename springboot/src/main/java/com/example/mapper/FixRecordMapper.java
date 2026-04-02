package com.example.mapper;

import com.example.entity.FixRecord;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FixRecordMapper {

    int insert(FixRecord fixRecord);

    void updateById(FixRecord fixRecord);

    void deleteById(Integer id);

    @Select("select * from `fixRecord` where id = #{id}")
    FixRecord selectById(Integer id);

    List<FixRecord> selectAll(FixRecord fixRecord);

}
