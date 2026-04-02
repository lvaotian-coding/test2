package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Repairer;
import com.example.exception.CustomException;
import com.example.mapper.RepairerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 维修员信息业务层方法
 */
@Service
public class RepairerService {

    @Resource
    private RepairerMapper repairerMapper;

    public void add(Repairer repairer) {
        Repairer dbRepairer = repairerMapper.selectByUsername(repairer.getUsername());
        if (ObjectUtil.isNotNull(dbRepairer)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(repairer.getPassword())) {
            repairer.setPassword(Constants.USER_DEFAULT_PASSWORD);
        }
        if (ObjectUtil.isEmpty(repairer.getName())) {
            repairer.setName(repairer.getUsername());
        }
        repairer.setRole(RoleEnum.REPAIRER.name());
        repairerMapper.insert(repairer);
    }

    public void updateById(Repairer repairer) {
        repairerMapper.updateById(repairer);
    }

    public void deleteById(Integer id) {
        repairerMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            repairerMapper.deleteById(id);
        }
    }

    public Repairer selectById(Integer id) {
        return repairerMapper.selectById(id);
    }

    public List<Repairer> selectAll(Repairer repairer) {
        return repairerMapper.selectAll(repairer);
    }

    public PageInfo<Repairer> selectPage(Repairer repairer, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Repairer> list = repairerMapper.selectAll(repairer);
        return PageInfo.of(list);
    }

    /**
     * 登录
     */
    public Repairer login(Account account) {
        Repairer dbRepairer = repairerMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbRepairer)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!dbRepairer.getPassword().equals(account.getPassword())) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String token = TokenUtils.createToken(dbRepairer.getId() + "-" + dbRepairer.getRole(), dbRepairer.getPassword());
        dbRepairer.setToken(token);
        return dbRepairer;
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        Repairer dbRepairer = repairerMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbRepairer)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbRepairer.getPassword())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        dbRepairer.setPassword(account.getNewPassword());
        repairerMapper.updateById(dbRepairer);
    }

    public void register(Account account) {
        Repairer repairer = new Repairer();
        BeanUtils.copyProperties(account,repairer);
        add(repairer);



    }
}
