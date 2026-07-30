<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, onUnmounted, ref } from 'vue';
import { QrcodeStream } from 'vue-qrcode-reader';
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
const currentActivityId = ref(null);
const currentType = ref('STUDENT');
const modalHeader = ref('');
const totalRegistrationRecords = ref(0);
const showManualDialog = ref(false);
const showQRDialog = ref(false);
const studentCodeInput = ref('');
const cameraError = ref('');
const searchQuery = ref('');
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
    isUnlimited: false,
    assignedAssistantIds: []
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
        semester: null,
        isUnlimited: false,
        assignedAssistantIds: []
    };
    displayModal.value = true;
};
const isAttendanceExpired = (startTimeStr) => {
    if (!startTimeStr) return true;
    const now = new Date().getTime();
    const startTime = new Date(startTimeStr).getTime();
    const expireTime = startTime + 30 * 60 * 1000; // startTime + 30 phút

    // Trả về true nếu chưa tới giờ bắt đầu HOẶC đã quá 30 phút sau giờ bắt đầu
    return now < startTime || now > expireTime;
};
const openManualCheckin = (activityId) => {
    const act = supportedActivities.value.find(a => a.id === activityId);
    if (act && isAttendanceExpired(act.startTime)) {
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Hệ thống đã khóa điểm danh (Chỉ cho phép điểm danh 30p từ khi bắt đầu)', life: 3000 });
        return;
    }
    currentActivityId.value = activityId;
    studentCodeInput.value = '';
    showManualDialog.value = true;
};

