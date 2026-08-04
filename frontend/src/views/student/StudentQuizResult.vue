<script setup>
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

// --- STATE MANAGEMENT ---
// Nhận trực tiếp các tham số từ query parameters được truyền sang từ StudentQuizDetail
const quizTitle = computed(() => route.query.title || 'Bài thi trắc nghiệm');
const score = computed(() => parseFloat(route.query.score || 0).toFixed(2).replace(/\.00$/, ''));
const correctAnswers = computed(() => parseInt(route.query.correctAnswers || 0, 10));
const totalQuestions = computed(() => parseInt(route.query.totalQuestions || 0, 10));
const submittedAt = computed(() => route.query.submittedAt || new Date().toISOString());

// --- COMPUTED PROPERTIES ---
// Tự động tính phần trăm chính xác dựa trên số câu đúng
const accuracyRate = computed(() => {
    if (!totalQuestions.value) return 0;
    return Math.round((correctAnswers.value / totalQuestions.value) * 100);
});

// Class màu sắc linh hoạt dựa trên điểm số (Đạt: Xanh Emerald, Trượt: Đỏ)
const scoreColorClass = computed(() => {
    return parseFloat(score.value) >= 5 ? 'text-emerald-600' : 'text-red-600';
});

const statusBadgeClass = computed(() => {
    return parseFloat(score.value) >= 5
        ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
        : 'bg-red-50 text-red-700 border border-red-200';
});

// --- METHODS ---
// Định dạng thời gian hiển thị thân thiện (vi-VN)
const formatDateTime = (isoString) => {
    if (!isoString) return '---';
    try {
        const date = new Date(isoString);
        return date.toLocaleString('vi-VN', {
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit',
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        });
    } catch (e) {
        return isoString;
    }
};

const goBackToList = () => {
    router.push('/student/quiz_Detail');
};
</script>
<template>
    <div class="card p-6 bg-white min-h-screen flex items-center justify-center select-none">
        <div class="max-w-2xl w-full border border-gray-200 rounded-xl p-8 shadow-sm bg-gray-50/50">
            <!-- Header thông báo kết quả -->
            <div class="text-center mb-6 pb-6 border-b border-gray-200">
                <div class="text-5xl mb-3">🎉</div>
                <h2 class="text-3xl font-bold text-gray-800 m-0">Hoàn Thành Bài Thi!</h2>
                <p class="text-lg font-semibold text-blue-600 mt-2 bg-blue-50 inline-block px-4 py-1 rounded-full border border-blue-100">
                    {{ quizTitle }}
                </p>
            </div>

            <!-- Khối hiển thị điểm số chính -->
            <div class="flex flex-col items-center justify-center bg-white border border-gray-200 rounded-xl p-6 mb-6 shadow-inner">
                <span class="text-sm font-bold text-gray-500 uppercase tracking-wider mb-1">Điểm số của bạn</span>
                <h1 class="text-6xl font-black font-mono tracking-tight my-2 transition-colors duration-300" :class="scoreColorClass">
                    {{ score }} <span class="text-2xl font-bold text-gray-400">/ 10</span>
                </h1>
                <div class="mt-2 text-sm px-3 py-1 rounded font-medium" :class="statusBadgeClass">
                    {{ score >= 5 ? 'ĐẠT YÊU CẦU' : 'CHƯA ĐẠT' }}
                </div>
            </div>

            <!-- Bảng chi tiết kết quả làm bài -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-8">
                <div class="bg-white border border-gray-200 p-4 rounded-lg flex items-center justify-between">
                    <div class="flex flex-col">
                        <span class="text-xs font-semibold text-gray-400 uppercase">Số câu trả lời đúng</span>
                        <span class="text-xl font-bold text-gray-700 mt-1">
                            {{ correctAnswers }} <span class="text-sm text-gray-400">/ {{ totalQuestions }} câu</span>
                        </span>
                    </div>
                    <div class="w-10 h-10 rounded-full bg-emerald-50 border border-emerald-100 flex items-center justify-center text-emerald-600 text-lg font-bold">✓</div>
                </div>

                <div class="bg-white border border-gray-200 p-4 rounded-lg flex items-center justify-between">
                    <div class="flex flex-col">
                        <span class="text-xs font-semibold text-gray-400 uppercase">Tỷ lệ chính xác</span>
                        <span class="text-xl font-bold text-gray-700 mt-1">{{ accuracyRate }}%</span>
                    </div>
                    <div class="w-10 h-10 rounded-full bg-blue-50 border border-blue-100 flex items-center justify-center text-blue-600 text-lg font-bold">%</div>
                </div>

                <div class="bg-white border border-gray-200 p-4 rounded-lg flex items-center justify-between md:col-span-2">
                    <div class="flex flex-col">
                        <span class="text-xs font-semibold text-gray-400 uppercase">Thời gian ghi nhận nộp bài</span>
                        <span class="text-base font-bold text-gray-700 mt-1 font-mono">{{ formatDateTime(submittedAt) }}</span>
                    </div>
                    <div class="w-10 h-10 rounded-full bg-gray-50 border border-gray-100 flex items-center justify-center text-gray-500 text-lg">🕒</div>
                </div>
            </div>

            <!-- Thanh điều hướng tác vụ đáy trang -->
            <div class="flex gap-4 border-t border-gray-200 pt-6">
                <button @click="goBackToList" class="flex-1 px-5 py-3 rounded-lg font-bold text-sm border border-gray-300 bg-white text-gray-700 transition-colors cursor-pointer hover:bg-gray-100 text-center shadow-sm">
                    Quay lại danh sách
                </button>
            </div>
        </div>
    </div>
</template>



<style scoped>
/* Đồng bộ không gian và chặn copy dữ liệu hiển thị giống phòng thi */
.card {
    -webkit-user-select: none;
    -moz-user-select: none;
    -ms-user-select: none;
    user-select: none;
}
</style>
