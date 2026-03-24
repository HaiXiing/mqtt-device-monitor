package com.eurasia.mqtt_device_monitor.controller;

import com.eurasia.mqtt_device_monitor.entity.AlarmRule;
import com.eurasia.mqtt_device_monitor.mapper.AlarmRuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarm-rule")
@CrossOrigin // 允许跨域
public class AlarmRuleController {

    @Autowired
    private AlarmRuleMapper alarmRuleMapper;

    /**
     * 1. 获取当前所有的报警规则
     */
    @GetMapping("/list")
    public List<AlarmRule> getRuleList() {
        return alarmRuleMapper.selectList(null);
    }

    /**
     * 2. 修改报警规则 (前端传回修改后的 JSON)
     */
    @PostMapping("/update")
    public String updateRule(@RequestBody AlarmRule rule) {
        // 根据传入的 ID 更新数据库中的规则
        alarmRuleMapper.updateById(rule);
        return "success";
    }

    // ... 原有的 list 和 update 接口保留 ...

    /**
     * 3. 新增报警规则
     */
    @PostMapping("/add")
    public String addRule(@RequestBody AlarmRule rule) {
        alarmRuleMapper.insert(rule);
        return "success";
    }

    /**
     * 4. 删除报警规则
     */
    @DeleteMapping("/delete/{id}")
    public String deleteRule(@PathVariable Integer id) {
        alarmRuleMapper.deleteById(id);
        return "success";
    }
}