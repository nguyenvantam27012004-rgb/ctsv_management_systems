<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref, watch } from 'vue';

const toast = useToast();

// Quản lý dữ liệu
const topics = ref([]);
const selectedFilterTopicId = ref(null);
const questions = ref([]);
const totalRecords = ref(0);
const loading = ref(false);
const lazyParams = ref({ page: 0, rows: 20 });
const searchKeyword = ref('');

// State Form
const questionDialog = ref(false);
const deleteQuestionDialog = ref(false);
const Question = ref({});
const submitted = ref(false);

const correctKeyOptions = ref([
    { label: 'Đáp án A', value: 'A' },
    { label: 'Đáp án B', value: 'B' },
    { label: 'Đáp án C', value: 'C' },
    { label: 'Đáp án D', value: 'D' }
]);

onMounted(() => {
    fetchTopics();
});

// Lấy danh sách chuyên đề
const fetchTopics = async () => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/topics/list?page=0&size=1000`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            topics.value = data.content || data.data || data;

            // Tự động chọn chuyên đề đầu tiên để gọi API lấy câu hỏi
            if (topics.value.length > 0) {
                selectedFilterTopicId.value = topics.value[0].id;
                fetchQuestionsFromBackend();
            }
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách chuyên đề.', life: 3000 });
    }
};

// Gọi lại API khi đổi trang hoặc đổi chuyên đề
watch(selectedFilterTopicId, () => {
    lazyParams.value.page = 0;
    fetchQuestionsFromBackend();
});

const onPage = (event) => {
    lazyParams.value = event;
    fetchQuestionsFromBackend();
};

// Lấy danh sách câu hỏi theo Topic ID[cite: 6]
const fetchQuestionsFromBackend = async () => {
    if (!selectedFilterTopicId.value) return;

    const token = localStorage.getItem('token');
    loading.value = true;
    try {
        const page = lazyParams.value.page;
        const size = lazyParams.value.rows;

        // Trỏ đến endpoint /{topicId} của QuizQuestionController[cite: 6]
        const url = `http://localhost:8080/admin/questions/${selectedFilterTopicId.value}?page=${page}&size=${size}`;

        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const data = await response.json();
            questions.value = data.content || data.data || data;
            totalRecords.value = data.totalElements || questions.value.length;
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể lấy dữ liệu câu hỏi.', life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Mất kết nối đến máy chủ.', life: 3000 });
    } finally {
        loading.value = false;
    }
};

function openNew() {
    Question.value = {
        topicId: selectedFilterTopicId.value,
        correctKey: 'A'
    };
    submitted.value = false;
    questionDialog.value = true;
}

function hideDialog() {
    questionDialog.value = false;
    submitted.value = false;
}

// Lưu hoặc cập nhật câu hỏi[cite: 6, 7]
async function saveQuestion() {
    submitted.value = true;
    const isUpdate = !!Question.value.id;

    if (!Question.value.questionText || !Question.value.optionA || !Question.value.optionB || !Question.value.optionC || !Question.value.optionD || !Question.value.correctKey || !Question.value.topicId) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Vui lòng điền đầy đủ các thông tin bắt buộc.', life: 3000 });
        return;
    }

    const token = localStorage.getItem('token');

    // Payload khớp với QuestionRequest[cite: 7]
    const payload = {
        topicId: Question.value.topicId,
        questionText: Question.value.questionText,
        optionA: Question.value.optionA,
        optionB: Question.value.optionB,
        optionC: Question.value.optionC,
        optionD: Question.value.optionD,
        correctKey: Question.value.correctKey
    };

    try {
        const url = isUpdate ? `http://localhost:8080/admin/questions/update/${Question.value.id}` : `http://localhost:8080/admin/questions/add`;
        const method = isUpdate ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: isUpdate ? 'Đã cập nhật câu hỏi!' : 'Thêm mới câu hỏi thành công!', life: 3000 });

            if (selectedFilterTopicId.value !== Question.value.topicId) {
                selectedFilterTopicId.value = Question.value.topicId;
            } else {
                fetchQuestionsFromBackend();
            }

            questionDialog.value = false;
            Question.value = {};
            submitted.value = false;
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể lưu câu hỏi.', life: 4000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ.', life: 3000 });
    }
}

function editQuestion(questionData) {
    Question.value = {
        ...questionData,
        topicId: questionData.topic ? questionData.topic.id : selectedFilterTopicId.value
    };
    questionDialog.value = true;
}

function confirmDeleteQuestion(questionData) {
    Question.value = questionData;
    deleteQuestionDialog.value = true;
}

