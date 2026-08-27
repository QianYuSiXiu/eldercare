package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.ProfileService;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.PointTransactionVO;
import com.example.eldercare.entity.PointTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/member/points")
@RequiredArgsConstructor
public class PointController {
    private final ProfileService profileService;

    /** 查询当前登陆用户的积分流水明细列表
     * GET http://127.0.0.1:8080/api/member/points
     * */
    @GetMapping
    public Result<List<PointTransactionVO>> listMyPoints(){
        Long userId = UserContext.getUserId();
        if(userId == null) throw new BusinessException(ResultCode.UNAUTHORIZED);

        // 从 PointService 查询流水实体列表
        List<PointTransaction> list = profileService.listTransactions(userId);

        // 转换为VO，脱敏与规范展示
        List<PointTransactionVO> voList = list.stream().map(item->{
                PointTransactionVO vo = new PointTransactionVO();
                BeanUtils.copyProperties(item, vo);
                return vo;
            }).toList();
        return Result.success(voList);
    }

}
