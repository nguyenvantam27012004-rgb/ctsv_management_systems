package com.ctsv.backend.dto.request;

import com.ctsv.backend.entity.AccommodationHistory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentAccommodationRequest {
    private Long academicYearId;
    private AccommodationHistory.AccommodationType type;
    private String cityProvince;
    private String district;
    private String wardCommune;
    private String addressDetail;
    private String hostName;
    private String hostPhone;
}
