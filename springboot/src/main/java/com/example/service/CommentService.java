package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Comment;
import com.example.entity.User;
import com.example.mapper.CommentMapper;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 交流反馈业务层方法
 */
@Service
public class CommentService {

    @Resource
    private CommentMapper commentMapper;
    @Resource
    private UserMapper userMapper;


    public void add(Comment comment) {
        comment.setTime(DateUtil.now());
        commentMapper.insert(comment);
    }

    public void updateById(Comment comment) {
        commentMapper.updateById(comment);
    }

    public void deleteById(Integer id) {
        Comment comment = commentMapper.selectById(id);
        commentMapper.deleteById(id);
        if (0 == comment.getParentId()){
            Comment comment1 = new Comment();
            comment1.setParentId(comment.getId());
            List<Comment> children = commentMapper.selectAll(comment1);
            for (Comment child : children){
                commentMapper.deleteById(child.getId());
            }
        }
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            commentMapper.deleteById(id);
        }
    }

    public Comment selectById(Integer id) {
        return commentMapper.selectById(id);
    }

    public List<Comment> selectAll(Comment comment) {
        List<Comment> comments = commentMapper.selectAll(comment);
        for (Comment dbComment : comments){
            Comment comment1 = new Comment();
            comment1.setParentId(dbComment.getId());
            List<Comment> children = commentMapper.selectAll(comment1);
            for (Comment child : children){
                User user = userMapper.selectById(child.getReplyId());
                if (ObjectUtil.isNotEmpty(user)){
                    child.setReplyName(user.getName());
                }

            }
            dbComment.setChildren(children);


        }
        return comments;
    }

    public PageInfo<Comment> selectPage(Comment comment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = this.selectAll(comment);
        return PageInfo.of(list);
    }

}
