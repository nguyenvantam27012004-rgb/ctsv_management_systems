package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
@Getter
@Setter
public class QuizRequest {
    private String title;
    private String description; // Nội dung mô tả (Rich Text)
    private Integer duration;   // Thời lượng (phút)
    private Integer maxAttempts; // Giới hạn số lần thi
    private Float minScore;      // Điểm tối thiểu đạt
    private Integer maxAttempts;

    private Integer targetGroup; // Nhóm đối tượng (Ví dụ: 1, 2, 3)
    private Integer schoolYear;  // Năm học (Dựa theo dữ liệu bảng student_group_histories)

    // 3. Tham số phân lịch chi tiết (Lớp và Thời gian)
    private List<Long> classIds;        // Danh sách mã lớp (Ví dụ: D23_TH01 đến D23_TH05)
    private LocalDateTime startTime;    // Mốc bắt đầu
    private LocalDateTime endTime;      // Mốc kết thúc

    // 4. Tham số ngân hàng câu hỏi
    private List<Long> questionIds;
}
