package com.eurasia.mqtt_device_monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("device_data")
public class DeviceData {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String deviceId;
    private Double temperature;
    private Double vibration;
    private Date createTime;
    private Double speed;
    private Double current;   // 运行电流
    private Double voltage;   // 工作电压
    private Double pressure;  // 系统压力
    private Double power;     // 电机功率
}