// Xóa câu hỏi[cite: 6]
async function deleteQuestion() {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`http://localhost:8080/admin/questions/delete/${Question.value.id}`, {
            method: 'DELETE',
            headers: { Authorization: `Bearer ${token}` }
        });

        if (response.ok) {
            questions.value = questions.value.filter((item) => item.id !== Question.value.id);
            deleteQuestionDialog.value = false;
            Question.value = {};
            fetchQuestionsFromBackend();
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Xóa câu hỏi thành công!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể xóa câu hỏi này.', life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ.', life: 3000 });
    }
}

// Tạo tỷ lệ ảo cho cột "% Đúng" vì BE chưa có
const getMockProgress = (id) => {
    return (id * 17) % 100;
};
</script>

<template>
    <div>
        <Toast />
        <div class="card bg-white rounded-lg shadow-sm border border-slate-200">
            <!-- Phần Tiêu đề và Nút Thêm Mới -->
            <div class="px-6 pt-6 pb-4">
                <div class="flex items-center gap-4 mb-4">
                    <h2 class="text-xl font-medium text-slate-800 m-0">Ngân hàng câu hỏi</h2>
                    <Button label="Thêm mới" size="small" outlined class="!py-1 !px-3 text-sm" @click="openNew" :disabled="!selectedFilterTopicId" />
                </div>

                <!-- Khu vực Bộ lọc (Tìm kiếm & Dropdown) được bọc trong khối xám mượt mà -->
                <div class="flex flex-col md:flex-row justify-between items-center bg-slate-50 p-3 rounded-md border border-slate-200 gap-4">
                    <!-- Nhóm Tìm kiếm -->
                    <div class="p-inputgroup w-full md:max-w-md">
                        <InputText placeholder="Tìm..." v-model="searchKeyword" class="bg-white" />
                        <Button label="Tìm" class="!bg-slate-200 !text-slate-700 !border-slate-300 hover:!bg-slate-300" />
                    </div>

                    <!-- Dropdown Chọn Loại -->
                    <Dropdown v-model="selectedFilterTopicId" :options="topics" optionLabel="topicName" optionValue="id" placeholder="Chọn loại chuyên đề" class="w-full md:w-80 bg-white" />
                </div>
            </div>

            <!-- Bảng danh sách câu hỏi -->
            <div class="border-t border-slate-200">
                <DataTable
                    ref="dt"
                    :value="questions"
                    dataKey="id"
                    :paginator="true"
                    :rows="20"
                    :lazy="true"
                    :totalRecords="totalRecords"
                    :loading="loading"
                    @page="onPage"
                    paginatorTemplate="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink CurrentPageReport RowsPerPageDropdown"
                    :rowsPerPageOptions="[10, 20, 50]"
                    currentPageReportTemplate="{first} - {last} / {totalRecords}"
                    class="p-datatable-sm"
                    showGridlines
                    stripedRows
                >
                    <template #empty>
                        <div class="text-center p-4 text-slate-500">Không có câu hỏi nào trong chuyên đề này.</div>
                    </template>

                    <!-- Cột # -->
                    <Column field="id" header="#" style="width: 4rem" headerClass="bg-slate-100 text-slate-700 font-semibold"></Column>

                    <!-- Cột Câu hỏi -->
                    <Column field="questionText" header="Câu hỏi" style="min-width: 25rem" headerClass="bg-slate-100 text-slate-700 font-semibold">
                        <template #body="slotProps">
                            <div class="truncate w-full max-w-lg text-slate-700" :title="slotProps.data.questionText">
                                {{ slotProps.data.questionText }}
                            </div>
                        </template>
                    </Column>

                    <!-- Cột Tên loại: Lấy tên topic từ entity QuizQuestion[cite: 5] -->
                    <Column field="topicName" header="Tên loại" style="width: 15rem" headerClass="bg-slate-100 text-slate-700 font-semibold">
                        <template #body="slotProps">
                            <span class="text-sm text-slate-600">
                                {{ slotProps.data.topicName }}
                            </span>
                        </template>
                    </Column>

                    <!-- Cột % Đúng -->
                    <Column header="% Đúng" style="width: 8rem" headerClass="bg-slate-100 text-slate-700 font-semibold">
                        <template #body="slotProps">
                            <div class="flex flex-col gap-1 w-full mt-1">
                                <ProgressBar :value="getMockProgress(slotProps.data.id)" :showValue="false" class="h-1.5 w-16" :style="{ 'background-color': '#e2e8f0' }" />
                                <span class="text-[10px] text-slate-500 font-medium">{{ getMockProgress(slotProps.data.id) }}%</span>
                            </div>
                        </template>
                    </Column>

                    <!-- Cột Hành động -->
                    <Column :exportable="false" header="Hành động" style="width: 6rem" headerClass="bg-slate-100 text-slate-700 font-semibold text-center">
                        <template #body="slotProps">
                            <div class="flex items-center justify-center gap-3">
                                <!-- Nút Sửa: Icon bút chì giống ảnh -->
                                <button @click="editQuestion(slotProps.data)" class="text-blue-600 hover:text-blue-800 transition-colors" title="Sửa">
                                    <i class="pi pi-pencil text-lg"></i>
                                </button>
                                <!-- Nút Xóa: Icon dấu X màu đỏ giống ảnh -->
                                <button @click="confirmDeleteQuestion(slotProps.data)" class="text-red-500 hover:text-red-700 transition-colors" title="Xóa">
                                    <i class="pi pi-times text-lg font-bold"></i>
                                </button>
                            </div>
                        </template>
                    </Column>
                </DataTable>
            </div>
        </div>

        <!-- Popup Thêm/Sửa Câu Hỏi -->
        <Dialog v-model:visible="questionDialog" :style="{ width: '800px' }" :header="Question.id ? 'Sửa Câu Hỏi' : 'Thêm Câu Hỏi Mới'" :modal="true" maximizable>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-2">
                <div class="flex flex-col gap-2 md:col-span-2">
                    <label class="font-bold text-sm text-slate-700">Chuyên đề <span class="text-red-500">*</span></label>
                    <Dropdown v-model="Question.topicId" :options="topics" optionLabel="topicName" optionValue="id" class="w-full" :invalid="submitted && !Question.topicId" />
                    <small v-if="submitted && !Question.topicId" class="text-red-500">Vui lòng chọn chuyên đề.</small>
                </div>

                <div class="flex flex-col gap-2 md:col-span-2">
                    <label class="font-bold text-sm text-slate-700">Nội dung câu hỏi <span class="text-red-500">*</span></label>
                    <Textarea v-model="Question.questionText" rows="3" class="w-full" :invalid="submitted && !Question.questionText" placeholder="Nhập nội dung câu hỏi..." />
                    <small v-if="submitted && !Question.questionText" class="text-red-500">Nội dung không được để trống.</small>
                </div>

                <div class="flex flex-col gap-2">
                    <label class="font-bold text-sm text-slate-700">Đáp án A <span class="text-red-500">*</span></label>
                    <InputText v-model="Question.optionA" class="w-full" :invalid="submitted && !Question.optionA" />
                </div>
                <div class="flex flex-col gap-2">
                    <label class="font-bold text-sm text-slate-700">Đáp án B <span class="text-red-500">*</span></label>
                    <InputText v-model="Question.optionB" class="w-full" :invalid="submitted && !Question.optionB" />
                </div>
                <div class="flex flex-col gap-2">
                    <label class="font-bold text-sm text-slate-700">Đáp án C <span class="text-red-500">*</span></label>
                    <InputText v-model="Question.optionC" class="w-full" :invalid="submitted && !Question.optionC" />
                </div>
                <div class="flex flex-col gap-2">
                    <label class="font-bold text-sm text-slate-700">Đáp án D <span class="text-red-500">*</span></label>
                    <InputText v-model="Question.optionD" class="w-full" :invalid="submitted && !Question.optionD" />
                </div>

                <div class="flex flex-col gap-2 md:col-span-2 mt-2 pt-4 border-t border-slate-200">
                    <label class="font-bold text-sm text-slate-700">Đáp án đúng (Correct Key) <span class="text-red-500">*</span></label>
                    <Dropdown v-model="Question.correctKey" :options="correctKeyOptions" optionLabel="label" optionValue="value" placeholder="Chọn đáp án đúng" class="w-full md:w-1/2" :invalid="submitted && !Question.correctKey" />
                    <small v-if="submitted && !Question.correctKey" class="text-red-500">Vui lòng chọn đáp án đúng.</small>
                </div>
            </div>

            <template #footer>
                <div class="border-t border-slate-200 pt-4 mt-2">
                    <Button label="Hủy" icon="pi pi-times" text @click="hideDialog" severity="secondary" />
                    <Button label="Lưu" icon="pi pi-check" @click="saveQuestion" />
                </div>
            </template>
        </Dialog>

        <!-- Popup Xác nhận Xóa -->
        <Dialog v-model:visible="deleteQuestionDialog" :style="{ width: '400px' }" header="Xác nhận xóa" :modal="true">
            <div class="flex items-center gap-4 py-3">
                <i class="pi pi-exclamation-triangle text-3xl text-red-500" />
                <span class="text-slate-700">Bạn có chắc chắn muốn xóa câu hỏi này? Hành động này không thể hoàn tác.</span>
            </div>
            <template #footer>
                <Button label="Hủy" icon="pi pi-times" text @click="deleteQuestionDialog = false" severity="secondary" />
                <Button label="Xóa" icon="pi pi-trash" @click="deleteQuestion" severity="danger" />
            </template>
        </Dialog>
    </div>
</template>
