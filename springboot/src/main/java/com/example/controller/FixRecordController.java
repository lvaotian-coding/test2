package com.example.controller;

import com.example.common.Result;
import com.example.entity.FixRecord;
import com.example.service.FixRecordService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端请求接口
 */
@RestController
@RequestMapping("/fixRecord")
public class FixRecordController {

    @Resource
    private FixRecordService fixRecordService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody FixRecord fixRecord) {
        fixRecordService.add(fixRecord);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody FixRecord fixRecord) {
        fixRecordService.updateById(fixRecord);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        fixRecordService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        fixRecordService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        FixRecord fixRecord = fixRecordService.selectById(id);
        return Result.success(fixRecord);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(FixRecord fixRecord) {
        List<FixRecord> list = fixRecordService.selectAll(fixRecord);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(FixRecord fixRecord,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<FixRecord> pageInfo = fixRecordService.selectPage(fixRecord, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}
