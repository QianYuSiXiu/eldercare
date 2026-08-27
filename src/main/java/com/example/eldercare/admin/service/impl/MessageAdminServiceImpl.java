package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.MessageBatchSendDTO;
import com.example.eldercare.admin.dto.MessageQueryDTO;
import com.example.eldercare.admin.dto.MessageSendDTO;
import com.example.eldercare.admin.service.MessageAdminService;
import com.example.eldercare.admin.vo.MessageAdminVO;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.mapper.AdminMessageMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息管理模块
 * */
@Service
@RequiredArgsConstructor
public class MessageAdminServiceImpl implements MessageAdminService {
    private final AdminMessageMapper messageMapper;

    /** 分页 */
    @Override
    public PageResult<MessageAdminVO> page(MessageQueryDTO query) {
        int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null ? 10 : Math.min(query.getPageSize(), 100);

        PageHelper.startPage(pageNum, pageSize);
        List<MessageAdminVO> list = messageMapper.selectPage(query);
        PageInfo<MessageAdminVO> pageInfo = new PageInfo<>(list);

        return new PageResult<>(
                pageInfo.getTotal(),
                list,
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getPages()
        );
    }

    /** 单条发送消息 */
    @Override
    public void send(MessageSendDTO dto) {
        int rows = messageMapper.insert(dto);
        if(rows != 1) throw new BusinessException(
                ResultCode.BAD_REQUEST, "消息发送失败"
        );
    }

    /** 批量发送消息 */
    @Override
    public void batchSend(MessageBatchSendDTO dto) {
        if(dto.getUserIds() == null || dto.getUserIds().isEmpty()){
            throw new BusinessException(
                    ResultCode.BAD_REQUEST, "接收用户列表不能为空"
            );
        }
        int rows = messageMapper.batchInsert(
                dto.getUserIds(),
                dto.getTitle(),
                dto.getContent(),
                dto.getType()
        );
        if (rows <= 0) throw new BusinessException(
                ResultCode.BAD_REQUEST, "批量发送消息发送失败"
        );
    }
}
