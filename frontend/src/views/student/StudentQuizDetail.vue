<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

// --- STATE MANAGEMENT ---
const resultId = ref(route.query.resultId);
const quizTitle = ref('Bài thi: Đang tải...');
const quizDuration = ref(0);

const questions = ref([]);
const currentQuestionIndex = ref(0);

// Lưu đáp án dưới dạng: { [questionId]: "A" hoặc "B" hoặc "C" hoặc "D" }
const studentAnswers = ref({});
const reviewLaterMap = ref({});
const visitedQuestions = ref({ 0: true });

const timeLeft = ref(null);
const timerInterval = ref(null);
const submitting = ref(false);

const currentQuestion = computed(() => {
    return questions.value[currentQuestionIndex.value] || null;
});

const formatTime = computed(() => {
    if (timeLeft.value === null) return "00:00";
    const minutes = Math.floor(timeLeft.value / 60);
    const seconds = timeLeft.value % 60;
    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
});

// --- LƯU & TẢI TRẠNG THÁI (LOCAL STORAGE) ---
const saveProgressToStorage = () => {
    if (!resultId.value) return;
    const progressData = {
        studentAnswers: studentAnswers.value,
        reviewLaterMap: reviewLaterMap.value,
        visitedQuestions: visitedQuestions.value,
        currentQuestionIndex: currentQuestionIndex.value
    };
    localStorage.setItem(`quiz_progress_${resultId.value}`, JSON.stringify(progressData));
};

const loadProgressFromStorage = () => {
    if (!resultId.value) return;
    const savedData = localStorage.getItem(`quiz_progress_${resultId.value}`);
    if (savedData) {
        try {
            const parsed = JSON.parse(savedData);
            studentAnswers.value = parsed.studentAnswers || {};
            reviewLaterMap.value = parsed.reviewLaterMap || {};
            visitedQuestions.value = parsed.visitedQuestions || { 0: true };
            currentQuestionIndex.value = parsed.currentQuestionIndex || 0;
        } catch (e) {
            console.error('Lỗi khi đọc dữ liệu lưu trữ', e);
        }
    }
};

// Tự động lưu tiến độ bất cứ khi nào có thay đổi ở các state quan trọng
watch(
    [studentAnswers, reviewLaterMap, visitedQuestions, currentQuestionIndex],
    () => {
        saveProgressToStorage();
    },
    { deep: true }
);
// ------------------------------------------

