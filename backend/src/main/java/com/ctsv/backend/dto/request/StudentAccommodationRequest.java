package com.ctsv.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentAccommodationRequest {
    private Long academicYearId;
    private String type;
    private String cityProvince;
    private String district;
    private String wardCommune;
    private String addressDetail;
    private String hostName;
    private String hostPhone;
}
