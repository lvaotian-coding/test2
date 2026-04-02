package com.example.controller;

import com.example.common.Result;
import com.example.entity.Repairer;
import com.example.service.RepairerService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端请求接口
 */
@RestController
@RequestMapping("/repairer")
public class RepairerController {

    @Resource
    private RepairerService repairerService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Repairer repairer) {
        repairerService.add(repairer);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Repairer repairer) {
        repairerService.updateById(repairer);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        repairerService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        repairerService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Repairer repairer = repairerService.selectById(id);
        return Result.success(repairer);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Repairer repairer) {
        List<Repairer> list = repairerService.selectAll(repairer);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Repairer repairer,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Repairer> pageInfo = repairerService.selectPage(repairer, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}
