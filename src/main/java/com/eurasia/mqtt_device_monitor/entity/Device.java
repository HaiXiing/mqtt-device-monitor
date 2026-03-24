package com.eurasia.mqtt_device_monitor.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("device")
public class Device {
    @TableId
    private String id;
    private String name;
    private Integer status;
}