package com.example.eldercare.admin.vo;

import com.example.eldercare.core.vo.AppointmentVO;
import com.example.eldercare.core.vo.HealthRecordVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/** 会员详情全景聚合
 *  包含会员所有信息
 *  整合基本资料，健康记录，预约记录
 * */
@Data
public class MemberDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private MemberVO memberInfo;
    private List<HealthRecordVO> recentHealthRecords;
    private List<AppointmentVO> recentAppointments;
}
