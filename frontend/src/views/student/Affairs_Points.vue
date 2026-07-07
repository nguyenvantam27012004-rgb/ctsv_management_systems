<script setup>
import { ref, onMounted } from 'vue';

const ctxhRecords = ref([]);
const REQUIRED_DAYS = 10; // Điều kiện đủ là 10 ngày

const loadCtxhData = async () => {
    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/student/me/ctxh', {
            headers: { 'Authorization': `Bearer ${token}` }
        });

        if (response.ok) {
            const data = await response.json();
            const pointsBySem = data.pointsBySemester || {};

            // 1. Nhóm điểm theo từng năm học (Gộp HK1, HK2, HK3 lại với nhau)
            const yearlyPoints = {};
            for (const [semCode, points] of Object.entries(pointsBySem)) {
                // semCode có dạng "HK1_2025_2026", ta sẽ cắt lấy phần năm "2025-2026"
                const parts = semCode.split('_');
                if (parts.length === 3) {
                    const yearCode = `${parts[1]}-${parts[2]}`;
                    if (!yearlyPoints[yearCode]) {
                        yearlyPoints[yearCode] = 0;
                    }
                    yearlyPoints[yearCode] += points;
                }
            }

            // Lấy năm hiện tại để xét trạng thái "Đang tích lũy" hay "Tổng kết"
            const currentYear = new Date().getFullYear();
            const currentSchoolYear = `${currentYear}-${currentYear + 1}`;

            // 2. Chuyển đổi dữ liệu để hiển thị lên bảng
            let idCounter = 1;
            const records = [];

            for (const [year, points] of Object.entries(yearlyPoints)) {
                // Tính số ngày còn thiếu so với 10
                const missingDays = points >= REQUIRED_DAYS ? 0 : REQUIRED_DAYS - points;

                // Xác định nội dung ghi chú
                const isCurrentYear = year === currentSchoolYear;
                const contentText = isCurrentYear
                    ? `Đang tích lũy năm học ${year}`
                    : `Tổng kết ngày CTXH năm học ${year}`;

                let noteText = '';
                if (missingDays === 0) {
                    noteText = 'Đã hoàn thành đủ chỉ tiêu';
                } else {
                    noteText = isCurrentYear ? 'Năm học đang diễn ra' : 'Chưa đạt yêu cầu';
                }

                records.push({
                    id: idCounter++,
                    schoolYear: year,
                    content: contentText,
                    accumulated: points,
                    missing: missingDays,
                    note: noteText
                });
            }

            // Sắp xếp năm học mới nhất lên đầu bảng
            records.sort((a, b) => b.schoolYear.localeCompare(a.schoolYear));

            ctxhRecords.value = records;
        }
    } catch (error) {
        console.error("Lỗi khi lấy dữ liệu CTXH:", error);
    }
};

// Gọi hàm lấy dữ liệu ngay khi trang vừa load
onMounted(() => {
    loadCtxhData();
});
</script>

<template>
    <div class="p-4">
        <div class="flex flex-col md:flex-row justify-between items-center mb-6 gap-4">
            <h2 class="text-2xl font-bold text-surface-900 dark:text-surface-0">Ngày công tác xã hội</h2>
        </div>

        <!-- Bảng hiển thị thông tin theo chuẩn hình ảnh -->
        <div class="card p-0 shadow-sm border border-surface-200 dark:border-surface-700 rounded-lg overflow-hidden">
            <DataTable :value="ctxhRecords" showGridlines responsiveLayout="scroll" class="w-full">
                <Column field="schoolYear" header="Năm học" class="text-center font-semibold w-[150px]">
                    <template #body="slotProps">
                        <span class="text-surface-900 dark:text-surface-0">{{ slotProps.data.schoolYear }}</span>
                    </template>
                </Column>

                <Column field="content" header="Nội dung" style="min-width: 200px">
                    <template #body="slotProps">
                        <span>{{ slotProps.data.content }}</span>
                    </template>
                </Column>

                <Column field="accumulated" header="Số ngày CTXH đã tích lũy" class="text-center w-[200px]">
                    <template #body="slotProps">
                        <span class="font-bold text-green-600 text-lg">{{ slotProps.data.accumulated }}</span>
                    </template>
                </Column>

                <Column field="missing" header="Số ngày CTXH còn thiếu" class="text-center w-[200px]">
                    <template #body="slotProps">
                        <span v-if="slotProps.data.missing > 0" class="font-bold text-red-500 text-lg">{{ slotProps.data.missing }}</span>
                        <span v-else class="text-surface-400 font-medium"><i class="pi pi-check-circle text-green-500 mr-1"></i>Đủ</span>
                    </template>
                </Column>

                <Column field="note" header="Ghi chú" style="min-width: 150px">
                    <template #body="slotProps">
                        <span class="text-sm text-surface-600 dark:text-surface-400 italic">
                            {{ slotProps.data.note || '---' }}
                        </span>
                    </template>
                </Column>
            </DataTable>
        </div>
    </div>
</template>

<style scoped>
:deep(.p-datatable-gridlines .p-datatable-tbody > tr > td) {
    border-width: 1px;
    border-color: #e5e7eb; /* Màu xám nhạt Tailwind */
}
:deep(.p-datatable-gridlines .p-datatable-thead > tr > th) {
    border-width: 1px;
    border-color: #e5e7eb;
    background-color: #f9fafb;
}
</style>
