package com.eurasia.mqtt_device_monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("alarm_rule")
public class AlarmRule {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String deviceId;
    private String param;      // 比如 "temperature"
    private Double threshold;  // 比如 80.0
    private String operator;   // 比如 ">"
}