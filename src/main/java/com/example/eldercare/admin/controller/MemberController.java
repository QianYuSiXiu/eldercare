package com.example.eldercare.admin.controller;


import com.example.eldercare.admin.dto.AdjustPointsDTO;
import com.example.eldercare.admin.dto.CreateMemberDTO;
import com.example.eldercare.admin.dto.MemberQueryDTO;
import com.example.eldercare.admin.dto.ResetMemberPasswordDTO;
import com.example.eldercare.admin.dto.UpdateMemberLevelDTO;
import com.example.eldercare.admin.service.MemberService;
import com.example.eldercare.admin.vo.MemberDetailVO;
import com.example.eldercare.admin.vo.MemberVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.convert.PeriodUnit;
import org.springframework.web.bind.annotation.*;

/**
 * 管理断 会员的运营与权限控制器
 *  GET /api/admin/members?pageNum=1&pageSize=10&phone=138...
 * */
@RestController
@RequestMapping("/api/admin/members")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN)
public class MemberController {
    private final MemberService memberService;

    /** 分页检索会员列表 */
    @GetMapping
    public Result<PageResult<MemberVO>> list(MemberQueryDTO queryDTO){
        PageResult<MemberVO> pageResult = memberService.listMember(queryDTO);
        return Result.success(pageResult);
    }

    /** 新增会员 */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateMemberDTO dto) {
        memberService.createMember(dto);
        return Result.success("会员新增成功", null);
    }

    /**
     * 查询会员的所有信息
     * GET /api/admin/members/{id}
     * */
    @GetMapping("/{id}")
    public Result<MemberDetailVO> detail(@PathVariable("id") Long id){
        MemberDetailVO detailVO = memberService.getMemberDetail(id);
        return Result.success(detailVO);
    }

    /**
     * 启用会员账号
     * PUT /api/admin/members/{id}/enable
     * */
    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable("id")Long id){
        memberService.enableMember(id);
        return Result.success("会员账号已启用", null);
    }

    /**
     * 禁用会员账号并踢下线
     * PUT /api/admin/members/{id}/disable
     * */
    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable("id") Long id){
        memberService.disableMember(id);
        return Result.success("会员账号已禁用并强制下线",null);
    }

    /**
     * 调整会员等级
     *  PUT /api/admin/members/{id}/level
     * */
    @PutMapping("/{id}/level")
    public Result<Void> updateLevel(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateMemberLevelDTO dto
    ){
        memberService.updateMemberLevel(id,dto);
        return Result.success("会员调整等级成功",null);
    }

    /**
     * 人工调整积分（纳入对账流水体系）
     * PUT /api/admin/members/{id}/points
     * */
    @PutMapping("/{id}/points")
    public Result<Void> adjustPoints(
            @PathVariable("id") Long id,
            @Valid @RequestBody AdjustPointsDTO dto
            ){
        memberService.adjustPoints(id,dto);
        return Result.success("会员积分调整成功",null);
    }

    /**
     * 7. 重置会员密码并强制登出
     * PUT /api/admin/members/{id}/password
     */
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(
            @PathVariable("id") Long id,
            @Valid @RequestBody ResetMemberPasswordDTO dto) {
        memberService.resetPassword(id, dto);
        return Result.success("密码重置成功，已强制该用户下线", null);
    }

}
