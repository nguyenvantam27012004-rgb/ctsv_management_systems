<script setup>
import { useToast } from 'primevue/usetoast';
import { computed, onMounted, ref, watch } from 'vue';

const toast = useToast();

// --- QUẢN LÝ DANH SÁCH BÀI THI ---
const exams = ref([]);
const layout = ref('grid');
const options = ref(['list', 'grid']);
const loadingExams = ref(false);
const filteredClasses = ref([]);

const groupOptions = [
    { label: 'Đầu khóa', value: 1 },
    { label: 'Giữa khóa', value: 2 },
    { label: 'Cuối khóa', value: 3 }
];

const dbTopics = ref([]);
const selectedTopicId = ref(null);
const questionsMapByTopic = ref({});
const loadingQuestions = ref(false);

const addDialogVisible = ref(false);
const editDialogVisible = ref(false);
const currentStep = ref(1);
const editingExamId = ref(null);
const submitting = ref(false);

const quizData = ref({
    title: '',
    description: '',
    duration: 45,
    minScore: 5.0,
    maxAttempts: 2,
    targetGroup: 1,
    schoolYear: 2026,
    startTime: null,
    endTime: null,
    classIds: [],
    questionIds: []
});

const fetchAllQuizzes = async () => {
    const token = localStorage.getItem('token');
    loadingExams.value = true;
    try {
        const response = await fetch(`http://localhost:8080/admin/quizzes?page=0&size=100`, {
            method: 'GET',
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            exams.value = data.content || data.data || data;
        }
    } catch (error) {
        console.error('Lỗi khi tải danh sách bài thi:', error);
    } finally {
        loadingExams.value = false;
    }
};

const fetchClassesByStartYears = async () => {
    if (!quizData.value.schoolYear) return;

    const currentInputYear = quizData.value.schoolYear;
    const targetGroup = quizData.value.targetGroup;

    let validYears = [];
    if (targetGroup === 1) {
        validYears = [currentInputYear];
    } else if (targetGroup === 2) {
        validYears = [currentInputYear - 1, currentInputYear - 2];
    } else if (targetGroup === 3) {
        validYears = [currentInputYear - 3];
    }

    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/classes/bystartyears?startYears=${validYears.join(',')}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            filteredClasses.value = await response.json();
        } else {
            console.error('Lỗi khi tải danh sách lớp từ Backend');
            filteredClasses.value = [];
        }
    } catch (error) {
        console.error('Mất kết nối tới server:', error);
    }
};

const fetchTopicsFromBackend = async () => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/topics/list?page=0&size=1000`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            dbTopics.value = data.content || data.data || data;

            if (dbTopics.value.length > 0) {
                selectedTopicId.value = dbTopics.value[0].id;
            }
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách chuyên đề.', life: 3000 });
    }
};

const fetchQuestionsByTopicId = async (topicId) => {
    if (!topicId) return;

    const token = localStorage.getItem('token');
    loadingQuestions.value = true;
    try {
        const response = await fetch(`http://localhost:8080/admin/questions/${topicId}?page=0&size=1000`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const data = await response.json();
            const list = data.content || data.data || data;

            questionsMapByTopic.value[topicId] = list.map((q) => ({
                id: q.id,
                content: q.questionText
            }));
        }
    } catch (error) {
        console.error(`Lỗi lấy danh sách câu hỏi cho chuyên đề ${topicId}:`, error);
    } finally {
        loadingQuestions.value = false;
    }
};

watch(
    () => [quizData.value.schoolYear, quizData.value.targetGroup],
    ([newYear, newGroup]) => {
        if (newYear && newGroup) {
            fetchClassesByStartYears();
            quizData.value.classIds = [];
        }
    }
);
watch(selectedTopicId, (newTopicId) => {
    if (newTopicId) {
        if (!questionsMapByTopic.value[newTopicId]) {
            fetchQuestionsByTopicId(newTopicId);
        }
    }
});
const activeQuestions = computed(() => {
    return questionsMapByTopic.value[selectedTopicId.value] || [];
});

// MỞ DIALOG THÊM
const openNewQuiz = () => {
    editingExamId.value = null;
    currentStep.value = 1;
    quizData.value = {
        title: '',
        description: '',
        duration: 45,
        minScore: 5.0,
        maxAttempts: 2,
        targetGroup: 1,
        schoolYear: new Date().getFullYear(),
        startTime: null,
        endTime: null,
        classIds: [],
        questionIds: []
    };
    addDialogVisible.value = true;
    if (dbTopics.value.length > 0) {
        selectedTopicId.value = dbTopics.value[0].id;
        fetchQuestionsByTopicId(selectedTopicId.value);
    }
};

