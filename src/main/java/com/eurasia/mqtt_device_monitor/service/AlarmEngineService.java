package com.eurasia.mqtt_device_monitor.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eurasia.mqtt_device_monitor.entity.AlarmRecord;
import com.eurasia.mqtt_device_monitor.entity.AlarmRule;
import com.eurasia.mqtt_device_monitor.entity.DeviceData;
import com.eurasia.mqtt_device_monitor.mapper.AlarmRecordMapper;
import com.eurasia.mqtt_device_monitor.mapper.AlarmRuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmEngineService {

    @Autowired
    private AlarmRuleMapper alarmRuleMapper;

    @Autowired
    private AlarmRecordMapper alarmRecordMapper;

    /**
     * 核心报警引擎：处理实时设备数据，匹配数据库动态规则
     * @param deviceData 从 MQTT 接收到的最新数据
     * @return 触发的报警记录对象（如果没有报警，返回 null）
     */
    public AlarmRecord checkAlarm(DeviceData deviceData) {
        if (deviceData == null || deviceData.getDeviceId() == null) {
            return null;
        }

        // 1. 从数据库中查询当前设备配置的所有报警规则
        QueryWrapper<AlarmRule> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_id", deviceData.getDeviceId());
        List<AlarmRule> ruleList = alarmRuleMapper.selectList(queryWrapper);

        // 如果该设备没有配置任何规则，直接放行
        if (ruleList == null || ruleList.isEmpty()) {
            return null;
        }

        // 2. 遍历规则进行逐一比对
        for (AlarmRule rule : ruleList) {
            boolean isTriggered = false;
            Double currentValue = null;
            String alarmMsg = "";

            // (1) 🌟 核心动态逻辑：根据规则表里的 param 字段，提取设备上传的对应数值
            switch (rule.getParam()) {
                case "temperature":
                    currentValue = deviceData.getTemperature();
                    alarmMsg = "温度阈值超标";
                    break;
                case "speed":
                    currentValue = deviceData.getSpeed();
                    alarmMsg = "主轴转速异常";
                    break;
                case "vibration":
                    currentValue = deviceData.getVibration();
                    alarmMsg = "机体振动过高";
                    break;
                case "current":
                    currentValue = deviceData.getCurrent();
                    alarmMsg = "运行电流异常";
                    break;
                case "voltage":
                    currentValue = deviceData.getVoltage();
                    alarmMsg = "工作电压偏离";
                    break;
                case "pressure":
                    currentValue = deviceData.getPressure();
                    alarmMsg = "系统液压/气压异常";
                    break;
                case "power":
                    currentValue = deviceData.getPower();
                    alarmMsg = "电机输出功率超限";
                    break;
                default:
                    System.out.println("未知参数类型: " + rule);
                    break;
            }

            // (2) 🌟 进行阈值判断 (包含 > 和 < 两种动态操作符)
            if (currentValue != null) {
                if (">".equals(rule.getOperator()) && currentValue > rule.getThreshold()) {
                    isTriggered = true;
                } else if ("<".equals(rule.getOperator()) && currentValue < rule.getThreshold()) {
                    isTriggered = true;
                }
            }

            // (3) 如果触发了报警，则生成并保存报警记录，然后终止循环
            if (isTriggered) {
                AlarmRecord record = new AlarmRecord();
                record.setDeviceId(deviceData.getDeviceId());
                record.setAlarmType(alarmMsg);
                record.setAlarmValue(currentValue);
                record.setStatus(0); // 0 代表紧急待处理

                // 存入 MySQL 数据库
                alarmRecordMapper.insert(record);

                // 返回这个生成的记录，交给外层的 MQTT 接收类去推送 WebSocket
                return record;
            }
        }

        // 全部规则都未触发，返回安全 (null)
        return null;
    }

}