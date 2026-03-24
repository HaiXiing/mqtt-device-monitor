package com.eurasia.mqtt_device_monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eurasia.mqtt_device_monitor.entity.DeviceData;
import com.eurasia.mqtt_device_monitor.mapper.DeviceDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/device-data")
@CrossOrigin // 🌟 极其重要：允许前端 Vue 跨域请求我们后端的接口
public class DeviceDataController {

    @Autowired
    private DeviceDataMapper deviceDataMapper;

    /**
     * 查询最新的 50 条历史数据
     */
    @GetMapping("/history")
    public List<DeviceData> getHistoryData() {
        QueryWrapper<DeviceData> queryWrapper = new QueryWrapper<>();
        // 按照时间倒序排列，取最新的 50 条
        queryWrapper.orderByDesc("create_time").last("limit 50");
        return deviceDataMapper.selectList(queryWrapper);
    }
}