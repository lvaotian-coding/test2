package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.*;
import com.example.service.*;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    @Resource
    private DeviceService deviceService;
    @Resource
    private FixService fixService;
    @Resource
    private InfoService infoService;
    @Resource
    private RepairerService repairerService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private CommentService commentService;

    @GetMapping("/base")
    public Result base() {
        Map<String, Integer> map = new HashMap<>();
        // 给这个map进行初始化，四条数据
        map.put("device", deviceService.selectAll(new Device()).size());
        map.put("fix", fixService.selectAll(new Fix()).size());
        map.put("info", infoService.selectAll(new Info()).size());
        map.put("repairer", repairerService.selectAll(new Repairer()).size());
        return Result.success(map);
    }
    @GetMapping("/bar")
    public Result bar() {
        Map<String, Object> map = new HashMap<>();
        List<String> xList = new ArrayList<>();
        List<Integer> yList = new ArrayList<>();

        List<Category> categories = categoryService.selectAll(new Category());
        // 初始化xList 和 yList
//        List<String> xList = categories.stream().map(Category::getName).collect(Collectors.toList());
        for (Category category : categories) {
            xList.add(category.getName());
            List<Device> list = deviceService.selectByCategoryId(category.getId());
            yList.add(list.size());
        }
        map.put("xAxis", xList);
        map.put("yAxis", yList);
        return Result.success(map);
    }
    @GetMapping("/pie")
    public Result pie() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Fix> fixes = fixService.selectAll(new Fix());
        Map<String, Long> collect = fixes.stream()
                .filter(x -> ObjectUtil.isNotEmpty(x.getType()))
                .collect(Collectors.groupingBy(Fix::getType, Collectors.counting()));
        for (String key : collect.keySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", key);
            map.put("value", collect.get(key));
            list.add(map);
        }
        return Result.success(list);
    }
    @GetMapping("/line1")
    public Result line1() {
        Map<String, Object> map = new HashMap<>();
        List<Long> yList = new ArrayList<>();
        Date today = new Date();
        DateTime start = DateUtil.offsetDay(today, -7);
        List<String> xList = DateUtil.rangeToList(start, today, DateField.DAY_OF_YEAR).stream().map(DateUtil::formatDate).toList();
        List<Fix> fixes = fixService.selectAll(new Fix());
        map.put("xAxis", xList);
        for (String date : xList) {
            yList.add(fixes.stream().filter(x -> x.getTime().contains(date)).count());
        }
        map.put("yAxis", yList);
        return Result.success(map);
    }
    @GetMapping("/line2")
    public Result line2() {
        Map<String, Object> map = new HashMap<>();
        List<Long> yList = new ArrayList<>();
        Date today = new Date();
        DateTime start = DateUtil.offsetDay(today, -7);
        List<String> xList = DateUtil.rangeToList(start, today, DateField.DAY_OF_YEAR).stream().map(DateUtil::formatDate).toList();
        List<Comment> comments = commentService.selectAll(new Comment());
        map.put("xAxis", xList);
        for (String date : xList) {
            yList.add(comments.stream().filter(x -> x.getTime().contains(date)).count());
        }
        map.put("yAxis", yList);
        return Result.success(map);
    }
}
