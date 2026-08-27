package com.example.eldercare.mapper;

import com.example.eldercare.admin.dto.MessageQueryDTO;
import com.example.eldercare.admin.dto.MessageSendDTO;
import com.example.eldercare.admin.vo.MessageAdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息管理模块
 * 消息管理持久层接口
 * */
@Mapper
public interface AdminMessageMapper {

    List<MessageAdminVO> selectPage(MessageQueryDTO query);

    int insert(MessageSendDTO dto);

    /** 批量插入消息 */
    int batchInsert(
            @Param("userIds") List<Long> userIds,
            @Param("title") String title,
            @Param("content") String content,
            @Param("type") String type
    );
}