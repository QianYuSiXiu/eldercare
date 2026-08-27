package com.example.eldercare.core.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * 统一分页数据响应结构
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数*/
    private Long total;
    /** 当前页数据列表*/
    private List<T> list;
    /** 当前页码*/
    private Integer pageNum;
    /** 每页条数*/
    private Integer pageSize;
    /** 总页数 */
    private Integer pages;
}