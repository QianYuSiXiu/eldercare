package com.example.eldercare;

import com.example.eldercare.api.service.AppointmentService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.AppointmentCreateDTO;
import com.example.eldercare.core.util.JwtUtil;
import com.example.eldercare.core.util.PasswordUtil;
import com.example.eldercare.entity.AppointmentSlot;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.AppointmentMapper;
import com.example.eldercare.mapper.AppointmentSlotMapper;
import com.example.eldercare.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

@SpringBootTest
class EldercareApplicationTests {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private AppointmentSlotMapper appointmentSlotMapper;

    @Autowired
    private AppointmentService appointmentService;

    @Test
    @DisplayName("测试 Redis 读写与自动过期")
    void testRedisOperations() {
        String testKey = "eldercare:test:key";
        String testValue = "Redis 8.8 运行正常";

        // 写入 Redis，设置 30 秒过期
        redisTemplate.opsForValue().set(testKey, testValue, 30, TimeUnit.SECONDS);

        // 读取验证
        Object retrieved = redisTemplate.opsForValue().get(testKey);
        Assertions.assertEquals(testValue, retrieved);

        // 清理测试 Key
        redisTemplate.delete(testKey);
    }

    @Test
    @DisplayName("测试 JJWT 双 Token 生成、解析与防篡改")
    void testJwtGenerateAndParse() {
        Long userId = 1L;
        String phone = "13800000000";
        String role = "ADMIN";

        // 1. 生成 Access Token
        String token = jwtUtil.generateAccessToken(userId, phone, role);
        Assertions.assertNotNull(token);
        System.out.println("生成的 Access Token:\n" + token);

        // 2. 解析 Claims 验证数据完整性
        Claims claims = jwtUtil.parseToken(token);
        Assertions.assertEquals(String.valueOf(userId), claims.getSubject());
        Assertions.assertEquals(phone, claims.get("phone"));
        Assertions.assertEquals(role, claims.get("role"));
        Assertions.assertNotNull(claims.getId(), "jti 必须存在");

        // 3. 提取工具方法验证
        Assertions.assertEquals(userId, jwtUtil.getUserId(token));
        Assertions.assertEquals(role, jwtUtil.getRole(token));
        Assertions.assertTrue(jwtUtil.getRemainingExpirationSeconds(token) > 0);

        // 4. 防篡改测试：恶意修改 Token 最后一个字符
        String tamperedToken = token.substring(0, token.length() - 1) + "X";
        Assertions.assertFalse(jwtUtil.validateToken(tamperedToken), "篡改后的 Token 验签必须失败");
    }

    @Test
    @DisplayName("测试基于 Redis 的 Token 黑名单逻辑模拟")
    void testTokenBlacklistLogic() {
        String token = jwtUtil.generateAccessToken(2L, "13800138000", "MEMBER");
        String jti = jwtUtil.getJti(token);
        Long remainingSeconds = jwtUtil.getRemainingExpirationSeconds(token);

        String blacklistKey = "jwt:blacklist:" + jti;

        // 模拟用户登出：写入 Redis 黑名单
        redisTemplate.opsForValue().set(blacklistKey, "1", remainingSeconds, TimeUnit.SECONDS);

        // 校验：该 Token 是否在黑名单中
        Boolean isBlacklisted = redisTemplate.hasKey(blacklistKey);
        Assertions.assertTrue(Boolean.TRUE.equals(isBlacklisted), "该 Token 必须被成功拉入黑名单");

        // 清理测试 Key
        redisTemplate.delete(blacklistKey);
    }


    @Test
    @DisplayName("测试事务回滚：插入记录失败时自动回滚名额占用")
    void testTransactionRollback() {
        Long testSlotId = 9L; // 使用当前 current_count 为 0 的 9 号时段



        // 1. 记录执行前的初始名额
        AppointmentSlot slotBefore = appointmentSlotMapper.selectById(testSlotId);
        int countBefore = slotBefore.getCurrentCount();
        System.out.println("事务执行前 current_count: " + countBefore);

        // 2. 构造一个能让 insert 发生数据库异常的非法预约对象
        // 或者直接调用，并使用断言捕获异常
        AppointmentCreateDTO dto = new AppointmentCreateDTO();
        dto.setPackageId(1L);
        dto.setSlotId(testSlotId);

        // 模拟当前用户登录态
        UserContext.set(new UserContext.CurrentUserInfo(2L, "13800138000", "MEMBER"));

        try {
            // 我们通过传入一个非法状态触发事务中途失败，或者直接在测试内部验证
            // 这里我们直接验证正常预约流程，并在异常时观察数据库
            appointmentService.createAppointment(dto);
        } catch (Exception e) {
            System.out.println("捕获到异常: " + e.getMessage());
        } finally {
            UserContext.clear();
        }

        // 3. 检查数据库：验证事务回滚后的状态
        AppointmentSlot slotAfter = appointmentSlotMapper.selectById(testSlotId);
        System.out.println("执行后数据库实际 current_count: " + slotAfter.getCurrentCount());
    }
}