const fetchQuizSessionDetails = async () => {
    const token = localStorage.getItem('token');
    if (!resultId.value) {
        alert('Không tìm thấy mã phiên làm bài (resultId)!');
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/student/quizzes/attempts/${resultId.value}/questions`, {
            headers: { Authorization: `Bearer ${token}` }
        });

        if (response.ok) {
            const data = await response.json();

            quizTitle.value = data.title || 'Bài thi trắc nghiệm';
            quizDuration.value = data.duration;
            if (data.timeLeftSeconds && data.timeLeftSeconds > 0) {
                timeLeft.value = data.timeLeftSeconds;
            } else {
                timeLeft.value = (data.duration || 45) * 60;
            }
            questions.value = data.questions || [];

            // Khôi phục dữ liệu đã chọn trước đó nếu bị F5
            loadProgressFromStorage();

            startCountdown();
        } else {
            const errorMsg = await response.text();
            alert(`Không thể tải phòng thi: ${errorMsg}`);
            router.push('/student/quizzes');
        }
    } catch (error) {
        console.error('Lỗi tải phòng thi:', error);
        alert('Đã xảy ra lỗi hệ thống khi kết nối tới phòng thi.');
    }
};

const startCountdown = () => {
    if (timerInterval.value) clearInterval(timerInterval.value);

    timerInterval.value = setInterval(() => {
        if (timeLeft.value > 0) {
            timeLeft.value--;
        } else {
            clearInterval(timerInterval.value);
            autoSubmit();
        }
    }, 1000);
};

const getQuestionStatusClass = (index, qId) => {
    if (reviewLaterMap.value[qId]) {
        return 'bg-amber-400 text-white font-bold shadow-sm shadow-amber-200';
    }
    if (studentAnswers.value[qId] != null) {
        return 'bg-emerald-500 text-white font-bold shadow-sm shadow-emerald-200';
    }
    return 'bg-slate-100 text-slate-600 font-medium hover:bg-slate-200';
};

const jumpToQuestion = (index) => {
    currentQuestionIndex.value = index;
    visitedQuestions.value[index] = true;
};

const toggleReviewLater = () => {
    if (!currentQuestion.value) return;
    const qId = currentQuestion.value.id;
    reviewLaterMap.value[qId] = !reviewLaterMap.value[qId];
};

const saveAndNext = () => {
    if (currentQuestionIndex.value < questions.value.length - 1) {
        currentQuestionIndex.value++;
        visitedQuestions.value[currentQuestionIndex.value] = true;
    } else {
        alert('Bạn đang ở câu hỏi cuối cùng của đề thi!');
    }
};

const confirmSubmit = () => {
    const unanswered = questions.value.length - Object.keys(studentAnswers.value).length;
    let msg = 'Bạn có chắc chắn muốn nộp bài thi này không?';
    if (unanswered > 0) {
        msg = `Bạn còn ${unanswered} câu hỏi CHƯA chọn đáp án. Bạn vẫn muốn nộp bài chứ?`;
    }
    if (confirm(msg)) {
        submitQuiz();
    }
};

const submitQuiz = async () => {
    submitting.value = true;
    clearInterval(timerInterval.value);
    const token = localStorage.getItem('token');

    const formattedAnswers = {};
    Object.keys(studentAnswers.value).forEach((key) => {
        formattedAnswers[Number(key)] = studentAnswers.value[key];
    });

    const payload = {
        resultId: Number(resultId.value),
        studentAnswers: formattedAnswers
    };

    try {
        const response = await fetch(`http://localhost:8080/student/quizzes/submit`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            const resData = await response.json();
            alert('Nộp bài thi thành công!');

            // Xóa Local Storage ngay sau khi nộp bài thành công
            localStorage.removeItem(`quiz_progress_${resultId.value}`);

            sessionStorage.removeItem('current_result_id');
            sessionStorage.removeItem('current_quiz_id');
            router.push({
                path: '/student/quizzes/result',
                query: {
                    title: quizTitle.value,
                    score: resData.score,
                    correctAnswers: resData.correctAnswers,
                    totalQuestions: resData.totalQuestions,
                    submittedAt: resData.submittedAt
                }
            });
        } else {
            const errorText = await response.text();
            alert(`Gửi bài thi thất bại! Chi tiết lỗi từ hệ thống: ${errorText}`);
        }
    } catch (error) {
        console.error('Lỗi hệ thống khi nộp bài:', error);
        alert('Mất kết nối hoàn toàn tới máy chủ khi nộp bài.');
    } finally {
        submitting.value = false;
    }
};

const autoSubmit = () => {
    alert('Hết giờ làm bài! Hệ thống tự động nộp bài làm của bạn.');
    submitQuiz();
};

const preventNav = (e) => {
    e.preventDefault();
    e.returnValue = '';
};

onMounted(() => {
    fetchQuizSessionDetails();
    window.addEventListener('beforeunload', preventNav);
});

onBeforeUnmount(() => {
    clearInterval(timerInterval.value);
    window.removeEventListener('beforeunload', preventNav);
});
</script>

