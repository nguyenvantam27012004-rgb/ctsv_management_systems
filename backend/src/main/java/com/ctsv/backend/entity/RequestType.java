package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "request_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_code", length = 150)
    private String typeCode;
}
