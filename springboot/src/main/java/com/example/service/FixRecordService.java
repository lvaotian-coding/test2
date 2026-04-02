package com.example.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.mapper.ApplyMapper;
import com.example.mapper.DeviceMapper;
import com.example.mapper.FixMapper;
import com.example.mapper.FixRecordMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 维修记录业务层方法
 */
@Service
public class FixRecordService {

    @Resource
    private FixRecordMapper fixRecordMapper;
    @Resource
    private FixMapper fixMapper;
    @Resource
    private DeviceMapper deviceMapper;
    @Resource
    private ApplyMapper applyMapper;

    public void add(FixRecord fixRecord) {
        fixRecord.setStart(DateUtil.now());

        fixRecordMapper.insert(fixRecord);
        Fix fix = fixMapper.selectById(fixRecord.getFixId());
        if (ObjectUtil.isNotEmpty(fix)){
            fix .setStatus("维修中");
            fixMapper.updateById(fix);

        }
    }

    public void updateById(FixRecord fixRecord) {
        fixRecord.setEnd(DateUtil.now());
        fixRecord.setStatus("已完成");
        fixRecordMapper.updateById(fixRecord);
        // 更新一下保修信息和设备申请那边的状态
        Fix fix = fixMapper.selectById(fixRecord.getFixId());
        if (ObjectUtil.isNotEmpty(fix)) {
            fix.setStatus("已完成");
            fixMapper.updateById(fix);
            Apply apply = new Apply();
            apply.setUserId(fix.getUserId());
            apply.setDeviceId(fix.getDeviceId());
            List<Apply> applies = applyMapper.selectAll(apply);
            if (CollectionUtil.isNotEmpty(applies)) {
                Apply dbApply = applies.get(0);
                dbApply.setStatus("报修完成");
                applyMapper.updateById(dbApply);
            }
        }
    }

    public void deleteById(Integer id) {
        fixRecordMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            fixRecordMapper.deleteById(id);
        }
    }

    public FixRecord selectById(Integer id) {
        return fixRecordMapper.selectById(id);
    }

    public List<FixRecord> selectAll(FixRecord fixRecord) {
        List<FixRecord> fixRecords = fixRecordMapper.selectAll(fixRecord);
        for (FixRecord record : fixRecords){
            Fix fix = fixMapper.selectById(record.getFixId());
            if (ObjectUtil.isNotEmpty(fix)){
                Device device = deviceMapper.selectById(fix.getDeviceId());
                if (ObjectUtil.isNotEmpty(device)){
                    record.setDeviceName(device.getName());

                }



            }

        }
        return fixRecords;
    }

    public PageInfo<FixRecord> selectPage(FixRecord fixRecord, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())){
            fixRecord.setUserId(currentUser.getId());
        }
        if (RoleEnum.REPAIRER.name().equals(currentUser.getRole())){

            fixRecord.setRepairerId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<FixRecord> list = this.selectAll(fixRecord);
        return PageInfo.of(list);
    }

}
