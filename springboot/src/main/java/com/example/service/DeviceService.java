package com.example.service;

import com.example.entity.Device;
import com.example.mapper.DeviceMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备信息业务层方法
 */
@Service
public class DeviceService {

    @Resource
    private DeviceMapper deviceMapper;

    public void add(Device device) {

        deviceMapper.insert(device);
    }

    public void updateById(Device device) {
        deviceMapper.updateById(device);
    }

    public void deleteById(Integer id) {
        deviceMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            deviceMapper.deleteById(id);
        }
    }

    public Device selectById(Integer id) {
        return deviceMapper.selectById(id);
    }

    public List<Device> selectAll(Device device) {
        return deviceMapper.selectAll(device);
    }

    public PageInfo<Device> selectPage(Device device, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Device> list = deviceMapper.selectAll(device);
        return PageInfo.of(list);
    }
    public  List<Device> selectByCategoryId(Integer categoryId){
        return deviceMapper.selectByCategoryId(categoryId);
    }

}
