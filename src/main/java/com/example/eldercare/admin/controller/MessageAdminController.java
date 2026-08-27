package com.example.eldercare.admin.controller;


import com.example.eldercare.admin.dto.MessageBatchSendDTO;
import com.example.eldercare.admin.dto.MessageQueryDTO;
import com.example.eldercare.admin.dto.MessageSendDTO;
import com.example.eldercare.admin.service.MessageAdminService;
import com.example.eldercare.admin.vo.MessageAdminVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 消息发送控制层
 * */
@RestController
@RequestMapping("/api/admin/message")
@RequiredArgsConstructor
@RequireRole({RoleEnum.ADMIN})
public class MessageAdminController {
    private final MessageAdminService messageService;
    @GetMapping
    public Result<PageResult<MessageAdminVO>> page(@Valid MessageQueryDTO query) {
        return Result.success(messageService.page(query));
    }

    @PostMapping
    public Result<Void> send(@Valid @RequestBody MessageSendDTO dto) {
        messageService.send(dto);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<Void> batchSend(@Valid @RequestBody MessageBatchSendDTO dto) {
        messageService.batchSend(dto);
        return Result.success();
    }

}
