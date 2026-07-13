<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, onUnmounted, ref } from 'vue';

const activities = ref([]);
const layout = ref('list');
const options = ref(['list', 'grid']);
const displayModal = ref(false);
const loading = ref(false);
const totalRecords = ref(0);
const rowsPerPage = ref(6);
const currentPage = ref(0);
const isEditing = ref(false);
const editId = ref(null);
const errors = ref({});
const toast = useToast();
const displayListModal = ref(false);
const registeredStudents = ref([]);
const modalHeader = ref('');
const totalRegistrationRecords = ref(0);
const currentActivityId = ref(null);
const currentType = ref('STUDENT');
const newActivity = ref({
    title: '',
    bannerImage: '',
    location: '',
    activityType: '',
    pointReward: 0,
    startTime: null,
    endTime: null,
    registrationDeadline: null,
    maxParticipants: 300,
    maxStaffParticipants: 10,
    isUnlimited: false
});
const openCreateModal = () => {
    isEditing.value = false;
    editId.value = null;
    newActivity.value = {
        title: '',
        bannerImage: '',
        location: '',
        activityType: '',
        pointReward: 0,
        startTime: null,
        endTime: null,
        registrationDeadline: null,
        maxParticipants: 300,
        maxStaffParticipants: 10,
        semester: null,
        isUnlimited: false
    };
    displayModal.value = true;
};
const semestersList = ref([
    { label: 'Không thuộc học kỳ nào', value: null },
    { label: 'Học kỳ 1', value: 'HK1' },
    { label: 'Học kỳ 2', value: 'HK2' },
    { label: 'Học kỳ Hè', value: 'HK3' }
]);
const schoolYearsList = ref([]);
const selectedSemester = ref(null);
const selectedYear = ref(null);

