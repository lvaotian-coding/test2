package com.example.mapper;

import com.example.entity.Device;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DeviceMapper {

    int insert(Device device);

    void updateById(Device device);

    void deleteById(Integer id);

    @Select("select * from `device` where id = #{id}")
    Device selectById(Integer id);

    List<Device> selectAll(Device device);
    @Select("select * from `device` where category_id = #{categoryId}")
    List<Device> selectByCategoryId(Integer categoryId);

}
