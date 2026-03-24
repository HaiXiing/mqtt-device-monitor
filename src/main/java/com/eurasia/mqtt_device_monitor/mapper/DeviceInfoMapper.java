package com.eurasia.mqtt_device_monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eurasia.mqtt_device_monitor.entity.DeviceInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceInfoMapper extends BaseMapper<DeviceInfo> {
}