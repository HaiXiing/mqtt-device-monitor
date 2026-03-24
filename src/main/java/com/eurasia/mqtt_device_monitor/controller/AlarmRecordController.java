package com.eurasia.mqtt_device_monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eurasia.mqtt_device_monitor.entity.AlarmRecord;
import com.eurasia.mqtt_device_monitor.mapper.AlarmRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarm-record")
@CrossOrigin // 🌟 依然别忘了允许前端跨域
public class AlarmRecordController {

    @Autowired
    private AlarmRecordMapper alarmRecordMapper;

    /**
     * 查询最新的 50 条历史报警记录
     */
    @GetMapping("/history")
    public List<AlarmRecord> getAlarmHistory() {
        QueryWrapper<AlarmRecord> queryWrapper = new QueryWrapper<>();
        // 按照报警时间倒序排列
        queryWrapper.orderByDesc("create_time").last("limit 50");
        return alarmRecordMapper.selectList(queryWrapper);
    }

    // ... 原有代码保留 ...

    @PostMapping("/process/{id}")
    public String processAlarm(@PathVariable Long id) {
        AlarmRecord record = new AlarmRecord();
        record.setId(id);
        record.setStatus(1); // 1表示已处理
        alarmRecordMapper.updateById(record);
        return "success";
    }
}

