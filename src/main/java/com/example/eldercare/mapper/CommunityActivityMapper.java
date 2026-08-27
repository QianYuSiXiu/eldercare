package com.example.eldercare.mapper;

import com.example.eldercare.entity.CommunityActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommunityActivityMapper {
    /** 查询报名中的活动列表 */
    List<CommunityActivity> selectAvailableActivities();

    /** 根据ID查询活动     */
    CommunityActivity selectById(@Param("id") Long id);

    /** 原子增加活动报名人数
     * return
     *   0 -- 成功
     *   1 -- 失败
     * */
    int incrementParticipants(@Param("id") Long id);

    /** 原子减少活动报名人数 */
    int decrementParticipants(@Param("id") Long id);

}
