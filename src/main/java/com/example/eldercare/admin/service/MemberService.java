package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.AdjustPointsDTO;
import com.example.eldercare.admin.dto.MemberQueryDTO;
import com.example.eldercare.admin.dto.ResetMemberPasswordDTO;
import com.example.eldercare.admin.dto.UpdateMemberLevelDTO;
import com.example.eldercare.admin.vo.MemberDetailVO;
import com.example.eldercare.admin.vo.MemberVO;
import com.example.eldercare.core.common.PageResult;

/**
 * 目标：
 * 1. 使用 `PageHelper` 驱动物理分页。
 * 2. 调用 `PointService.addPoints` / `PointService.consume` 完成合规调账。
 * 3. 调用 `PasswordUtil.encode` 完成管理员重置密码，并联动 Redis 黑名单强制失效旧 Token。
 * */
public interface MemberService {
    /** 分页多条件查询会员列表 */
    PageResult<MemberVO> listMember(MemberQueryDTO queryDTO);

    /** 新增会员 */
    void createMember(com.example.eldercare.admin.dto.CreateMemberDTO dto);

    /** 获取会员全部资料（涵盖基本资料，近期健康与预约等）*/
    MemberDetailVO getMemberDetail(Long memberId);

    /** 启用会员账号 */
    void enableMember(Long memberId);
    /** 禁用会员账号 */
    void disableMember(Long memberId);

    /** 调整会员等级 */
    void updateMemberLevel(Long memberId, UpdateMemberLevelDTO dto);

    /** 管理员手动调账会员积分 (纳入 point_transaction 流水对账) */
    void adjustPoints(Long memberId, AdjustPointsDTO dto);

    /** 重置会员密码 (BCrypt 加密 + 强制原登录态下线) */
    void resetPassword(Long memberId, ResetMemberPasswordDTO dto);
}
