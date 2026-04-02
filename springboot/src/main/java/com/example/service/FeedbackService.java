package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Feedback;
import com.example.entity.Fix;
import com.example.mapper.FeedbackMapper;
import com.example.mapper.FixMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 维修反馈业务层方法
 */
@Service
public class FeedbackService {

    @Resource
    private FeedbackMapper feedbackMapper;
    @Resource FixMapper fixMapper;

    public void add(Feedback feedback) {
        feedback.setTime(DateUtil.now());

        //根据报修信息找到deviceId
        Fix fix = fixMapper.selectById(feedback.getFixId());
        if (ObjectUtil.isNotEmpty(fix)){
            feedback.setDeviceId(fix.getDeviceId());

        }
        feedbackMapper.insert(feedback);
    }

    public void updateById(Feedback feedback) {
        feedback.setReplyTime(DateUtil.now());
        feedbackMapper.updateById(feedback);
    }

    public void deleteById(Integer id) {
        feedbackMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            feedbackMapper.deleteById(id);
        }
    }

    public Feedback selectById(Integer id) {
        return feedbackMapper.selectById(id);
    }

    public List<Feedback> selectAll(Feedback feedback) {
        return feedbackMapper.selectAll(feedback);
    }

    public PageInfo<Feedback> selectPage(Feedback feedback, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.REPAIRER.name().equals(currentUser.getRole())){
            feedback.setRepairerId(currentUser.getId());
        }
        if (RoleEnum.USER.name().equals(currentUser.getRole())){
            feedback.setUserId(currentUser.getId());

        }
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> list = feedbackMapper.selectAll(feedback);
        return PageInfo.of(list);
    }

}
