package com.example.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.example.entity.Account;
import com.example.entity.Apply;
import com.example.entity.Fix;
import com.example.mapper.ApplyMapper;
import com.example.mapper.FixMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备报修业务层方法
 */
@Service
public class FixService {

    @Resource
    private FixMapper fixMapper;
    @Resource
    private ApplyMapper applyMapper;

    public void add(Fix fix) {
        fix.setTime(DateUtil.now());
        fixMapper.insert(fix);
        // 报修信息创建成功后，需要在申请信息那边同步一下状态
        Apply apply = new Apply();
        apply.setUserId(fix.getUserId());
        apply.setDeviceId(fix.getDeviceId());
        List<Apply> applies = applyMapper.selectAll(apply);
        if (CollectionUtil.isNotEmpty(applies)) {
            Apply dbApply = applies.get(0);
            dbApply.setStatus("已报修");
            applyMapper.updateById(dbApply);
        }
    }

    public void updateById(Fix fix) {
        fixMapper.updateById(fix);
    }

    public void deleteById(Integer id) {
        fixMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            fixMapper.deleteById(id);
        }
    }

    public Fix selectById(Integer id) {
        return fixMapper.selectById(id);
    }

    public List<Fix> selectAll(Fix fix) {
        return fixMapper.selectAll(fix);
    }

    public PageInfo<Fix> selectPage(Fix fix, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        // 普通用户：只查自己提交的报修单
        if (currentUser != null && "USER".equals(currentUser.getRole())) {
            fix.setUserId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Fix> list = fixMapper.selectAll(fix);
        return PageInfo.of(list);
    }

}