<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';

const toast = useToast();
const router = useRouter();

const exams = ref([]);
const loadingExams = ref(false);

const fetchAllQuizzes = async () => {
    const token = localStorage.getItem('token');
    loadingExams.value = true;
    try {
        const response = await fetch(`http://localhost:8080/student/quizzes`, {
            method: 'GET',
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            exams.value = data.content || data.data || data;
        } else {
            console.error('Lỗi khi tải danh sách bài thi từ máy chủ.');
        }
    } catch (error) {
        console.error('Lỗi khi tải danh sách bài thi:', error);
    } finally {
        loadingExams.value = false;
    }
};

const startQuiz = async (quizId) => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/student/quizzes/${quizId}/start`, {
            method: 'POST',
            headers: { Authorization: `Bearer ${token}` }
        });

        if (response.ok) {
            const result = await response.json();
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Vào phòng thi thành công!', life: 3000 });

            router.push({ name: 'ExamRoom', query: { resultId: result.id, quizId: quizId } });
        } else {
            const errorData = await response.json();
            const errorMessage = errorData.message || errorData.error || 'Bạn không đủ điều kiện hoặc bài thi chưa mở.';
            toast.add({ severity: 'error', summary: 'Không thể vào thi', detail: errorMessage, life: 4000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ.', life: 3000 });
    }
};

onMounted(() => {
    fetchAllQuizzes();
});
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-5 pb-3 border-b border-gray-200">
            <h2 class="text-2xl font-bold m-0 text-gray-800">Danh sách bài thi</h2>
        </div>

        <div v-if="loadingExams" class="text-center py-8">
            <i class="pi pi-spin pi-spinner text-3xl"></i>
            <p class="mt-2 text-gray-500">Đang tải danh sách bài thi...</p>
        </div>

        <div v-else class="grid grid-cols-12 gap-4 mb-4">
            <div v-for="item in exams" :key="item.id" class="col-span-12 md:col-span-6 lg:col-span-4 flex">
                <div :class="['exam-card w-full flex flex-col justify-between border rounded-lg overflow-hidden shadow-sm', item.targetGroup === 1 ? 'border-amber-200 bg-[#fdfaf2]' : 'border-cyan-200 bg-[#e2f3f5]']">
                    <!-- Tên bài thi -->
                    <div class="p-5 text-center min-h-[100px] flex items-center justify-center">
                        <h3 class="text-lg font-bold m-0 line-clamp-3 text-gray-800">{{ item.title }}</h3>
                    </div>

                    <!-- Thông tin chi tiết -->
                    <div class="bg-white text-sm text-gray-700 p-3 border-t border-b flex flex-col gap-2">
                        <!-- Hiển thị đúng số phút từ dữ liệu dynamic -->
                        <div class="text-center font-semibold">Thời lượng: {{ item.duration || 0 }} phút</div>

                        <div class="flex justify-between px-3 text-xs text-gray-500 mt-1">
                            <!-- Hiển thị đúng số lần làm thực tế từ Backend -->
                            <span
                                >Số lần làm: <b>{{ item.maxAttempts || 1 }} lần</b></span
                            >
                            <span
                                >Đối tượng: <b>{{ item.targetGroup === 1 ? 'Đầu khóa' : item.targetGroup === 2 ? 'Giữa khóa' : 'Cuối khóa' }}</b></span
                            >
                        </div>

                        <div class="text-xs text-center text-gray-500 mt-1">Bắt đầu: {{ item.startTime ? new Date(item.startTime).toLocaleString('vi-VN') : '---' }}</div>
                        <div class="text-xs text-center text-gray-500">Kết thúc: {{ item.endTime ? new Date(item.endTime).toLocaleString('vi-VN') : '---' }}</div>
                    </div>

                    <div class="p-4 flex flex-col gap-2">
                        <Button icon="pi pi-play" label="Làm bài" severity="primary" class="w-full" @click="startQuiz(item.id)" />
                    </div>
                </div>
            </div>

            <!-- Trạng thái trống -->
            <div v-if="exams.length === 0" class="col-span-12 text-center py-8 text-gray-400">Chưa có bài thi nào trên hệ thống.</div>
        </div>
    </div>
</template>

<style scoped>
.line-clamp-3 {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
</style>
