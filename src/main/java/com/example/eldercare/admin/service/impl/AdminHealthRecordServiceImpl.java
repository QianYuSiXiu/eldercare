package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.service.AdminHealthRecordService;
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

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminHealthRecordServiceImpl implements AdminHealthRecordService {

    private final UserMapper userMapper;
    private final HealthRecordMapper healthRecordMapper;

    @Override
    public List<HealthRecordVO> listMemberHealthRecords(Long userid) {
        checkUserExists(userid);

        List<HealthRecord> records =
                healthRecordMapper.selectByUserId(userid);

        return records.stream().map(record -> {
            HealthRecordVO vo = new HealthRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        }).toList();
    }

    @Override
    public List<HealthTrendVO> getMemberHealthTrend(Long userid) {
        checkUserExists(userid);

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusMonths(6);

        return healthRecordMapper.selectTrend(
                userid, startTime, endTime
        );
    }

    private void checkUserExists(Long userId){
        User user = userMapper.selectById(userId);
        if(user == null) throw new BusinessException(
                ResultCode.USER_NOT_EXIST,"指定用户不存在");
    }
}