const generateSchoolYears = () => {
    const currentYear = new Date().getFullYear();
    schoolYearsList.value = []; // Reset để tránh trùng lặp
    for (let i = -1; i <= 3; i++) {
        const startYear = currentYear + i;
        const endYear = startYear + 1;
        schoolYearsList.value.push({
            label: `${startYear} - ${endYear}`,
            value: `${startYear}_${endYear}`
        });
    }
    selectedYear.value = `${currentYear}_${currentYear + 1}`; // Gán mặc định năm nay
};
const getStatusBadge = (status) => {
    switch (status) {
        case 'UPCOMING':
            return { label: 'Sắp diễn ra', class: 'bg-blue-100 text-blue-700' };
        case 'ONGOING':
            return { label: 'Đang diễn ra', class: 'bg-green-100 text-green-700' };
        case 'COMPLETED':
            return { label: 'Đã kết thúc', class: 'bg-surface-200 text-surface-700' };
        case 'CANCELLED':
            return { label: 'Đã hủy', class: 'bg-red-100 text-red-700' };
        case 'REGISTRATION_CLOSED':
            return { label: 'Đóng đăng ký', class: 'bg-orange-100 text-orange-700' };
        default:
            return { label: status, class: 'bg-surface-100' };
    }
};
const openRegistrationsModal = async (activityId, type, page = 0, size = 10) => {
    loading.value = true;
    currentActivityId.value = activityId;
    currentType.value = type;
    const url = type === 'STUDENT' ? `http://localhost:8080/admin/activities/${activityId}/registrations/students` : `http://localhost:8080/admin/activities/${activityId}/registrations/staffs`;

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(url, {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            registeredStudents.value = data.content;
            totalRegistrationRecords.value = data.totalElements;
            modalHeader.value = type === 'STUDENT' ? 'Danh sách Sinh viên' : 'Danh sách Staff';
            displayListModal.value = true;
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách' });
    } finally {
        loading.value = false;
    }
};
const onRegistrationPageChange = (event) => {
    openRegistrationsModal(currentActivityId.value, currentType.value, event.page, event.rows);
};
const assignLeader = async (targetStaffId) => {
    if (!confirm('Xác nhận phân công Staff này làm Nhóm trưởng (Leader)?')) return;
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const allMemberIds = registeredStudents.value.map((s) => s.staffId);

        const payload = {
            targetStaffId: targetStaffId,
            memberIds: allMemberIds
        };

        const response = await fetch(`http://localhost:8080/admin/activities/${currentActivityId.value}/assign-leader`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
            body: JSON.stringify(payload)
        });
        const result = await response.json();
        if (response.ok && result.success) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message });
            openRegistrationsModal(currentActivityId.value, 'STAFF'); // Refresh lại danh sách
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Phân công thất bại' });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Kết nối máy chủ thất bại' });
    } finally {
        loading.value = false;
    }
};
let refreshInterval;
onMounted(() => {
    generateSchoolYears();
    loadActivities(currentPage.value, rowsPerPage.value);
    refreshInterval = setInterval(() => {
        loadActivities(currentPage.value, rowsPerPage.value);
    }, 60000); //tự động load lại sau mỗi 60s
});
onUnmounted(() => {
    // bỏ interval khi rời khỏi trang để tránh tốn tài nguyên
    clearInterval(refreshInterval);
});
const loadActivities = async (page = 0, size = 10) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/activities?page=${page}&size=${size}`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        const data = await response.json();
        const allActivities = data.content || [];
        activities.value = allActivities.filter((a) => a.status !== 'CANCELLED');
        totalRecords.value = data.totalElements || 0;
    } finally {
        loading.value = false;
    }
};
const handleSave = async () => {
    loading.value = true;
    try {
        const payload = {
            ...newActivity.value,
            pointReward: parseFloat(newActivity.value.pointReward),
            startTime: newActivity.value.startTime ? new Date(newActivity.value.startTime).toISOString() : null,
            endTime: newActivity.value.endTime ? new Date(newActivity.value.endTime).toISOString() : null,
            registrationDeadline: newActivity.value.registrationDeadline ? new Date(newActivity.value.registrationDeadline).toISOString() : null,
            semester: selectedSemester.value ? `${selectedSemester.value}_${selectedYear.value}` : null
        };
        if (!validateForm()) return;

        const url = isEditing.value ? `http://localhost:8080/admin/activities/update/${editId.value}` : 'http://localhost:8080/admin/activities/create';
        const method = isEditing.value ? 'PUT' : 'POST';
        const token = localStorage.getItem('token');
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(payload)
        });
        if (response.ok) {
            displayModal.value = false;
            await loadActivities();
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: 'Sự kiện đã được lưu vào hệ thống',
                life: 3000
            });
        } else {
            const err = await response.json();
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: err.message || 'Không thể lưu sự kiện',
                life: 3000
            });
        }
    } catch (error) {
        console.error('Lỗi:', error);
    } finally {
        loading.value = false;
    }
};
const deleteActivity = async (id) => {
    if (!confirm('Bạn có chắc chắn muốn xóa/hủy sự kiện này?')) return;
    const token = localStorage.getItem('token');
    const response = await fetch(`http://localhost:8080/admin/activities/delete/${id}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${token}` }
    });
    if (response.ok) {
        toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa sự kiện' });
        loadActivities();
    } else {
        const errorData = await response.json();
        toast.add({ severity: 'error', summary: 'Lỗi', detail: errorData.message || 'Không thể xóa sự kiện đang diễn ra' });
    }
};
const openEditModal = (activity) => {
    isEditing.value = true;
    editId.value = activity.id;

    selectedSemester.value = null;
    if (activity.semester) {
        const parts = activity.semester.split('_');
        if (parts.length === 3) {
            selectedSemester.value = parts[0];
            selectedYear.value = `${parts[1]}_${parts[2]}`;
        }
    } else {
        const currentYear = new Date().getFullYear();
        selectedYear.value = `${currentYear}_${currentYear + 1}`;
    }

    newActivity.value = {
        ...activity,
        bannerImage: activity.bannerImage || '',
        workdayPoint: activity.workdayPoint || 0,
        startTime: activity.startTime ? new Date(activity.startTime) : null,
        endTime: activity.endTime ? new Date(activity.endTime) : null,
        registrationDeadline: activity.registrationDeadline ? new Date(activity.registrationDeadline) : null,
        semester: activity.semester || null // <--- Thêm trường này
    };
    displayModal.value = true;
};
const onPageChange = (event) => {
    loadActivities(event.page, event.rows);
};
const validateForm = () => {
    errors.value = {};
    let isValid = true;

    if (!newActivity.value.title?.trim()) {
        errors.value.title = 'Tên sự kiện không được để trống';
        isValid = false;
    }
    if (newActivity.value.pointReward === null || newActivity.value.pointReward < 0) {
        errors.value.pointReward = 'Điểm không hợp lệ';
        isValid = false;
    }
    if (!newActivity.value.isUnlimited) {
        if (!newActivity.value.maxParticipants || newActivity.value.maxParticipants < 1) {
            errors.value.maxParticipants = 'Số lượng tối thiểu là 1';
            isValid = false;
        }
    }

    return isValid;
};
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between mb-4">
            <h2 class="text-xl font-bold">Quản lý sự kiện</h2>
            <Button label="Tạo sự kiện" icon="pi pi-plus" @click="openCreateModal" />
        </div>

        <div class="flex justify-end mb-3">
            <SelectButton v-model="layout" :options="options" :allowEmpty="false">
                <template #option="slotProps">
                    <i :class="slotProps.option === 'list' ? 'pi pi-list' : 'pi pi-table'"></i>
                </template>
            </SelectButton>
        </div>

        <DataView v-if="layout === 'grid'" lazy :value="activities" layout="grid" paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange">
            <template #grid="slotProps">
                <div class="grid grid-cols-12 gap-4 p-2 w-full text-left">
                    <div v-for="(item, index) in slotProps.items" :key="index" class="col-span-12 sm:col-span-6 lg:col-span-4 flex">
                        <div :class="{ 'opacity-50 grayscale': item.status === 'CANCELLED' }">
                            <div class="card border-1 surface-border p-3 border-round shadow-1 h-full flex flex-col justify-between">
                                <div class="flex-1">
                                    <img :src="item.bannerImage || 'https://via.placeholder.com/400x200'" class="w-full h-10rem object-cover border-round mb-2" />
                                    <div class="text-xl font-bold mt-2">
                                        {{ item.title }}
                                        <span v-if="item.semester" class="text-[12px] bg-purple-100 text-purple-700 px-2 py-0.5 rounded font-bold uppercase ml-2 align-middle inline-block">
                                            {{ item.semester.replace('_', ' ').replace('_', '-') }}
                                        </span>
                                    </div>
                                    <div class="mb-2">
                                        <span :class="['px-2 py-1 rounded text-[10px] font-bold uppercase', getStatusBadge(item.status).class]">
                                            {{ getStatusBadge(item.status).label }}
                                        </span>
                                    </div>
                                    <div class="text-sm text-surface-500 my-1"><i class="pi pi-map-marker mr-1"></i> {{ item.location }}</div>
                                    <div class="text-sm"><i class="pi pi-calendar mr-1"></i> Bắt Đầu: {{ new Date(item.startTime).toLocaleString() }}</div>
                                    <div class="text-sm"><i class="pi pi-calendar mr-1"></i> Kết Thúc: {{ new Date(item.endTime).toLocaleString() }}</div>
                                    <div class="text-sm font-semibold mt-1 text-red-500"><i class="pi pi-clock mr-1"></i> Hạn Đăng Kí: {{ new Date(item.registrationDeadline).toLocaleString() }}</div>
                                </div>

                                <div class="mt-auto">
                                    <div class="flex justify-between mt-2 border-top-1 surface-border pt-2 gap-2">
                                        <div class="w-full">
                                            <span class="text-green-600 block text-xs font-bold">Sinh Viên: {{ item.isUnlimited ? 'Tự do (Vô hạn)' : (item.currentParticipants + '/' + item.maxParticipants)}}</span>
                                        </div>
                                        <div class="w-full">
                                            <span class="text-blue-600 block text-xs font-bold">Tình Nguyện Viên: {{ item.staffCount }}/{{ item.maxStaffParticipants }}</span>
                                        </div>
                                    </div>

                                    <div class="flex gap-2 mt-3">
                                        <Button icon="pi pi-pencil" outlined size="small" :disabled="item.status === 'COMPLETED' || item.status === 'CANCELLED'" @click="openEditModal(item)" />
                                        <Button icon="pi pi-trash" outlined severity="danger" size="small" :disabled="item.status === 'COMPLETED' || item.status === 'CANCELLED'" @click="deleteActivity(item.id)" />

                                        <Button icon="pi pi-users" outlined severity="success" size="small" @click="openRegistrationsModal(item.id, 'STUDENT')" title="Danh sách SV" />
                                        <Button icon="pi pi-briefcase" outlined severity="info" size="small" @click="openRegistrationsModal(item.id, 'STAFF')" title="Danh sách Staff" />
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </template>
        </DataView>

        <DataTable v-else :value="activities" paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" responsiveLayout="scroll">
            <Column header="Hình ảnh" class="w-[100px]">
                <template #body="s">
                    <img :src="s.data.bannerImage || 'https://via.placeholder.com/150x80'" class="w-16 h-10 object-cover border-round shadow-1" />
                </template>
            </Column>

            <Column header="Sự kiện" style="min-width: 14rem">
                <template #body="s">
                    <div class="font-bold text-base text-surface-900 dark:text-surface-0">{{ s.data.title }}</div>
                    <span class="text-[11px] bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200 px-2 py-0.5 rounded font-medium mt-1 inline-block">
                        {{ s.data.activityType || 'Chưa phân loại' }}
                    </span>
                    <span v-if="s.data.semester" class="text-[11px] bg-purple-100 text-purple-800 px-2 py-0.5 rounded font-medium inline-block">
                        {{ s.data.semester.replace('_', ' ').replace('_', '-') }}
                    </span>
                </template>
            </Column>

            <Column header="Trạng thái" class="text-center">
                <template #body="s">
                    <span :class="['px-2 py-1 rounded text-[10px] font-bold uppercase', getStatusBadge(s.data.status).class]">
                        {{ getStatusBadge(s.data.status).label }}
                    </span>
                </template>
            </Column>
            <Column header="Địa điểm">
                <template #body="s">
                    <div class="text-sm text-surface-700 dark:text-surface-300"><i class="pi pi-map-marker mr-1 text-surface-400"></i>{{ s.data.location || 'Chưa cập nhật' }}</div>
                </template>
            </Column>

            <Column header="Điểm thưởng" class="text-center">
                <template #body="s">
                    <span class="font-semibold text-orange-600">+{{ s.data.pointReward || 0 }} ĐRL</span>
                </template>
            </Column>

            <Column header="Thời gian lịch trình" style="min-width: 15rem">
                <template #body="s">
                    <div class="text-xs text-surface-600 dark:text-surface-400 flex flex-col gap-0.5">
                        <div><i class="pi pi-calendar-plus mr-1 text-green-500"></i><b>BĐ:</b> {{ s.data.startTime ? new Date(s.data.startTime).toLocaleString() : '---' }}</div>
                        <div><i class="pi pi-calendar-minus mr-1 text-surface-400"></i><b>KT:</b> {{ s.data.endTime ? new Date(s.data.endTime).toLocaleString() : '---' }}</div>
                        <div class="text-red-500 font-medium mt-0.5"><i class="pi pi-clock mr-1"></i><b>Hạn ĐK:</b> {{ s.data.registrationDeadline ? new Date(s.data.registrationDeadline).toLocaleString() : '---' }}</div>
                    </div>
                </template>
            </Column>

            <Column header="Số lượng (SV/Staff)">
                <template #body="s">
                    <div class="text-xs font-medium">
                        <span class="text-green-600">SV: {{ s.data.currentParticipants || 0 }}/{{ s.data.maxParticipants }}</span
                        ><br />
                        <span class="text-blue-600">Staff: {{ s.data.staffCount || 0 }}/{{ s.data.maxStaffParticipants }}</span>
                    </div>
                </template>
            </Column>
            <Column header="Thao tác" class="text-center w-[120px]">
                <template #body="s">
                    <div class="flex gap-2 justify-center">
                        <Button icon="pi pi-pencil" outlined size="small" :disabled="s.data.status === 'COMPLETED' || s.data.status === 'CANCELLED'" @click="openEditModal(s.data)" />
                        <Button icon="pi pi-trash" outlined severity="danger" size="small" :disabled="s.data.status === 'COMPLETED' || s.data.status === 'CANCELLED'" @click="deleteActivity(s.data.id)" />
                        <Button icon="pi pi-users" severity="success" outlined @click="openRegistrationsModal(s.data.id, 'STUDENT')" title="SV" />
                        <Button icon="pi pi-briefcase" severity="info" outlined @click="openRegistrationsModal(s.data.id, 'STAFF')" title="Staff" />
                    </div>
                </template>
            </Column>
        </DataTable>

        <Dialog v-model:visible="displayModal" :header="isEditing ? 'Cập nhật thông tin sự kiện' : 'Phát hành sự kiện mới'" modal class="w-full sm:w-[85vw] md:w-[70vw] lg:w-[55vw]">
            <div class="flex flex-col gap-4 mt-2 text-left">
                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Tên sự kiện <span class="text-red-500">*</span></label>
                    <InputText v-model="newActivity.title" placeholder="Nhập tên chính thức của sự kiện..." class="w-full p-2 border border-surface rounded" />
                </div>

                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Đường dẫn ảnh nền (Banner URL)</label>
                    <InputText v-model="newActivity.bannerImage" placeholder="https://example.com/banner.jpg (Không bắt buộc)" class="w-full p-2 border border-surface rounded" />
                </div>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div class="flex flex-col gap-1 w-full">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Học kỳ</label>
                        <Select v-model="selectedSemester" :options="semestersList" optionLabel="label" optionValue="value" placeholder="Chọn học kỳ..." class="w-full" />
                    </div>

                    <div class="flex flex-col gap-1 w-full">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300" :class="{ 'text-surface-400': !selectedSemester }">Năm học</label>
                        <Select v-model="selectedYear" :options="schoolYearsList" optionLabel="label" optionValue="value" :disabled="!selectedSemester" class="w-full" />
                    </div>
                </div>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Loại sự kiện</label>
                        <InputText v-model="newActivity.activityType" placeholder="VD: Hội thảo, Tình nguyện, Học thuật..." class="w-full p-2 border border-surface rounded" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Địa điểm tổ chức</label>
                        <InputText v-model="newActivity.location" placeholder="VD: Hội trường A, Phòng 202-B1..." class="w-full p-2 border border-surface rounded" />
                    </div>
                </div>

                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Thời gian bắt đầu <span class="text-red-500">*</span></label>
                        <Calendar v-model="newActivity.startTime" showTime hourFormat="24" placeholder="Chọn ngày & giờ" class="w-full" fluid />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Thời gian kết thúc <span class="text-red-500">*</span></label>
                        <Calendar v-model="newActivity.endTime" showTime hourFormat="24" placeholder="Chọn ngày & giờ" class="w-full" fluid />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Hạn chót đăng ký <span class="text-red-500">*</span></label>
                        <Calendar v-model="newActivity.registrationDeadline" showTime hourFormat="24" placeholder="Chọn ngày & giờ" class="w-full" fluid />
                    </div>
                </div>
                <div class="flex items-center gap-2 my-2">
                    <input type="checkbox" id="isUnlimited" v-model="newActivity.isUnlimited" class="w-4 h-4" />
                    <label for="isUnlimited" class="font-semibold text-sm text-surface-700 dark:text-surface-300">
                        Sự kiện tự do (Không giới hạn số lượng, quét QR tự động nhận điểm)
                    </label>
                </div>
                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Số ngày công tác xã hội</label>
                        <InputNumber v-model="newActivity.pointReward" :min="0" :maxFractionDigits="2" locale="vi-VN" class="w-full" :class="{ 'p-invalid border-red-500': errors.pointReward }" fluid />
                        <small v-if="errors.pointReward" class="text-red-500 text-xs flex items-center mt-0.5"> <i class="pi pi-times-circle mr-1"></i> {{ errors.pointReward }} </small>
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Số lượng Sinh viên tối đa</label>
                        <InputNumber v-model="newActivity.maxParticipants" :min="1" :disabled="newActivity.isUnlimited" placeholder="Mặc định: 300" class="w-full" fluid />
                        <small v-if="errors.maxParticipants" class="text-red-500 text-xs flex items-center mt-0.5"> <i class="pi pi-times-circle mr-1"></i> {{ errors.maxParticipants }} </small>
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Số lượng Staff tối đa</label>
                        <InputNumber v-model="newActivity.maxStaffParticipants" :min="0" placeholder="Mặc định: 10" class="w-full" fluid />
                    </div>
                </div>
            </div>
            <template #footer>
                <div class="flex justify-end gap-2 mt-4 pt-2 border-t border-surface">
                    <Button label="Hủy bỏ" icon="pi pi-times" text severity="secondary" @click="displayModal = false" :disabled="loading" />
                    <Button :label="isEditing ? 'Cập nhật ngay' : 'Đăng tải hệ thống'" icon="pi pi-cloud-upload" class="bg-blue-600 text-white border-none hover:bg-blue-700" @click="handleSave" :loading="loading" />
                </div>
            </template>
        </Dialog>
        <Dialog v-model:visible="displayListModal" :header="modalHeader" modal class="w-[80vw]" appendTo="body">
            <DataTable :value="registeredStudents" lazy paginator :rows="10" :totalRecords="totalRegistrationRecords" @page="onRegistrationPageChange">
                <Column field="studentCode" header="Mã SV/Staff"></Column>
                <Column field="fullName" header="Họ tên"></Column>
                <Column field="classCode" header="Lớp"></Column>
                <Column field="gender" header="Giới tính"></Column>
                <Column field="email" header="Email"></Column>
                <Column field="birthDate" header="Ngày sinh"></Column>
                <Column field="registrationTime" header="Thời gian ĐK">
                    <template #body="s">
                        {{ new Date(s.data.registrationTime).toLocaleString('vi-VN') }}
                    </template>
                </Column>
                <Column field="attendanceStatus" header="Trạng thái"></Column>
                <Column v-if="currentType === 'STAFF'" header="Vai trò" alignFrozen="right">
                    <template #body="s">
                        <span v-if="s.data.leader" class="text-green-600 font-bold px-2 py-1 bg-green-100 rounded"> <i class="pi pi-star-fill"></i> Nhóm Trưởng </span>
                        <Button v-else label="Chọn Leader" icon="pi pi-user-plus" size="small" severity="warning" outlined @click="assignLeader(s.data.staffId)" />
                    </template>
                </Column>
            </DataTable>
        </Dialog>
    </div>
</template>

<style scoped>
.line-clamp-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
.line-clamp-3 {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
</style>
