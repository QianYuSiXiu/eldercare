package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.HealthService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.HealthRecordCreateDTO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.core.vo.HealthTrendVO;
import com.example.eldercare.entity.HealthRecord;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.HealthRecordMapper;
import com.example.eldercare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康数据业务实现
 * */
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {
    private final HealthRecordMapper healthRecordMapper;
    private final UserMapper userMapper;


    @Override
    public void createHealthRecord(HealthRecordCreateDTO dto) {
        Long userId = UserContext.getUserId();
        if(userId == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 查询当前用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 获取用户身高
        BigDecimal height = user.getHeight();
        if (height == null || height.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请先完善个人身高信息");
        }
        HealthRecord record = new HealthRecord();
        // 当前用户Id从UserContext获取
        record.setUserId(userId);
        record.setSystolic(dto.getSystolic());
        record.setDiastolic(dto.getDiastolic());
        record.setBloodSugar(dto.getBloodSugar());
        record.setHeartRate(dto.getHeartRate());
        record.setWeight(dto.getWeight());
        record.setMemo(dto.getMemo());
        /**
         * BMI计算 = 体重(kg) / 身高(m)^2
         * 数据库中单位是cm，这里要先换成m
         * */
        if (dto.getWeight() != null) {
            BigDecimal heightMeter = height.divide(
                    BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal bmi = dto.getWeight().divide(
                    heightMeter.multiply(heightMeter), 2, RoundingMode.HALF_UP);
            record.setBmi(bmi);
        }
        // 前端没有提供记录时间时，使用服务器当前时间
        record.setRecordedTime(dto.getRecordedTime() != null
                        ? dto.getRecordedTime()
                        : LocalDateTime.now());
        int rows = healthRecordMapper.insert(record);
        if(rows != 1){
            throw new BusinessException(ResultCode.BAD_REQUEST, "健康记录保存失败");
        }
    }

    @Override
    public List<HealthRecordVO> listHealthRecords() {
        Long userId=UserContext.getUserId();
        if(userId == null ){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        List<HealthRecord> records = healthRecordMapper.selectByUserId(userId);
        return records.stream().map(record -> {
                    HealthRecordVO vo = new HealthRecordVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                }).toList();
    }

    @Override
    public List<HealthTrendVO> getHealthTrend() {
        Long userId = UserContext.getUserId();
        if(userId == null ){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusMonths(6);
        return healthRecordMapper.selectTrend(
                userId,
                startTime,
                endTime
        );
    }
}
