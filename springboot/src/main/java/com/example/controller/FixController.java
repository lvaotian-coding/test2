package com.example.controller;

import com.example.common.Result;
import com.example.entity.Fix;
import com.example.service.FixService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备报修前端请求接口
 */
@RestController
@RequestMapping("/fix")
public class FixController {

    @Resource
    private FixService fixService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Fix fix) {
        fixService.add(fix);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Fix fix) {
        fixService.updateById(fix);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        fixService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        fixService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Fix fix = fixService.selectById(id);
        return Result.success(fix);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Fix fix) {
        List<Fix> list = fixService.selectAll(fix);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Fix fix,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Fix> pageInfo = fixService.selectPage(fix, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}