const openQRScanner = (activityId) => {
    const act = supportedActivities.value.find(a => a.id === activityId);
    if (act && isAttendanceExpired(act.startTime)) {
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Hệ thống đã khóa điểm danh (Chỉ cho phép điểm danh 30p từ khi bắt đầu)', life: 3000 });
        return;
    }
    currentActivityId.value = activityId;
    cameraError.value = '';
    showQRDialog.value = true;
};
const submitManualCheckin = async () => {
    if (!studentCodeInput.value.trim()) {
        toast.add({ severity: 'warn', summary: 'Cảnh báo', detail: 'Vui lòng nhập Mã số sinh viên',life: 3000  });
        return;
    }
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/api/activities/${currentActivityId.value}/checkin/manual`, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ studentCode: studentCodeInput.value.trim() })
        });
        const data = await response.json();

        if (response.ok && data.status === 'success') {
            toast.add({ severity: 'success', summary: 'Thành công', detail: data.message, life: 3000 });
            showManualDialog.value = false;
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: data.message || 'Lỗi khi điểm danh', life: 3000 });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng', life: 3000 });
    }
};
const onDetect = async (detectedCodes) => {
    if (detectedCodes && detectedCodes.length > 0) {
        const qrTokenStr = detectedCodes[0].rawValue;
        showQRDialog.value = false; 
        try {
            const token = localStorage.getItem('token');
            const response = await fetch(`http://localhost:8080/api/activities/${currentActivityId.value}/checkin/qr`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ qrToken: qrTokenStr })
            });
            const data = await response.json();

            if (response.ok && data.status === 'success') {
                toast.add({ severity: 'success', summary: 'Thành công', detail: data.message, life: 3000 });
            } else {
                toast.add({ severity: 'error', summary: 'Thất bại', detail: data.message || 'QR không hợp lệ', life: 4000 });
            }
        } catch (e) {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng khi gửi mã QR', life: 3000 });
        }
    }
};
const onCameraError = (error) => {
    if (error.name === 'NotAllowedError') cameraError.value = 'Bạn cần cấp quyền truy cập Camera cho trình duyệt.';
    else if (error.name === 'NotFoundError') cameraError.value = 'Không tìm thấy Camera trên thiết thiết bị này.';
    else cameraError.value = 'Lỗi Camera: ' + error.message;
};
const toLocalISOString = (date) => {
    if (!date) return null;
    const targetDate = new Date(date);
    const tzOffset = targetDate.getTimezoneOffset() * 60000; 
    const localISOTime = new Date(targetDate.getTime() - tzOffset).toISOString().slice(0, -1);
    return localISOTime; 
};
const studentOptions = ref([]); 
const searchStudents = async (event) => {
    if (!event.query || event.query.length < 2) {
        studentOptions.value = [];
        return;
    }
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/activities/students/search?keyword=${event.query}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const data = await response.json();
        studentOptions.value = Array.isArray(data) ? data : [];
    } catch (e) {
        console.error("Lỗi tìm kiếm sinh viên:", e);
        studentOptions.value = [];
    }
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
    schoolYearsList.value = [];
    for (let i = -1; i <= 3; i++) {
        const startYear = currentYear + i;
        const endYear = startYear + 1;
        schoolYearsList.value.push({
            label: `${startYear} - ${endYear}`,
            value: `${startYear}_${endYear}`
        });
    }
    selectedYear.value = `${currentYear}_${currentYear + 1}`; 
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
    const url = `http://localhost:8080/admin/activities/${activityId}/registrations/students`;

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(url, {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            registeredStudents.value = data.content;
            totalRegistrationRecords.value = data.totalElements;
            modalHeader.value ='Danh sách Sinh viên đã đăng kí';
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
        const queryParam = searchQuery.value ? `&keyword=${encodeURIComponent(searchQuery.value.trim())}` : '';
        const response = await fetch(`http://localhost:8080/admin/activities?page=${page}&size=${size}${queryParam}`, {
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
const uploadLoading = ref(false);

const handleBannerUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    uploadLoading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/api/files/upload', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` },
            body: formData
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            newActivity.value.bannerImage = result.fileUrl; 
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã lưu Banner sự kiện!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Lỗi tải ảnh', life: 3000 });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ', life: 3000 });
    } finally {
        uploadLoading.value = false;
    }
};
const handleSave = async () => {
    loading.value = true;
    try {
        const assistantIds = Array.isArray(newActivity.value.assignedAssistantIds) 
            ? newActivity.value.assignedAssistantIds.map(s => s.id) 
            : [];
        const deadlineValue = newActivity.value.isUnlimited ? newActivity.value.startTime : newActivity.value.registrationDeadline;
        const payload = {
            ...newActivity.value,
            assignedAssistantIds: assistantIds,
            pointReward: parseFloat(newActivity.value.pointReward),
            startTime: toLocalISOString(newActivity.value.startTime),
            endTime: toLocalISOString(newActivity.value.endTime),
            registrationDeadline: toLocalISOString(deadlineValue),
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
        toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa sự kiện',life: 3000  });
        loadActivities();
    } else {
        const errorData = await response.json();
        toast.add({ severity: 'error', summary: 'Lỗi', detail: errorData.message || 'Không thể xóa sự kiện đang diễn ra',life: 3000  });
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
        semester: activity.semester || null,
        assignedAssistantIds: activity.assignedAssistantIds ? activity.assignedAssistantIds : []
    };
    displayModal.value = true;
};
const onSearch = () => {
    currentPage.value = 0;
    loadActivities(0, rowsPerPage.value);
};
const onPageChange = (event) => {
    currentPage.value = event.page;
    loadActivities(event.page, event.rows);
};
const validateForm = () => {
    errors.value = {};
    let isValid = true;
    if (!newActivity.value.title?.trim()) {
        errors.value.title = 'Tên sự kiện không được để trống';
        isValid = false;
    }
    if (!newActivity.value.startTime) {
        errors.value.startTime = 'Thời gian bắt đầu không được để trống';
        isValid = false;
    }
    if (!newActivity.value.endTime) {
        errors.value.endTime = 'Thời gian kết thúc không được để trống';
        isValid = false;
    }
    if(!newActivity.value.isUnlimited) {
        if (!newActivity.value.registrationDeadline) {
            errors.value.registrationDeadline = 'Hạn chót đăng ký không được để trống';
            isValid = false;
        }

        if (newActivity.value.startTime && newActivity.value.endTime && newActivity.value.registrationDeadline) {
            const start = new Date(newActivity.value.startTime).getTime();
            const end = new Date(newActivity.value.endTime).getTime();
            const deadline = new Date(newActivity.value.registrationDeadline).getTime();

            if (deadline > start) {
                errors.value.registrationDeadline = 'Hạn chót đăng ký phải diễn ra trước thời gian bắt đầu';
                isValid = false;
            }
            if (end < start) {
                errors.value.endTime = 'Thời gian kết thúc phải diễn ra sau thời gian bắt đầu';
                isValid = false;
            }
        }
    }else {
        if (newActivity.value.startTime && newActivity.value.endTime) {
            const start = new Date(newActivity.value.startTime).getTime();
            const end = new Date(newActivity.value.endTime).getTime();
            if (end < start) {
                errors.value.endTime = 'Thời gian kết thúc phải diễn ra sau thời gian bắt đầu';
                isValid = false;
            }
        }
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
    if (!isValid) {
        toast.add({
            severity: 'warn',
            summary: 'Cảnh báo',
            detail: 'Vui lòng kiểm tra và điền đầy đủ các thông tin bắt buộc!',
            life: 3000
        });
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
        <div class="flex justify-between items-center mb-4 gap-2 flex-wrap">
            <div class="flex items-center gap-2 w-full sm:w-auto flex-1 max-w-md">
                <IconField iconPosition="left" class="w-full">
                    <InputIcon class="pi pi-search" />
                    <InputText v-model="searchQuery" placeholder="Tìm theo tên sự kiện, địa điểm, loại..." class="w-full text-sm p-2 border border-surface rounded"@keyup.enter="onSearch"/>
                </IconField>
                <Button label="Tìm" icon="pi pi-search" size="small" @click="onSearch" />
                <Button v-if="searchQuery" icon="pi pi-times" outlined severity="secondary" size="small" @click="searchQuery = ''; onSearch();" title="Xóa tìm kiếm"/>
            </div>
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
                                    <img :src="item.bannerImage || item.banner_image || 'https://via.placeholder.com/400x200'" class="w-full h-10rem object-cover rounded-xl shadow-sm border border-surface-200 mb-2" />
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
                                    </div>

                                    <div class="flex gap-2 mt-3">
                                        <Button icon="pi pi-pencil" outlined size="small" :disabled="item.status === 'COMPLETED' || item.status === 'CANCELLED'" @click="openEditModal(item)" />
                                        <Button icon="pi pi-trash" outlined severity="danger" size="small" :disabled="item.status === 'COMPLETED' || item.status === 'CANCELLED'" @click="deleteActivity(item.id)" />
                                        <Button icon="pi pi-users" outlined severity="success" size="small" @click="openRegistrationsModal(item.id, 'STUDENT')" title="Danh sách SV" />
                                        <template v-if="!isAttendanceExpired(item.startTime)">
                                            <Button icon="pi pi-qrcode" severity="info" size="small" @click="openQRScanner(item.id)" title="Quét mã QR" />
                                            <Button icon="pi pi-pen-to-square" severity="warning" size="small" @click="openManualCheckin(item.id)" title="Nhập MSSV" />
                                        </template>
                                        <span v-else class="text-xs font-bold text-red-500 bg-red-50 px-2 py-1 rounded border border-red-200 flex items-center">
                                            <i class="pi pi-lock mr-1"></i>Đã khóa điểm danh
                                        </span> 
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
                    <img :src="s.data.bannerImage || s.data.banner_image || 'https://via.placeholder.com/150x80'" class="w-16 h-10 object-cover rounded-xl shadow-sm border border-surface-200 shadow-1" />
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

            <Column header="Thông tin sinh viên">
                <template #body="s">
                    <div class="text-xs font-medium">
                        <span class="text-green-600">SV: {{ s.data.isUnlimited ? 'Vô hạn' : s.data.currentParticipants + '/' + s.data.maxParticipants }}</span><br />
                    </div>
                </template>
            </Column>
            <Column header="Thao tác" class="text-center w-[120px]">
                <template #body="s">
                    <div class="flex gap-2 justify-center">
                        <Button icon="pi pi-pencil" outlined size="small" :disabled="s.data.status === 'COMPLETED' || s.data.status === 'CANCELLED'" @click="openEditModal(s.data)" />
                        <Button icon="pi pi-trash" outlined severity="danger" size="small" :disabled="s.data.status === 'COMPLETED' || s.data.status === 'CANCELLED'" @click="deleteActivity(s.data.id)" />
                        <Button icon="pi pi-users" severity="success" outlined @click="openRegistrationsModal(s.data.id, 'STUDENT')" title="SV" />
                        
                    </div>
                </template>
            </Column>
            <Column header="Điểm danh" class="text-center w-[150px]">
                <template #body="s">
                    <div v-if="!isAttendanceExpired(s.data.startTime)" class="flex gap-2 justify-center">
                        <Button icon="pi pi-qrcode" severity="info" outlined size="small" @click="openQRScanner(s.data.id)" title="Quét mã QR" />
                        <Button icon="pi pi-pen-to-square" severity="warning" outlined size="small" @click="openManualCheckin(s.data.id)" title="Nhập MSSV" />
                    </div>
                    <span v-else class="text-xs font-bold text-red-500 bg-red-100 px-2 py-1 rounded">
                        <i class="pi pi-lock mr-1"></i>Đã khóa điểm danh
                    </span>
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
                    <div class="flex gap-2 items-center">
                        <input type="file" accept="image/png, image/jpeg" @change="handleBannerUpload" class="w-full text-xs text-gray-600 file:cursor-pointer file:mr-3 file:py-1.5 file:px-4 file:rounded-md file:border-0 file:font-bold file:bg-blue-100 file:text-blue-700 hover:file:bg-blue-200 transition-colors border border-gray-300 rounded p-1" :disabled="uploadLoading" />
                    </div>
                    <small v-if="uploadLoading" class="text-blue-500"><i class="pi pi-spin pi-spinner mr-1"></i>Đang tải ảnh lên Cloud...</small>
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
                        <Calendar v-model="newActivity.startTime" showTime hourFormat="24" placeholder="Chọn ngày & giờ" :class="{ 'p-invalid border-red-500': errors.startTime }" class="w-full" fluid />
                        <small v-if="errors.startTime" class="text-red-500 text-xs flex items-center mt-0.5"> <i class="pi pi-times-circle mr-1"></i> {{ errors.startTime }} </small>
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Thời gian kết thúc <span  class="text-red-500">*</span></label>
                        <Calendar v-model="newActivity.endTime" showTime hourFormat="24" placeholder="Chọn ngày & giờ" :class="{ 'p-invalid border-red-500': errors.endTime }" class="w-full" fluid />
                        <small v-if="errors.endTime" class="text-red-500 text-xs flex items-center mt-0.5"> <i class="pi pi-times-circle mr-1"></i> {{ errors.endTime }} </small>
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Hạn chót đăng ký <span v-if="!newActivity.isUnlimited" class="text-red-500">*</span></label>
                        <Calendar v-model="newActivity.registrationDeadline" showTime hourFormat="24" placeholder="Chọn ngày & giờ" :disabled="newActivity.isUnlimited"  :class="{ 'p-invalid border-red-500': errors.registrationDeadline }" class="w-full" fluid />
                        <small v-if="errors.registrationDeadline" class="text-red-500 text-xs flex items-center mt-0.5"> <i class="pi pi-times-circle mr-1"></i> {{ errors.registrationDeadline }} </small>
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
                    <div class="flex flex-col gap-1 w-full">
                        <label class="text-sm font-semibold">Chọn Sinh viên trợ lý điểm danh</label>
                            <AutoComplete v-model="newActivity.assignedAssistantIds" multiple :suggestions="studentOptions" @complete="searchStudents"optionLabel="fullName" dataKey="id" 
                                placeholder="Nhập tên hoặc MSSV để tìm..." 
                                class="w-full">
                                <template #option="slotProps">
                                    <div class="flex flex-col">
                                        <span class="font-bold">{{ slotProps.option.fullName }}</span>
                                        <small class="text-surface-500">{{ slotProps.option.studentCode }} - {{ slotProps.option.classCode }}</small>
                                    </div>
                                </template>
                            </AutoComplete>
                        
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
            </DataTable>
        </Dialog>
        <Dialog v-model:visible="showManualDialog" header="Điểm danh bằng MSSV" :modal="true" :style="{ width: '25rem' }">
                <span class="text-surface-500 block mb-4">Sử dụng trong trường hợp mã QR bị hỏng hoặc lỗi thiết bị.</span>
                <div class="flex flex-col gap-2 mb-4">
                    <label for="mssv" class="font-semibold">Mã số sinh viên (MSSV)</label>
                    <InputText id="mssv" v-model="studentCodeInput" placeholder="Ví dụ: DH521..." @keyup.enter="submitManualCheckin" />
                </div>
                <template #footer>
                    <Button label="Hủy" icon="pi pi-times" text severity="secondary" @click="showManualDialog = false" />
                    <Button label="Xác nhận" icon="pi pi-check" severity="success" @click="submitManualCheckin" />
                </template>
        </Dialog>
                <Dialog v-model:visible="showQRDialog" header="Quét mã QR Sinh viên" :modal="true" :style="{ width: '30rem' }">
                    <div class="flex flex-col items-center justify-center p-2 rounded-xl bg-surface-50">
                        <QrcodeStream v-if="showQRDialog" @detect="onDetect" @error="onCameraError" class="w-full h-64 md:h-80 rounded-lg overflow-hidden border bg-black"></QrcodeStream>
                        <div v-if="cameraError" class="mt-4 p-3 bg-red-100 text-red-700 rounded-lg text-center w-full">
                            <p class="font-bold">{{ cameraError }}</p>
                        </div>
                        <p v-else class="text-center text-sm text-surface-500 mt-4">Đưa mã QR của sinh viên vào khung hình để tự động quét.</p>
                    </div>
                    <template #footer>
                        <Button label="Đóng Camera" icon="pi pi-times" text severity="danger" @click="showQRDialog = false" />
                    </template>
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