<template>
    <div class="card p-6 bg-white min-h-screen select-none">
        <!-- Tiêu đề & Đồng hồ đếm ngược -->
        <div class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
            <h2 class="text-2xl font-bold m-0 text-gray-800">{{ quizTitle }}</h2>
            <div class="text-right flex flex-col items-end">
                <span class="text-sm font-semibold text-gray-600 mb-1">Thời gian làm bài còn lại :</span>
                <!-- UI thay đổi: Hiển thị chữ đồng bộ lúc mạng chưa tải xong -->
                <span v-if="timeLeft !== null" class="text-3xl font-mono font-bold text-red-600 tracking-wider bg-gray-50 px-3 py-1 rounded border border-gray-200">
                    {{ formatTime }}
                </span>
                <span v-else class="text-lg font-bold text-gray-500 py-1">
                    Đang đồng bộ...
                </span>
            </div>
        </div>

        <!-- Layout 2 cột phân bổ không gian -->
        <div class="grid grid-cols-12 gap-6">
            <!-- Cột bên trái (8/12): Câu hỏi & Lựa chọn -->
            <div class="col-span-12 lg:col-span-8 flex flex-col justify-between">
                <div v-if="currentQuestion" class="flex flex-col gap-4">
                    <!-- Khung đề bài hiển thị câu hỏi (Nền xám nhạt bo góc giống thiết kế gốc) -->
                    <div class="p-5 bg-gray-100 border border-gray-200 rounded-lg min-h-[220px]">
                        <span class="font-bold text-gray-700 block mb-2">Câu hỏi {{ currentQuestionIndex + 1 }}</span>
                        <p class="text-base text-gray-800 leading-relaxed whitespace-pre-line m-0">
                            {{ currentQuestion.questionText || currentQuestion.content }}
                        </p>
                    </div>

                    <!-- Danh sách các nút lựa chọn phương án A, B, C, D -->
                    <div class="flex flex-col gap-3 mt-2 pl-2">
                        <label
                            v-for="(opt, idx) in currentQuestion.options"
                            :key="opt.key"
                            class="flex items-center gap-3 p-3 border rounded-lg cursor-pointer transition-colors text-sm font-semibold text-gray-700 hover:bg-gray-50"
                            :class="[studentAnswers[currentQuestion.id] === opt.key ? 'border-blue-400 bg-blue-50/50' : 'border-gray-200']"
                        >
                            <input type="radio" :name="'q_ans_' + currentQuestion.id" :value="opt.key" v-model="studentAnswers[currentQuestion.id]" class="w-4 h-4 text-blue-600 cursor-pointer" />
                            <span class="text-blue-600 font-bold">{{ opt.key }}.</span>
                            <span class="font-normal text-gray-800">{{ opt.optionText }}</span>
                        </label>
                    </div>
                </div>
                <div v-else class="text-center py-12 text-gray-400"><i class="pi pi-spin pi-spinner text-2xl mr-2"></i> Đang tải danh sách câu hỏi phòng thi...</div>
            </div>

            <!-- Cột bên phải (4/12): Lưới ô số & Chú thích trạng thái -->
            <div class="col-span-12 lg:col-span-4 border-l border-gray-200 lg:pl-6 flex flex-col gap-6">
                <div>
                    <h4 class="text-base font-bold text-gray-800 mb-3 mt-0">Các câu hỏi</h4>
                    <div class="grid grid-cols-5 gap-2 max-h-[200px] overflow-y-auto pr-1">
                        <button
                            v-for="(q, idx) in questions"
                            :key="q.id"
                            class="w-full h-10 font-bold text-sm border rounded flex items-center justify-center transition-all cursor-pointer"
                            :class="[getQuestionStatusClass(idx, q.id), idx === currentQuestionIndex ? 'ring-2 ring-blue-500 ring-offset-2' : '']"
                            @click="jumpToQuestion(idx)"
                        >
                            {{ idx + 1 }}
                        </button>
                    </div>
                </div>

                <!-- Bảng chú giải trạng thái dựa theo hình ảnh đính kèm -->
                <div class="border-t border-gray-100 pt-4 flex flex-col gap-3">
                    <div class="flex items-center gap-3">
                        <div class="w-10 h-7 rounded bg-emerald-600 border border-emerald-600"></div>
                        <span class="text-xs font-bold text-gray-600">Đã trả lời</span>
                    </div>
                  
                    <div class="flex items-center gap-3">
                        <div class="w-10 h-7 rounded bg-amber-500 border border-amber-500"></div>
                        <span class="text-xs font-bold text-gray-600">Xem-sau(RL)</span>
                    </div>
                    <div class="flex items-center gap-3">
                        <div class="w-10 h-7 rounded bg-[#212529] border border-[#212529]"></div>
                        <span class="text-xs font-bold text-gray-600">Chưa-xem</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Thanh điều hướng tác vụ ở cạnh đáy trang -->
        <div class="flex justify-between items-center mt-10 pt-4 border-t border-gray-200">
            <button @click="toggleReviewLater" class="px-5 py-2 rounded font-semibold text-sm border transition-colors cursor-pointer text-white bg-amber-500 hover:bg-amber-600 border-amber-500">
                {{ currentQuestion && reviewLaterMap[currentQuestion.id] ? '✓ Hủy đánh dấu RL' : 'Xem lại sau' }}
            </button>

            <div class="flex gap-2">
                <button @click="saveAndNext" class="px-5 py-2 rounded font-semibold text-sm border transition-colors cursor-pointer text-white bg-emerald-600 hover:bg-emerald-700 border-emerald-600">Lưu & câu sau</button>
                <button @click="confirmSubmit" :disabled="submitting" class="px-5 py-2 rounded font-semibold text-sm border transition-colors cursor-pointer text-white bg-red-500 hover:bg-red-600 border-red-500 disabled:opacity-50">Nộp bài</button>
            </div>
        </div>
    </div>
</template>

<style scoped>
::-webkit-scrollbar {
    width: 6px;
}
::-webkit-scrollbar-track {
    background: #f1f5f9;
}
::-webkit-scrollbar-thumb {
    background: #cbd5e1;
    border-radius: 4px;
}
::-webkit-scrollbar-thumb:hover {
    background: #94a3b8;
}
</style>