const editQuiz = (exam) => {
    editingExamId.value = exam.id;
    currentStep.value = 1;

    const temp = JSON.parse(JSON.stringify(exam));
    temp.startTime = temp.startTime ? new Date(temp.startTime) : null;
    temp.endTime = temp.endTime ? new Date(temp.endTime) : null;
    quizData.value = temp;

    if (selectedTopicId.value) {
        fetchQuestionsByTopicId(selectedTopicId.value);
    }
    editDialogVisible.value = true;
};

const deleteQuiz = async (id) => {
    if (!confirm('Bạn có thực sự muốn xóa bài thi này?')) return;

    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/quizzes/delete/${id}`, {
            method: 'DELETE',
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa bài thi thành công.', life: 3000 });
            fetchAllQuizzes();
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể xóa bài thi này.', life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ.', life: 3000 });
    }
};

const nextStep = (isEditMode = false) => {
    if (!quizData.value.title?.trim()) {
        toast.add({ severity: 'warn', summary: 'Yêu cầu', detail: 'Vui lòng điền tên bài thi' });
        return;
    }
    if (!quizData.value.startTime || !quizData.value.endTime) {
        toast.add({ severity: 'warn', summary: 'Yêu cầu', detail: 'Vui lòng chọn đầy đủ thời gian bắt đầu và kết thúc' });
        return;
    }

    if (!isEditMode && quizData.value.classIds.length === 0) {
        toast.add({ severity: 'warn', summary: 'Yêu cầu', detail: 'Vui lòng chọn ít nhất một lớp học phù hợp' });
        return;
    }

    currentStep.value = 2;
    if (selectedTopicId.value) {
        fetchQuestionsByTopicId(selectedTopicId.value);
    }
};

const prevStep = () => {
    currentStep.value = 1;
};

const formatToISO = (date) => {
    if (!date) return null;
    const offset = date.getTimezoneOffset() * 60000;
    return new Date(date.getTime() - offset).toISOString().slice(0, 19);
};

const saveQuiz = async (isEditMode) => {
    if (quizData.value.questionIds.length === 0) {
        toast.add({ severity: 'warn', summary: 'Yêu cầu', detail: 'Vui lòng chọn ít nhất một câu hỏi từ ngân hàng!' });
        return;
    }
    if (!validateExamTime()) {
        return;
    }
    submitting.value = true;
    const token = localStorage.getItem('token');

    const payload = {
        ...quizData.value,
        startTime: formatToISO(quizData.value.startTime),
        endTime: formatToISO(quizData.value.endTime)
    };

    try {
        const url = isEditMode ? `http://localhost:8080/admin/quizzes/update/${editingExamId.value}` : `http://localhost:8080/admin/quizzes/create`;
        const method = isEditMode ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: isEditMode ? 'Đã cập nhật thông tin đề thi!' : 'Tạo mới đề thi thành công!',
                life: 3000
            });
            if (isEditMode) {
                editDialogVisible.value = false;
            } else {
                addDialogVisible.value = false;
            }
            fetchAllQuizzes();
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể lưu đề thi.', life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ khi gửi dữ liệu.', life: 3000 });
    } finally {
        submitting.value = false;
    }
};
const validateExamTime = () => {
    if (!quizData.value.startTime || !quizData.value.endTime) {
        alert('Vui lòng chọn đầy đủ thời gian bắt đầu và kết thúc!');
        return false;
    }

    const now = new Date();
    const startTime = new Date(quizData.value.startTime);
    const endTime = new Date(quizData.value.endTime);

    now.setSeconds(0, 0);
    startTime.setSeconds(0, 0);
    endTime.setSeconds(0, 0);

    if (startTime < now) {
        alert('Thời gian bắt đầu không được nằm trong quá khứ!');
        return false;
    }

    if (endTime <= startTime) {
        alert('Thời gian kết thúc phải diễn ra sau thời gian bắt đầu!');
        return false;
    }

    return true; // Hợp lệ
};

