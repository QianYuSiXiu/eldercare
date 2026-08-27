package com.example.eldercare.admin.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 实现文件存储从抽象
 * 最大 20MB、PDF 格式、按年月目录存储 `data/upload/report/yyyyMM/{uuid}.pdf
 * */
public interface ReportStorageService {
    /** 保存体检报告文件并返回相对存储路径 */
    String store(MultipartFile file);
}
