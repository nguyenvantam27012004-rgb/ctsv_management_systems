<script setup>
import { onMounted, ref } from 'vue';

const scoreList = ref([]);
const loadingScores = ref(false);

const fetchScores = async () => {
    const token = localStorage.getItem('token');
    loadingScores.value = true;
    try {
        const response = await fetch(`http://localhost:8080/student/quizzes/scores`, {
            method: 'GET',
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            console.log("Dữ liệu điểm từ Backend:", data);
            scoreList.value = data.content || data.data || data;
        } else {
            console.error('Lỗi khi tải danh sách kết quả từ máy chủ.');
        }
    } catch (error) {
        console.error('Lỗi khi lấy điểm số:', error);
    } finally {
        loadingScores.value = false;
    }
};

onMounted(() => {
    fetchScores();
});
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-5 pb-3 border-b border-gray-200">
            <h2 class="text-2xl font-bold m-0 text-gray-800">Lịch sử điểm số bài thi</h2>
        </div>

        <div v-if="loadingScores" class="text-center py-8">
            <i class="pi pi-spin pi-spinner text-3xl"></i>
            <p class="mt-2 text-gray-500">Đang tải lịch sử điểm số...</p>
        </div>

        <div v-else class="overflow-x-auto">
            <table class="min-w-full border-collapse border border-gray-200 bg-white text-left text-sm text-gray-700">
                <thead>
                    <tr class="bg-gray-50 font-bold text-gray-800 border-b border-gray-200">
                        <th class="px-6 py-3 border border-gray-200">Họ và tên</th>
                        <th class="px-6 py-3 border border-gray-200">Tên bài thi</th>
                        <th class="px-6 py-3 border border-gray-200 text-center w-32">Điểm số</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-gray-200">
                    <tr v-for="(item, index) in scoreList" :key="index" class="hover:bg-gray-50 transition-colors">
                        <td class="px-6 py-4 border border-gray-200 font-medium text-gray-900">{{ item.fullName }}</td>
                        <td class="px-6 py-4 border border-gray-200">{{ item.quizTitle }}</td>
                        <td class="px-6 py-4 border border-gray-200 text-center font-bold text-emerald-600 text-base">
                            {{ item.score }}
                        </td>
                    </tr>
                </tbody>
            </table>

            <div v-if="scoreList.length === 0" class="text-center py-8 text-gray-400 border border-t-0 border-gray-200 rounded-b-lg bg-gray-50/50">[cite: 2]
                Bạn chưa thực hiện bài thi nào trên hệ thống.
            </div>
        </div>
    </div>
</template>


