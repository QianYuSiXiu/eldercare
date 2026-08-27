package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.service.ReportStorageService;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 解决方案：转换为「项目绝对路径」并采用标准 NIO 流保存
 * 我们把路径解析改为 System.getProperty("user.dir") 绝对路径定位，
 * 并使用 Java 原生 Files.copy 进行流传输，彻底摆脱 Tomcat 临时工作目录的干扰！
 *
 * */
@Service
public class LocalReportStorageServiceImpl implements ReportStorageService {

    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024L; // 20MB
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    @Override
    public String store(MultipartFile file) {
        // 1. 基础非空校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "报告文件不能为空");
        }

        // 2. 文件大小上限校验 (20MB)
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "报告文件大小不能超过 20MB");
        }

        // 3. 文件格式白名单校验 (仅允许 PDF)
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "体检报告必须为 PDF 格式文件");
        }

        // 4. 计算当前项目根目录下的绝对物理存储路径
        String month = LocalDate.now().format(MONTH_FORMAT);
        String projectRoot = System.getProperty("user.dir"); // 获取项目实际根目录
        Path targetDir = Paths.get(projectRoot, "data", "upload", "report", month);

        try {
            // 5. 确保项目绝对路径多级目录创建成功
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // 6. 生成唯一文件名 (UUID.pdf)
            String filename = UUID.randomUUID().toString().replace("-", "") + ".pdf";
            Path targetFile = targetDir.resolve(filename);

            // 7. 使用标准 Java NIO 传输文件流，避免 Tomcat 相对路径偏移
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // 8. 返回给数据库保存的标准化相对路径 (如: report/202608/xxx.pdf)
            return "report/" + month + "/" + filename;

        } catch (IOException e) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "体检报告物理落盘失败: " + e.getMessage());
        }
    }
}