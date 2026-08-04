package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
@Getter
@Setter
public class QuizRequest {
    private String title;
    private String description;
    private Integer duration;   // Thời lượng (phút)
    private Integer maxAttempts; // Giới hạn số lần thi
    private Float minScore;      // Điểm tối thiểu đạt

    private Integer targetGroup; // Nhóm đối tượng (Ví dụ: Đầu Khóa(1), Giữa Khóa(2), Cuối khóa(3))
    private Integer schoolYear;  // Năm học

    private List<Long> classIds;        // Danh sách mã lớp (Ví dụ: D23_TH01 đến D23_TH05) theo nhóm đối tượng
    private LocalDateTime startTime;    // TG bắt đầu
    private LocalDateTime endTime;      // TG kết thúc

    // 4. Tham số ngân hàng câu hỏi
    private List<Long> questionIds;
    private Boolean allowOthersInGroup = false;
}
