package com.kvk.backend.dto.project;

import lombok.Data;

import java.util.List;

@Data
public class DesignUploadRequestDto {
    private List<Long> fileIds;
}
