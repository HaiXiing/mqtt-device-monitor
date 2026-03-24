package com.eurasia.mqtt_device_monitor.service;

import com.alibaba.fastjson2.JSON;
import com.eurasia.mqtt_device_monitor.entity.AlarmRecord;
import com.eurasia.mqtt_device_monitor.entity.DeviceData;
import com.eurasia.mqtt_device_monitor.mapper.DeviceDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class MqttMessageService {

    // 注入我们之前写好的 Mapper，用于操作数据库
    @Autowired
    private DeviceDataMapper deviceDataMapper;

    // 把报警引擎注入进来
    @Autowired
    private AlarmEngineService alarmEngineService;

    /**
     * 处理接收到的 MQTT 消息
     */
    public void processMessage(String topic, String payload) {
        log.info("⚡ 接收到 MQTT 消息 - 主题: {}, 内容: {}", topic, payload);

        try {
            // 1. 使用 FastJson2 将 JSON 字符串转换为 Java 对象
            DeviceData data = JSON.parseObject(payload, DeviceData.class);

            // 2. 补充当前时间作为数据的创建时间
            data.setCreateTime(new Date());

            // 3. 存入 MySQL 数据库
            deviceDataMapper.insert(data);
            log.info("✅ 数据已成功存入数据库，设备ID: {}", data.getDeviceId());

            // 4. 将接收到的最新正常数据，推给前端画折线图
            com.eurasia.mqtt_device_monitor.websocket.WebSocketServer.broadcast(payload);

            // 5. 【核心修复】调用报警引擎真正的处理方法 checkAlarm，获取判定结果
            AlarmRecord triggeredAlarm = alarmEngineService.checkAlarm(data);

            // 6. 如果检测结果不为空，说明触发了报警规则！
            if (triggeredAlarm != null) {
                log.warn("🚨 触发报警！设备：{}，原因：{}", triggeredAlarm.getDeviceId(), triggeredAlarm.getAlarmType());

                // 组装前端弹窗需要的 JSON 格式：{"type":"ALARM", "msg":"..."}
                String alarmJson = String.format("{\"type\":\"ALARM\", \"msg\":\"设备 %s 发生 %s，当前值: %.2f\"}",
                        triggeredAlarm.getDeviceId(),
                        triggeredAlarm.getAlarmType(),
                        triggeredAlarm.getAlarmValue());

                // 立即通过 WebSocket 将报警专属 JSON 推送给前端大屏
                com.eurasia.mqtt_device_monitor.websocket.WebSocketServer.broadcast(alarmJson);
            }

        } catch (Exception e) {
            log.error("❌ 处理 MQTT 消息失败，请检查 JSON 格式是否正确。消息内容: {}", payload, e);
        }
    }
}