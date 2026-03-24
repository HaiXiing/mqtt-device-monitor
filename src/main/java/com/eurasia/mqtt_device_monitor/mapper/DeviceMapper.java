package com.eurasia.mqtt_device_monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eurasia.mqtt_device_monitor.entity.Device;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceMapper extends BaseMapper<Device> {
}