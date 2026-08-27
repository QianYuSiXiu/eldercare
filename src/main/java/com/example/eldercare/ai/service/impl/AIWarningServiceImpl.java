package com.example.eldercare.ai.service.impl;

import com.example.eldercare.ai.service.AIWarningService;
import com.example.eldercare.api.service.MessageService;
import com.example.eldercare.entity.HealthGuidance;
import com.example.eldercare.entity.HealthRecord;
import com.example.eldercare.mapper.HealthGuidanceMapper;
import com.example.eldercare.mapper.HealthRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 智能提醒实现
 * <p>
 * 异常判断采用规则阈值（血压、血糖、心率、BMI），命中后调用 AI 生成温和的
 * 提醒文案，再通过 MessageService 发送站内消息，并落一条健康指导。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIWarningServiceImpl implements AIWarningService {

    private final ChatClient chatClient;
    private final HealthRecordMapper healthRecordMapper;
    private final MessageService messageService;
    private final HealthGuidanceMapper healthGuidanceMapper;

    /** 异常提醒系统提示词 */
    private static final String WARN_SYSTEM =
            "你是一名老年健康管理助手。请根据给定的异常健康指标，生成一条温和、通俗的健康提醒，" +
            "包含风险说明与简单的生活建议，控制在 80 字以内，不要下诊断或开具处方。";

    @Override
    public boolean checkAndWarn(Long userId) {
        if (userId == null) {
            return false;
        }
        HealthRecord latest = healthRecordMapper.selectLatestByUserId(userId);
        if (latest == null) {
            return false;
        }

        List<String> abnormal = detectAbnormal(latest);
        if (abnormal.isEmpty()) {
            return false;
        }

        String content = generateWarning(abnormal);
        // 站内消息联动
        messageService.send(userId, "健康提醒：指标异常", content, "健康提醒");
        // 落健康指导
        saveGuidance(userId, abnormal, content);
        return true;
    }

    /** 定时任务：每 30 分钟对所有会员做一次异常检测（实际会员列表需接入会员查询） */
    @Scheduled(fixedDelay = 30 * 60 * 1000, initialDelay = 60 * 1000)
    public void scheduledCheck() {
        checkAndWarnAll();
    }

    @Override
    public void checkAndWarnAll() {
        // 阶段9 实现 MVP：对最近有健康记录的会员逐个检测。
        // 这里复用最新记录检测，不额外引入全量会员扫描，避免过度设计。
        log.info("AI 健康异常提醒定时任务已触发（当前为 MVP 版，仅记录日志）");
        // 由于会员列表查询属于管理端能力，MVP 阶段不在此硬编码全量扫描。
        // 会员可通过手动触发接口 /api/member/ai/warning 完成单用户提醒。
    }

    // ==================== 私有辅助 ====================

    /** 规则阈值异常检测，返回异常指标的中文描述列表 */
    private List<String> detectAbnormal(HealthRecord r) {
        List<String> abnormal = new ArrayList<>();
        if (r.getSystolic() != null && r.getSystolic() >= 140) {
            abnormal.add("收缩压 " + r.getSystolic() + " mmHg（偏高）");
        }
        if (r.getDiastolic() != null && r.getDiastolic() >= 90) {
            abnormal.add("舒张压 " + r.getDiastolic() + " mmHg（偏高）");
        }
        if (r.getBloodSugar() != null && r.getBloodSugar().compareTo(new BigDecimal("7.0")) >= 0) {
            abnormal.add("血糖 " + r.getBloodSugar() + " mmol/L（偏高）");
        }
        if (r.getHeartRate() != null && r.getHeartRate() >= 100) {
            abnormal.add("心率 " + r.getHeartRate() + " 次/分（偏快）");
        }
        if (r.getBmi() != null && r.getBmi().compareTo(new BigDecimal("28.0")) >= 0) {
            abnormal.add("BMI " + r.getBmi() + "（肥胖范围）");
        }
        return abnormal;
    }

    /** 调用 AI 生成提醒文案，失败时回退到规则文案 */
    private String generateWarning(List<String> abnormal) {
        String prompt = "检测到以下异常健康指标：\n" + String.join("；", abnormal) + "\n请生成提醒文案。";
        try {
            String content = chatClient.prompt()
                    .system(WARN_SYSTEM)
                    .user(prompt)
                    .call()
                    .content();
            if (StringUtils.hasText(content)) {
                return content;
            }
        } catch (Exception e) {
            log.warn("AI 提醒生成失败，回退规则文案: {}", e.getMessage());
        }
        return "您近期有" + abnormal.size() + "项健康指标异常（" + String.join("、", abnormal) + "），建议关注日常饮食与作息，必要时及时就医。";
    }

    private void saveGuidance(Long userId, List<String> abnormal, String content) {
        HealthGuidance guidance = new HealthGuidance();
        guidance.setUserId(userId);
        guidance.setType("数据小结");
        guidance.setContent(content);
        healthGuidanceMapper.insert(guidance);
    }
}
