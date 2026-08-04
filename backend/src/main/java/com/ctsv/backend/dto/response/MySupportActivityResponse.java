package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MySupportActivityResponse {
    private Long id;
    private String title;
    private String location;
}
