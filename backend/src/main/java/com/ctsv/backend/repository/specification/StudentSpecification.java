package com.ctsv.backend.repository.specification;

import com.ctsv.backend.dto.request.StudentFilterRequest;
import com.ctsv.backend.entity.*;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;


public class StudentSpecification {
    public static Specification<Student> getStudentsByFilters(StudentFilterRequest filter, AccommodationPeriod latestPeriod) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Student, User> userJoin = root.join("user", JoinType.INNER);
            predicates.add(cb.isNull(userJoin.get("deletedAt")));
            //Lọc theo Tổ chức (Lớp học và Khoa học)
            if (filter.getFacultyId() != null) {
                Join<Student, SchoolClass> classJoin = root.join("classId", JoinType.INNER);
                predicates.add(cb.equal(classJoin.get("faculty").get("id"), filter.getFacultyId()));
            }
            if (filter.getClassId() != null) {
                predicates.add(cb.equal(root.get("classId").get("id"), filter.getClassId()));
            }
            //Lọc theo Niên khóa và Trạng thái học tập
            if (filter.getAcademicYearId() != null) {
                predicates.add(cb.equal(root.get("academicYear").get("id"), filter.getAcademicYearId()));
            }
            if (filter.getAcademicStatus() != null && !filter.getAcademicStatus().trim().isEmpty()) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<StudentGroupHistory> historyRoot = subquery.from(StudentGroupHistory.class);
                subquery.select(historyRoot.get("student").get("id"));
                List<Predicate> subPredicates = new ArrayList<>();
                subPredicates.add(cb.equal(historyRoot.get("student").get("id"), root.get("id")));
                subPredicates.add(cb.equal(historyRoot.get("academicStatus"),
                        StudentGroupHistory.AcademicStatus.valueOf(filter.getAcademicStatus().toUpperCase().trim())));
                if (filter.getSchoolYear() != null) {
                    subPredicates.add(cb.equal(historyRoot.get("schoolYear"), filter.getSchoolYear()));
                }
                subquery.where(subPredicates.toArray(new Predicate[0]));
                predicates.add(cb.exists(subquery));
            }
            if (filter.getGroupId() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<StudentGroupHistory> historyRoot = subquery.from(StudentGroupHistory.class);
                subquery.select(historyRoot.get("student").get("id"));
                List<Predicate> subPredicates = new ArrayList<>();
                // khớp id giữa student và thằng history
                subPredicates.add(cb.equal(historyRoot.get("student").get("id"), root.get("id")));
                //khớp id admin chọn trên UI
                subPredicates.add(cb.equal(historyRoot.get("group"), filter.getGroupId().intValue()));
                //khớp với năm
                if (filter.getSchoolYear() != null) {
                    subPredicates.add(cb.equal(historyRoot.get("schoolYear"), filter.getSchoolYear()));
                }
                subquery.where(subPredicates.toArray(new Predicate[0]));
                predicates.add(cb.exists(subquery));
            }
            if (filter.getAccommodationType() != null && filter.getIsDeclared() == null) {
                filter.setIsDeclared(true);
            }
            if (filter.getIsDeclared() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<AccommodationHistory> accRoot = subquery.from(AccommodationHistory.class);
                subquery.select(accRoot.get("student").get("id"));
                List<Predicate> subPredicates = new ArrayList<>();
                subPredicates.add(cb.equal(accRoot.get("student").get("id"), root.get("id")));
                if (latestPeriod != null) {
                    subPredicates.add(cb.between(accRoot.get("createdAt"),
                            latestPeriod.getStartDate(),
                            latestPeriod.getEndDate()));
                }
                // Giữ nguyên logic lọc theo loại hình cư trú nếu có
                if (filter.getAccommodationType() != null) {
                    subPredicates.add(cb.equal(accRoot.get("type"),
                            AccommodationHistory.AccommodationType.valueOf(filter.getAccommodationType().toUpperCase().trim())));
                }
                subquery.where(subPredicates.toArray(new Predicate[0]));
                if (!filter.getIsDeclared()) {
                    predicates.add(cb.not(cb.exists(subquery)));
                } else {
                    predicates.add(cb.exists(subquery));
                }
            }
            //Lọc theo Sự kiện và Điểm Công tác xã hội (CTXH)
            if (filter.getMonth() != null || filter.getYear() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<ActivityRegistration> regRoot = subquery.from(ActivityRegistration.class);
                subquery.select(regRoot.get("student").get("id"));
                List<Predicate> subPredicates = new ArrayList<>();
                subPredicates.add(cb.equal(regRoot.get("student").get("id"), root.get("id")));

                if (filter.getMonth() != null) {
                    subPredicates.add(cb.equal(cb.function("MONTH", Integer.class, regRoot.get("checkinTime")), filter.getMonth()));
                }
                if (filter.getYear() != null) {
                    subPredicates.add(cb.equal(cb.function("YEAR", Integer.class, regRoot.get("checkinTime")), filter.getYear()));
                }
                subquery.where(subPredicates.toArray(new Predicate[0]));
                predicates.add(cb.exists(subquery));
            }
            if (filter.getActivityId() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<ActivityRegistration> regRoot = subquery.from(ActivityRegistration.class);
                subquery.select(regRoot.get("student").get("id"));
                subquery.where(cb.equal(regRoot.get("student").get("id"), root.get("id")),
                        cb.equal(regRoot.get("activity").get("id"), filter.getActivityId()));
                predicates.add(cb.exists(subquery));
            }
            if (Boolean.TRUE.equals(filter.getIsDeficientPoints())) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<CtxhHistory> ctxhRoot = subquery.from(CtxhHistory.class);
                subquery.select(ctxhRoot.get("student").get("id"));
                List<Predicate> subPredicates = new ArrayList<>();
                subPredicates.add(cb.equal(ctxhRoot.get("student").get("id"), root.get("id")));
                if (filter.getMonth() != null) {
                    subPredicates.add(cb.equal(cb.function("MONTH", Integer.class, ctxhRoot.get("createdAt")), filter.getMonth()));
                }
                if (filter.getYear() != null) {
                    subPredicates.add(cb.equal(cb.function("YEAR", Integer.class, ctxhRoot.get("createdAt")), filter.getYear()));
                }
                subquery.where(subPredicates.toArray(new Predicate[0]));
                subquery.groupBy(ctxhRoot.get("student").get("id"));
                Expression<Double> sumPoints = cb.sum(ctxhRoot.get("pointsEarned"));//tổng ngày
                subquery.having(cb.or(cb.isNull(sumPoints), cb.lt(sumPoints, 10.0)));// tổng ngày <10
                Subquery<Long> allCtxhStudentsSubquery = query.subquery(Long.class);
                allCtxhStudentsSubquery.select(allCtxhStudentsSubquery.from(CtxhHistory.class).get("student").get("id"));
                predicates.add(cb.or(
                        cb.in(root.get("id")).value(subquery),
                        cb.not(cb.in(root.get("id")).value(allCtxhStudentsSubquery))
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
