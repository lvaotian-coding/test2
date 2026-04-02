package com.example.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Apply;
import com.example.entity.Device;
import com.example.exception.CustomException;
import com.example.mapper.ApplyMapper;
import com.example.mapper.DeviceMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import javax.management.relation.Role;
import java.util.List;

/**
 * 设备申请业务层方法
 */
@Service
public class ApplyService {

    @Resource
    private ApplyMapper applyMapper;
    @Resource
    private DeviceMapper deviceMapper;

    public void add(Apply apply) {
        List<Apply> applies = applyMapper.selectAll(apply);
        if (CollectionUtil.isEmpty(applies)
          || (CollectionUtil.isNotEmpty(applies) && "已归还".equals(applies.get(0).getStatus()))) {


            apply.setTime(DateUtil.now());
            applyMapper.insert(apply);
            Device device = deviceMapper.selectById(apply.getDeviceId());
            if (ObjectUtil.isNotEmpty(device)) {
                device.setNum(device.getNum() - 1);
                deviceMapper.updateById(device);
            }
        }else{
            throw new CustomException("500","该设备的申请流程还未结束");

        }

        }


    public void updateById(Apply apply) {
        applyMapper.updateById(apply);
        Account currentUser = TokenUtils.getCurrentUser();
        if ((RoleEnum.ADMIN.name().equals(currentUser.getRole()) && "已拒绝".equals(apply.getStatus()))
                || (RoleEnum.USER.name().equals(currentUser.getRole()) && "已归还".equals(apply.getStatus()))){
            Device device = deviceMapper.selectById(apply.getDeviceId());
            if (ObjectUtil.isNotEmpty(device)){
                device.setNum(device.getNum() + 1);
                deviceMapper.updateById(device);

            }


        }
    }

    public void deleteById(Integer id) {
        applyMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            applyMapper.deleteById(id);
        }
    }

    public Apply selectById(Integer id) {
        return applyMapper.selectById(id);
    }

    public List<Apply> selectAll(Apply apply) {
        return applyMapper.selectAll(apply);
    }

    public PageInfo<Apply> selectPage(Apply apply, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())){

            apply.setUserId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Apply> list = applyMapper.selectAll(apply);
        return PageInfo.of(list);
    }

}
