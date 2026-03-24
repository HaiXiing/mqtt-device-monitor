package com.eurasia.mqtt_device_monitor.controller;

import com.eurasia.mqtt_device_monitor.entity.DeviceInfo;
import com.eurasia.mqtt_device_monitor.mapper.DeviceInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/device")
@CrossOrigin
public class DeviceInfoController {

    @Autowired
    private DeviceInfoMapper deviceInfoMapper;

    @GetMapping("/list")
    public List<DeviceInfo> getDeviceList() {
        return deviceInfoMapper.selectList(null);
    }

    @PostMapping("/add")
    public String addDevice(@RequestBody DeviceInfo device) {
        deviceInfoMapper.insert(device);
        return "success";
    }

    @PostMapping("/update")
    public String updateDevice(@RequestBody DeviceInfo device) {
        deviceInfoMapper.updateById(device);
        return "success";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteDevice(@PathVariable Integer id) {
        deviceInfoMapper.deleteById(id);
        return "success";
    }
}