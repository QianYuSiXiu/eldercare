package com.example.eldercare.ai.service.impl;

import com.example.eldercare.ai.exception.AiServiceException;
import com.example.eldercare.ai.model.AIHealthAdviceVO;
import com.example.eldercare.ai.model.AIAnalysisResponse;
import com.example.eldercare.ai.model.HealthProfileDTO;
import com.example.eldercare.ai.prompt.AnalysisPrompt;
import com.example.eldercare.ai.prompt.HealthPrompt;
import com.example.eldercare.ai.service.AIHealthService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.vo.HealthTrendVO;
import com.example.eldercare.entity.HealthRecord;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.HealthRecordMapper;
import com.example.eldercare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.StringJoiner;

/**
 * AI 健康业务实现
 * <p>
 * 整合 UserMapper + HealthRecordMapper 组装健康画像，
 * 再调用模型生成健康建议 / 趋势分析。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIHealthServiceImpl implements AIHealthService {

    private final ChatClient chatClient;
    private final UserMapper userMapper;
    private final HealthRecordMapper healthRecordMapper;

    @Override
    public HealthProfileDTO buildProfile() {
        Long userId = requireUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new AiServiceException(ResultCode.USER_NOT_EXIST, "用户不存在");
        }
        HealthRecord latest = healthRecordMapper.selectLatestByUserId(userId);

        HealthProfileDTO.HealthProfileDTOBuilder builder = HealthProfileDTO.builder();
        builder.name(user.getRealName());
        builder.gender(user.getGender());
        builder.height(user.getHeight());
        builder.age(calcAge(user));
        if (latest != null) {
            builder.weight(latest.getWeight());
            builder.bmi(latest.getBmi());
            builder.systolic(latest.getSystolic());
            builder.diastolic(latest.getDiastolic());
            builder.bloodSugar(latest.getBloodSugar());
            builder.heartRate(latest.getHeartRate());
            builder.memo(latest.getMemo());
        }
        return builder.build();
    }

    @Override
    public AIHealthAdviceVO generateAdvice() {
        HealthProfileDTO profile = buildProfile();
        String prompt = HealthPrompt.buildAdvicePrompt(profile);
        String content;
        try {
            content = chatClient.prompt()
                    .system(HealthPrompt.ADVICE_ROLE)
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI 健康建议生成失败: {}", e.getMessage(), e);
            throw new AiServiceException(ResultCode.INTERNAL_SERVER_ERROR, "AI 健康建议生成失败，请稍后再试");
        }
        return AIHealthAdviceVO.builder().content(content).build();
    }

    @Override
    public AIAnalysisResponse analyzeTrend() {
        Long userId = requireUserId();
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusMonths(6);
        List<HealthTrendVO> trends = healthRecordMapper.selectTrend(userId, startTime, endTime);

        if (trends == null || trends.isEmpty()) {
            throw new AiServiceException(ResultCode.BAD_REQUEST, "暂无足够的健康数据用于趋势分析");
        }

        StringJoiner joiner = new StringJoiner("；");
        for (HealthTrendVO t : trends) {
            if (t.getIndicator() == null) {
                continue;
            }
            joiner.add(displayName(t.getIndicator()) + "：平均 " + t.getAverage()
                    + "，最高 " + t.getMax() + "，最低 " + t.getMin());
        }
        String prompt = AnalysisPrompt.buildTrendPrompt(joiner.toString());
        String content;
        try {
            content = chatClient.prompt()
                    .system(AnalysisPrompt.TREND_ROLE)
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI 趋势分析失败: {}", e.getMessage(), e);
            throw new AiServiceException(ResultCode.INTERNAL_SERVER_ERROR, "AI 趋势分析失败，请稍后再试");
        }
        return AIAnalysisResponse.builder().content(content).build();
    }

    // ==================== 私有辅助 ====================

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new AiServiceException(ResultCode.UNAUTHORIZED, "未登录或登录已过期");
        }
        return userId;
    }

    /** 根据出生日期计算年龄，出生日期缺失时返回 null */
    private Integer calcAge(User user) {
        if (user.getBirthDate() == null) {
            return null;
        }
        return Period.between(user.getBirthDate(), java.time.LocalDate.now()).getYears();
    }

    private String displayName(String indicator) {
        return switch (indicator) {
            case "systolic" -> "收缩压";
            case "diastolic" -> "舒张压";
            case "bloodSugar" -> "血糖";
            case "heartRate" -> "心率";
            case "weight" -> "体重";
            case "bmi" -> "BMI";
            default -> indicator;
        };
    }
}
