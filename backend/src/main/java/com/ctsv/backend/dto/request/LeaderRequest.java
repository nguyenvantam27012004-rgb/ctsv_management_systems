package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class LeaderRequest {
    private Long targetStaffId;
    private List<Long> memberIds;
}
