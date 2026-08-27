package com.example.eldercare.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PermissionResource {
    private Long id;
    private Long permissionId;
    private Long resourceId;
    private LocalDateTime createTime;
}
