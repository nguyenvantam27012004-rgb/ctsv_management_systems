package com.ctsv.backend.dto.request;

import lombok.Data;

@Data
public class AdministrativeSubmitRequest {
    private Long requestTypeId;
    private String title;
    private String reason;
    private String fileUrl;
}