onMounted(() => {
    fetchAllQuizzes();
    fetchTopicsFromBackend();
    fetchClassesByStartYears();
});
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-5 pb-3 border-b border-gray-200">
            <h2 class="text-2xl font-bold m-0 text-gray-800">Quản lý bài thi</h2>
            <Button label="Thêm bài thi" icon="pi pi-plus" severity="success" @click="openNewQuiz" />
        </div>

        <div v-if="loadingExams" class="text-center py-8">
            <i class="pi pi-spin pi-spinner text-3xl"></i>
            <p class="mt-2 text-gray-500">Đang đồng bộ dữ liệu bài thi từ máy chủ...</p>
        </div>

        <div v-else class="grid grid-cols-12 gap-4 mb-4">
            <div v-for="item in exams" :key="item.id" class="col-span-12 md:col-span-6 lg:col-span-4 flex">
                <div :class="['exam-card w-full flex flex-col justify-between border rounded-lg overflow-hidden shadow-sm', item.targetGroup === 1 ? 'border-amber-200 bg-[#fdfaf2]' : 'border-cyan-200 bg-[#e2f3f5]']">
                    <div class="p-5 text-center min-h-[100px] flex items-center justify-center">
                        <h3 class="text-lg font-bold m-0 line-clamp-3 text-gray-800">{{ item.title }}</h3>
                    </div>

                    <div class="bg-white text-sm text-gray-700 p-3 border-t border-b flex flex-col gap-2">
                        <div class="text-center font-semibold">Thời lượng: {{ item.duration }} phút</div>
                        <div class="flex justify-between px-3 text-xs text-gray-500">
                            <span
                                >Số lần làm: <b>{{ item.maxAttempts }} lần</b></span
                            >
                            <span
                                >Đối tượng: <b>{{ item.targetGroup === 1 ? 'Đầu khóa' : item.targetGroup === 2 ? 'Giữa khóa' : 'Cuối khóa' }}</b></span
                            >
                        </div>
                        <div class="text-xs text-center text-gray-500 mt-1">Bắt đầu: {{ item.startTime ? new Date(item.startTime).toLocaleString('vi-VN') : '---' }}</div>
                        <div class="text-xs text-center text-gray-500">Kết thúc: {{ item.endTime ? new Date(item.endTime).toLocaleString('vi-VN') : '---' }}</div>
                    </div>

                    <div class="p-4 flex flex-col gap-2">
                        <div class="flex gap-2 w-full">
                            <Button icon="pi pi-pencil" label="Sửa" outlined severity="info" size="small" class="flex-1" @click="editQuiz(item)" />
                            <Button icon="pi pi-trash" label="Xóa" outlined severity="danger" size="small" class="flex-1" @click="deleteQuiz(item.id)" />
                        </div>
                    </div>
                </div>
            </div>
            <div v-if="exams.length === 0" class="col-span-12 text-center py-8 text-gray-400">Chưa có dữ liệu bài thi được tạo trên hệ thống.</div>
        </div>

        <Dialog v-model:visible="addDialogVisible" header="Thêm bài thi" :modal="true" :style="{ width: '820px' }" class="custom-dialog">
            <!-- BƯỚC 1: THÔNG TIN CHUNG -->
            <div v-if="currentStep === 1" class="form-container p-fluid bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">1. Thông tin chung & Đối tượng</h5>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-1 text-gray-700">Tên bài thi <span class="text-red-500">*</span></label>
                    <input type="text" class="custom-input p-inputtext w-full" v-model="quizData.title" placeholder="Nhập tên bài thi..." />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-1 text-gray-700">Mô tả</label>
                    <textarea class="custom-input p-inputtext w-full" v-model="quizData.description" rows="2" placeholder="Nhập mô tả cho bài thi..."></textarea>
                </div>

                <div class="grid mb-1" style="display: flex">
                    <div style="flex: 1; padding-right: 10px">
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời lượng (phút) <span class="text-red-500">*</span></label>
                            <InputNumber v-model="quizData.duration" class="custom-input w-full" />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Điểm tối thiểu đạt</label>
                            <InputNumber v-model="quizData.minScore" :minFractionDigits="1" :maxFractionDigits="1" class="custom-input w-full" />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Số lần thi tối đa</label>
                            <InputNumber v-model="quizData.maxAttempts" class="custom-input w-full" />
                        </div>
                    </div>
                    <div style="flex: 1; padding-left: 10px">
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Năm học</label>
                            <InputNumber v-model="quizData.schoolYear" :useGrouping="false" class="custom-input w-full" />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời gian bắt đầu <span class="text-red-500">*</span></label>
                            <Calendar v-model="quizData.startTime" showTime hourFormat="24" class="w-full" fluid />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời gian kết thúc <span class="text-red-500">*</span></label>
                            <Calendar v-model="quizData.endTime" showTime hourFormat="24" class="w-full" fluid />
                        </div>
                    </div>
                </div>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-2 text-gray-700">Đối tượng sinh viên</label>
                    <div class="flex gap-4 p-2 bg-white border border-gray-300 rounded">
                        <div v-for="g in groupOptions" :key="g.value" class="flex items-center gap-2">
                            <RadioButton v-model="quizData.targetGroup" :inputId="'add-group-' + g.value" name="targetGroup" :value="g.value" />
                            <label :for="'add-group-' + g.value" class="text-sm font-semibold select-none cursor-pointer">{{ g.label }}</label>
                        </div>
                    </div>
                </div>
                <div class="field mb-3 p-3 bg-blue-50 border-round">
                    <div class="flex items-center">
                        <input type="checkbox" id="allowOthers" v-model="quizData.allowOthersInGroup" class="cursor-pointer" />
                        <label for="allowOthers" class="ml-2 font-bold text-sm cursor-pointer"> Học sinh bảo lưu/học lùi khóa thuộc nhóm {{ quizData.targetGroup }} được làm bài. </label>
                    </div>
                </div>
                <div class="field mb-1">
                    <label class="font-bold block text-sm mb-2 text-gray-700">Danh sách Lớp học phù hợp (Khóa {{ quizData.schoolYear }}) </label>
                    <div class="border border-gray-300 p-2 bg-white rounded max-h-[120px] overflow-y-auto">
                        <div v-for="cls in filteredClasses" :key="cls.id" class="flex items-center mb-1">
                            <input type="checkbox" :id="'add-cls-' + cls.id" :value="cls.id" v-model="quizData.classIds" class="cursor-pointer" />
                            <label :for="'add-cls-' + cls.id" class="ml-2 text-sm select-none cursor-pointer">{{ cls.classCode || cls.code }} - {{ cls.className || cls.name }}</label>
                        </div>
                        <div v-if="filteredClasses.length === 0" class="text-xs text-red-500 p-1">Không tìm thấy lớp học nào thuộc nhóm đã chọn trong năm học {{ quizData.schoolYear }}.</div>
                    </div>
                </div>
            </div>

            <!-- BƯỚC 2: CHỌN CÂU HỎI -->
            <div v-if="currentStep === 2" class="form-container bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">2. Chọn câu hỏi từ các Chuyên đề</h5>
                <div class="grid grid-cols-12 gap-4">
                    <div class="col-span-4 flex flex-col gap-2 text-left">
                        <label class="font-bold text-sm text-gray-700">Chuyên đề câu hỏi</label>
                        <Listbox v-model="selectedTopicId" :options="dbTopics" optionLabel="topicName" optionValue="id" class="w-full h-[320px] bg-white border border-gray-300 rounded overflow-y-auto" />
                    </div>
                    <div class="col-span-8 flex flex-col gap-2 text-left">
                        <label class="font-bold text-sm text-gray-700">Danh sách câu hỏi thuộc chuyên đề</label>
                        <div class="border border-gray-300 p-3 bg-white rounded h-[320px] overflow-y-auto">
                            <div v-if="loadingQuestions" class="text-center py-8 text-gray-400"><i class="pi pi-spin pi-spinner mr-2"></i> Đang tải câu hỏi...</div>
                            <div v-else>
                                <div v-for="question in activeQuestions" :key="question.id" class="flex items-start mb-3 border-b border-gray-100 pb-2">
                                    <input type="checkbox" :id="'add-q-' + question.id" :value="question.id" v-model="quizData.questionIds" class="mt-1 cursor-pointer" />
                                    <label :for="'add-q-' + question.id" class="ml-2 text-sm cursor-pointer select-none text-gray-700 hover:text-gray-900 leading-snug">
                                        {{ question.content }}
                                    </label>
                                </div>
                                <div v-if="activeQuestions.length === 0" class="text-center py-10 text-gray-400 italic">Chưa có câu hỏi nào thuộc chuyên đề này trong hệ thống.</div>
                            </div>
                        </div>
                        <div class="text-xs text-blue-600 font-semibold text-right mt-1">Đã chọn: {{ quizData.questionIds.length }} câu hỏi</div>
                    </div>
                </div>
            </div>

            <template #footer>
                <div class="flex justify-end gap-2 mt-3 pt-2 border-t border-gray-200">
                    <Button label="Hủy" icon="pi pi-times" text severity="secondary" @click="addDialogVisible = false" :disabled="submitting" />
                    <Button v-if="currentStep === 2" label="Quay lại" icon="pi pi-arrow-left" outlined severity="primary" @click="prevStep" :disabled="submitting" />
                    <Button v-if="currentStep === 1" label="Tiếp theo" icon="pi pi-arrow-right" severity="primary" @click="nextStep(false)" />
                    <Button v-if="currentStep === 2" label="Hoàn tất" icon="pi pi-check" severity="success" @click="saveQuiz(false)" :loading="submitting" />
                </div>
            </template>
        </Dialog>

        <Dialog v-model:visible="editDialogVisible" header="Sửa bài thi" :modal="true" :style="{ width: '820px' }" class="custom-dialog">
            <!-- BƯỚC 1: THÔNG TIN CHUNG -->
            <div v-if="currentStep === 1" class="form-container p-fluid bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">1. Thông tin chung & Đối tượng</h5>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-1 text-gray-700">Tên bài thi <span class="text-red-500">*</span></label>
                    <input type="text" class="custom-input p-inputtext w-full" v-model="quizData.title" placeholder="Nhập tên bài thi..." />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-1 text-gray-700">Mô tả</label>
                    <textarea class="custom-input p-inputtext w-full" v-model="quizData.description" rows="2" placeholder="Nhập mô tả cho bài thi..."></textarea>
                </div>

                <div class="grid mb-1" style="display: flex">
                    <div style="flex: 1; padding-right: 10px">
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời lượng (phút) <span class="text-red-500">*</span></label>
                            <InputNumber v-model="quizData.duration" class="custom-input w-full" />
                        </div>

                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-400">Điểm tối thiểu đạt</label>
                            <InputNumber v-model="quizData.minScore" :minFractionDigits="1" :maxFractionDigits="1" class="custom-input w-full" :disabled="true" />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-400">Số lần thi tối đa</label>
                            <InputNumber v-model="quizData.maxAttempts" class="custom-input w-full" :disabled="true" />
                        </div>
                    </div>

                    <div style="flex: 1; padding-left: 10px">
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-400">Năm học</label>
                            <InputNumber v-model="quizData.schoolYear" :useGrouping="false" class="custom-input w-full" :disabled="true" />
                        </div>

                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời gian bắt đầu <span class="text-red-500">*</span></label>
                            <Calendar v-model="quizData.startTime" showTime hourFormat="24" class="w-full" fluid />
                        </div>
                        <div class="field mb-3">
                            <label class="font-bold block text-sm mb-1 text-gray-700">Thời gian kết thúc <span class="text-red-500">*</span></label>
                            <Calendar v-model="quizData.endTime" showTime hourFormat="24" class="w-full" fluid />
                        </div>
                    </div>
                </div>

                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-2 text-gray-400">Đối tượng sinh viên</label>
                    <div class="flex gap-4 p-2 border border-gray-300 rounded bg-gray-100 opacity-70">
                        <div v-for="g in groupOptions" :key="g.value" class="flex items-center gap-2">
                            <RadioButton v-model="quizData.targetGroup" :inputId="'edit-group-' + g.value" name="targetGroup" :value="g.value" :disabled="true" />
                            <label :for="'edit-group-' + g.value" class="text-sm font-semibold select-none cursor-not-allowed text-gray-400">{{ g.label }}</label>
                        </div>
                    </div>
                </div>
                <div class="field mb-3 p-3 bg-gray-50 border-round opacity-80">
                    <div class="flex items-center">
                        <input type="checkbox" id="edit-allowOthers" v-model="quizData.allowOthersInGroup" :disabled="true" class="cursor-not-allowed" />
                        <label for="edit-allowOthers" class="ml-2 font-bold text-sm text-gray-500 cursor-not-allowed"> Cho phép toàn bộ học sinh cùng nhóm tham gia (Đã thiết lập khi tạo bài thi) </label>
                    </div>
                </div>
                <div class="field mb-1">
                    <label class="font-bold block text-sm mb-2 text-gray-400">Danh sách Lớp học (Khóa {{ quizData.schoolYear }})</label>
                    <div class="border border-gray-300 p-2 rounded max-h-[120px] overflow-y-auto bg-gray-100">
                        <div v-for="cls in filteredClasses" :key="cls.id" class="flex items-center mb-1">
                            <input type="checkbox" :id="'edit-cls-' + cls.id" :value="cls.id" v-model="quizData.classIds" :disabled="true" class="cursor-not-allowed" />
                            <label :for="'edit-cls-' + cls.id" class="ml-2 text-sm select-none cursor-not-allowed text-gray-400">{{ cls.classCode || cls.code }} - {{ cls.className || cls.name }}</label>
                        </div>
                        <div v-if="filteredClasses.length === 0" class="text-xs text-red-500 p-1">Không tìm thấy lớp học nào thuộc nhóm đã chọn trong năm học {{ quizData.schoolYear }}.</div>
                    </div>
                </div>
            </div>

            <div v-if="currentStep === 2" class="form-container bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">2. Chọn câu hỏi từ các Chuyên đề</h5>
                <div class="grid grid-cols-12 gap-4">
                    <div class="col-span-4 flex flex-col gap-2 text-left">
                        <label class="font-bold text-sm text-gray-700">Chuyên đề câu hỏi</label>
                        <Listbox v-model="selectedTopicId" :options="dbTopics" optionLabel="topicName" optionValue="id" class="w-full h-[320px] bg-white border border-gray-300 rounded overflow-y-auto" />
                    </div>
                    <div class="col-span-8 flex flex-col gap-2 text-left">
                        <label class="font-bold text-sm text-gray-700">Danh sách câu hỏi thuộc chuyên đề</label>
                        <div class="border border-gray-300 p-3 bg-white rounded h-[320px] overflow-y-auto">
                            <div v-if="loadingQuestions" class="text-center py-8 text-gray-400"><i class="pi pi-spin pi-spinner mr-2"></i> Đang tải câu hỏi...</div>
                            <div v-else>
                                <div v-for="question in activeQuestions" :key="question.id" class="flex items-start mb-3 border-b border-gray-100 pb-2">
                                    <input type="checkbox" :id="'edit-q-' + question.id" :value="question.id" v-model="quizData.questionIds" class="mt-1 cursor-pointer" />
                                    <label :for="'edit-q-' + question.id" class="ml-2 text-sm cursor-pointer select-none text-gray-700 hover:text-gray-900 leading-snug">
                                        {{ question.content }}
                                    </label>
                                </div>
                                <div v-if="activeQuestions.length === 0" class="text-center py-10 text-gray-400 italic">Chưa có câu hỏi nào thuộc chuyên đề này trong hệ thống.</div>
                            </div>
                        </div>
                        <div class="text-xs text-blue-600 font-semibold text-right mt-1">Đã chọn: {{ quizData.questionIds.length }} câu hỏi</div>
                    </div>
                </div>
            </div>

            <template #footer>
                <div class="flex justify-end gap-2 mt-3 pt-2 border-t border-gray-200">
                    <Button label="Hủy" icon="pi pi-times" text severity="secondary" @click="editDialogVisible = false" :disabled="submitting" />
                    <Button v-if="currentStep === 2" label="Quay lại" icon="pi pi-arrow-left" outlined severity="primary" @click="prevStep" :disabled="submitting" />
                    <Button v-if="currentStep === 1" label="Tiếp theo" icon="pi pi-arrow-right" severity="primary" @click="nextStep(true)" />
                    <Button v-if="currentStep === 2" label="Cập nhật" icon="pi pi-check" severity="success" @click="saveQuiz(true)" :loading="submitting" />
                </div>
            </template>
        </Dialog>
    </div>
</template>

<style scoped>
.line-clamp-3 {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
.custom-input {
    border: 1px solid #cbd5e1;
    padding: 0.5rem;
    border-radius: 4px;
}
.custom-input:focus {
    outline: none;
    border-color: #3b82f6;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}
.custom-input:disabled {
    background-color: #f3f4f6;
    color: #9ca3af;
    cursor: not-allowed;
}
:deep(.p-listbox) {
    border: none;
}
:deep(.p-listbox-list) {
    padding: 0 !important;
}
:deep(.p-listbox-item) {
    padding: 0.75rem 1rem !important;
    border-bottom: 1px solid #f1f5f9;
    font-size: 0.875rem;
}
</style>
