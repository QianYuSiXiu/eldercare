package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.ActivityService;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.vo.ActivityRegistrationVO;
import com.example.eldercare.core.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/member/activities")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    /** 查询可报名活动列表*/
    @GetMapping
    public Result<List<ActivityVO>> list(){
        return Result.success(activityService.listActivities());
    }

    /** 查询我的活动 */
    @GetMapping("/my")
    public Result<List<ActivityRegistrationVO>> myActivities(){
        return Result.success(activityService.listMyActivities());
    }

    /** 查询活动详情 */
    @GetMapping("/{id}")
    public Result<ActivityVO> getDetail(@PathVariable("id") Long id){
        return Result.success(activityService.getActivity(id));
    }

    /** 报名活动 */
    @PostMapping("/{id}/registration")
    public Result<Void> register(@PathVariable("id") Long id){
        activityService.register(id);
        return Result.success();
    }

    /** 取消报名 */
    @DeleteMapping("/{id}/registration")
    public Result<Void> cancelRegistration(@PathVariable("id") Long id){
        activityService.cancelRegistration(id);
        return Result.success();
    }


}














