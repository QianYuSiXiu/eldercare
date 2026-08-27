package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.AdjustPointsDTO;
import com.example.eldercare.admin.dto.CreateMemberDTO;
import com.example.eldercare.admin.dto.MemberQueryDTO;
import com.example.eldercare.admin.dto.ResetMemberPasswordDTO;
import com.example.eldercare.admin.dto.UpdateMemberLevelDTO;
import com.example.eldercare.admin.service.MemberService;
import com.example.eldercare.admin.vo.MemberDetailVO;
import com.example.eldercare.admin.vo.MemberVO;
import com.example.eldercare.api.service.PointService;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.enums.PointTypeEnum;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.util.PasswordUtil;
import com.example.eldercare.core.vo.AppointmentVO;
import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.entity.HealthRecord;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j // 日志注解
@Service // 服务层注解
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final AdminMemberMapper adminMemberMapper;     // 管理端管理会员
    private final UserMapper userMapper;                   // 用户
    private final HealthRecordMapper healthRecordMapper;   // 健康记录
    private final AppointmentMapper appointmentMapper;     // 预约
    private final RefreshTokenMapper refreshTokenMapper;   // 刷新令牌
    private final PointService pointService;               // 积分服务
    private final RedisTemplate<String, Object> redisTemplate; // Redis模板


    @Override
    public PageResult<MemberVO> listMember(MemberQueryDTO queryDTO) {
        int pageNum =  (queryDTO.getPageNum() == null
                || queryDTO.getPageNum() < 1)
                ? 1 : queryDTO.getPageNum();
        int pageSize = (queryDTO.getPageSize() == null
                || queryDTO.getPageSize() < 1)
                ? 10 : Math.min(queryDTO.getPageSize(), 100);
        // 1. 开启PageHelper 物理分页
        PageHelper.startPage(pageNum, pageSize);
        // 2. 执行多条件检索SQL
        List<User> userList = adminMemberMapper.selectMembers(
                queryDTO.getPhone(),
                queryDTO.getRealName(),
                queryDTO.getMemberLevel(),
                queryDTO.getStatus()
        );
        // 3. 封装分页元数据
        PageInfo<User> pageInfo = new PageInfo<>(userList);
        // 4. Entity转VO，做脱敏处理
        List<MemberVO> voList = userList.stream().map(user -> {
            MemberVO vo = new MemberVO();
            BeanUtils.copyProperties(user, vo);
            return vo;
        }).toList();

        return new PageResult<>(
                pageInfo.getTotal(),
                voList,
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getPages()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createMember(CreateMemberDTO dto) {
        if (dto == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "会员信息不能为空");
        }

        String phone = dto.getPhone();
        if (userMapper.selectByPhone(phone) != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST, "该手机号已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender() == null || dto.getGender().isBlank() ? "男" : dto.getGender());
        user.setMemberLevel(dto.getMemberLevel() == null || dto.getMemberLevel().isBlank() ? "普通会员" : dto.getMemberLevel());
        user.setPoints(0);
        user.setStatus("ACTIVE");
        user.setRole("MEMBER");
        user.setAvatar(dto.getAvatar() == null || dto.getAvatar().isBlank() ? "/img/default-avatar.png" : dto.getAvatar());

        int rows = userMapper.insert(user);
        if (rows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "会员创建失败");
        }

        log.info("管理员新增会员成功: phone={}, realName={}", phone, dto.getRealName());
    }

    @Override
    public MemberDetailVO getMemberDetail(Long memberId) {
        // 1. 获取会员基本信息
        User user = checkAndGetMember(memberId);
        MemberVO memberVO = new MemberVO();
        BeanUtils.copyProperties(user, memberVO);

        // 2. 获取会员最近健康记录
        List<HealthRecord> healthRecords =
                healthRecordMapper.selectByUserId(memberId);
        List<HealthRecordVO> healthVOList = healthRecords.stream().
                map(record -> {
            HealthRecordVO vo = new HealthRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        }).toList();

        // 3. 获取会员体检预约记录
        List<AppointmentVO> appointmentVOList =
                appointmentMapper.selectMyAppointments(memberId);
        MemberDetailVO detailVO = new MemberDetailVO();
        detailVO.setMemberInfo(memberVO);
        detailVO.setRecentHealthRecords(healthVOList);
        detailVO.setRecentAppointments(appointmentVOList);

        return detailVO;
    }

    @Override
    public void enableMember(Long memberId) {
        checkAndGetMember(memberId);
        int rows = adminMemberMapper.
                updateStatus(memberId, "启用");
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "会员账号启用失败");
        }
        log.info("管理员启用了会员账号: memberId={}", memberId);
    }

    @Override
    public void disableMember(Long memberId) {
        checkAndGetMember(memberId);
        int rows = adminMemberMapper.updateStatus(memberId, "禁用");
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "会员账号禁用失败");
        }
        // 强制踢该会员下线：清理 RefreshToken 与设置用户黑名单
        refreshTokenMapper.deleteByUserId(memberId);
        redisTemplate.opsForValue().set(
                "jwt:blacklist:user:"
                        + memberId, "1", 7, TimeUnit.DAYS);
        log.info("管理员禁用了会员账号并强制踢下线: memberId={}", memberId);

    }

    @Override
    public void updateMemberLevel(Long memberId, UpdateMemberLevelDTO dto) {
        checkAndGetMember(memberId);
        int rows = adminMemberMapper.updateMemberLevel(memberId, dto.getMemberLevel());
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "会员等级更新失败");
        }
        log.info("管理员调整了会员等级: memberId={}, " +
                "newLevel={}", memberId, dto.getMemberLevel());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustPoints(Long memberId, AdjustPointsDTO dto) {
        checkAndGetMember(memberId);
        int amount = dto.getAmount();

        if (amount == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "积分调整额度不能为 0");
        }

        if (amount > 0) {
            // 调增：写入 1 年有效期的正向流水并原子加余额
            pointService.addPoints(memberId, amount,
                    PointTypeEnum.ADMIN_INCREASE,
                    dto.getDescription(), null);
        } else {
            // 调减：按 FIFO 扣减批次并原子减余额
            pointService.consume(memberId, Math.abs(amount), "管理员扣减", null, dto.getDescription());
        }

        log.info("管理员调整了会员积分: memberId={}, amount={}, reason={}", memberId, amount, dto.getDescription());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long memberId, ResetMemberPasswordDTO dto) {
        checkAndGetMember(memberId);

        // 1. BCrypt 加密新密码
        String encodedPassword = PasswordUtil.encode(dto.getNewPassword());
        int rows = userMapper.updatePassword(memberId, encodedPassword);
        if (rows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "重置密码失败");
        }

        // 2. 强制作废该会员所有的已登录设备（删除 RefreshToken 并设置 Redis 用户黑名单）
        refreshTokenMapper.deleteByUserId(memberId);
        redisTemplate.opsForValue().set("jwt:blacklist:user:" + memberId, "1", 7, TimeUnit.DAYS);

        log.info("管理员重置了会员密码并强制所有端下线: memberId={}", memberId);
    }




    private User checkAndGetMember(Long memberId) {
        User user = userMapper.selectById(memberId);
        if (user == null || !"MEMBER".equalsIgnoreCase(user.getRole())) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "会员不存在");
        }
        return user;
    }
}
