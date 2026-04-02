package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HtmlUtil;
import com.example.entity.Admin;
import com.example.entity.Info;
import com.example.mapper.AdminMapper;
import com.example.mapper.InfoMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 校园资讯业务层方法
 */
@Service
public class InfoService {

    @Resource
    private InfoMapper infoMapper;
    @Resource
    private AdminMapper adminMapper;

    public void add(Info info) {
        info.setTime(DateUtil.now());
        infoMapper.insert(info);
    }

    public void updateById(Info info) {
        infoMapper.updateById(info);
    }

    public void deleteById(Integer id) {
        infoMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            infoMapper.deleteById(id);
        }
    }

    public Info selectById(Integer id) {
        Info info = infoMapper.selectById(id);
        Admin admin = adminMapper.selectById(info.getUserId());
        if (ObjectUtil.isNotEmpty(admin)) {
            info.setUsername(admin.getUsername());
        }
        return info;
    }

    public List<Info> selectAll(Info info) {
        return infoMapper.selectAll(info);
    }

    public PageInfo<Info> selectPage(Info info, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Info> list = infoMapper.selectAll(info);
        for (Info dbInfo : list){
            dbInfo.setDescription(HtmlUtil.cleanHtmlTag(dbInfo.getContent()));
        }
        return PageInfo.of(list);
    }

}
