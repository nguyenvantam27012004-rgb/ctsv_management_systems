package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminAccommodationResponse {
    private String studentCode;
    private String fullName;
    private String facultyName;
    private String classCode;
    private String type;
    private String fullAddress;
    private String hostName;
    private String hostPhone;
    private Timestamp updatedAt;
}
