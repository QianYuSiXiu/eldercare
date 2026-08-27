package com.example.eldercare.mapper;

import com.example.eldercare.admin.dto.ActivityCreateDTO;
import com.example.eldercare.admin.dto.ActivityUpdateDTO;
import com.example.eldercare.admin.vo.ActivityRegistrationVO;
import com.example.eldercare.entity.CommunityActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理端活动持久层接口
 * 复用项目已有的 `CommunityActivity`
 * 实体类，提供列表查询、新增、修改、逻辑删除以及报名名单关联查询
 * */
@Mapper
public interface AdminActivityMapper {

    List<CommunityActivity> selectList();

    CommunityActivity selectById(
            @Param("id") Long id
    );

    int insert(
            @Param("dto") ActivityCreateDTO dto
    );

    int update(
            @Param("id") Long id,
            @Param("dto") ActivityUpdateDTO dto
    );

    int delete(
            @Param("id") Long id
    );

    List<ActivityRegistrationVO> selectRegistrations(
            @Param("activityId") Long activityId
    );
}