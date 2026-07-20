<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useToast } from 'primevue/usetoast';

const toast = useToast();
const loading = ref(false);
const students = ref([]);
const totalRecords = ref(0);
const rowsPerPage = ref(10);
const currentPage = ref(0);
const faculties = ref([]);    
const classes = ref([]);      
const academicYears = ref([]); 
const activities = ref([]);    
const academicStatusList = ref([]); 

const showGroupCol = computed(() => {
    return filters.value.facultyId !== null || 
           filters.value.classId !== null || 
           filters.value.groupId !== null ||
           filters.value.academicYearId !== null;
});
const isDeclaredList = ref([
    { label: 'Tất cả tình trạng cư trú', value: null },
    { label: 'Đã khai báo', value: true },
    { label: 'Chưa khai báo', value: false }
]);
const accommodationTypeList = ref([
    { label: 'Tất cả hình thức cư trú', value: null },
    { label: 'Nội trú (Ký túc xá)', value: 'INTERNAL' },
    { label: 'Ngoại trú (Trọ/Nhà dân)', value: 'EXTERNAL' }
]);
const groupList = ref([
    { label: 'Tất cả phân loại', value: null },
    { label: 'Đầu khóa', value: 1 },
    { label: 'Giữa khóa', value: 2 },
    { label: 'Cuối khóa', value: 3 }
]);
const filters = ref({
    facultyId: null,
    classId: null,
    academicYearId: null,
    academicStatus: null,
    schoolYear: null,
    groupId: null,
    accommodationType: null,
    isDeclared: null,
    activityId: null,
    month: null,
    year:null,
    isDeficientPoints: false,
});
const fetchAllClasses = async () => {
    const token = localStorage.getItem('token');
    const headers = { 'Authorization': `Bearer ${token}` };
    try {
        const res = await fetch('http://localhost:8080/admin/classes?size=1000', { headers });
        if (res.ok) {
            const data = await res.json();
            classes.value = (data.content || []).map(c => ({ label: c.classCode, value: c.id }));
        }
    } catch (e) {
        console.error("Lỗi khi tải lại tất cả lớp:", e);
    }
};
const onFacultyChange = async (facultyId) => {
            filters.value.classId = null;
            if (!facultyId) {
                await fetchAllClasses(); 
                return;
            }
            const token = localStorage.getItem('token');
            const res = await fetch(`http://localhost:8080/admin/classes/by-faculty?facultyId=${facultyId}`, {
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (res.ok) {
                const data = await res.json();
                classes.value = data.map(c => ({ label: c.classCode, value: c.id }));
            }
        };
const fetchDropdownData = async () => {
    const token = localStorage.getItem('token');
    const headers = { 'Authorization': `Bearer ${token}` };
    try {
        const resFaculty = await fetch('http://localhost:8080/admin/faculty?size=100', { headers });
        if (resFaculty.ok) {
            const data = await resFaculty.json();
            faculties.value = (data.content || []).map(f => ({ label: f.facultyName, value: f.id }));
        }
        await fetchAllClasses();
        const resAcademicYears = await fetch('http://localhost:8080/admin/academicyears/latest-10', { headers });
        if (resAcademicYears.ok) {
            const data = await resAcademicYears.json();
            academicYears.value = data.map(ay => ({ label: ay.name, value: ay.id }));
        }
        const resActivities = await fetch('http://localhost:8080/admin/activities?size=200', { headers });
        if (resActivities.ok) {
            const data = await resActivities.json();
            activities.value = (data.content || []).map(act => ({ label: act.title, value: act.id }));
        }
        const resStatuses = await fetch('http://localhost:8080/admin/students/academic-statuses', { headers });
        if (resStatuses.ok) {
            const data = await resStatuses.json();
            const mapLabel = {
                'STUDYING': 'Đang học',
                'SUSPENDED': 'Bảo lưu',
                'GRADUATED': 'Đã tốt nghiệp',
                'DROPPED_OUT': 'Thôi học'
            };
            academicStatusList.value = [
                { label: 'Tất cả trạng thái học tập', value: null },
                ...data.map(status => ({ label: mapLabel[status] || status, value: status }))
            ];
        }
    } catch (e) {
        console.error("Lỗi khi tải dữ liệu danh mục:", e);
        toast.add({ severity: 'error', summary: 'Lỗi danh mục', detail: 'Không thể đồng bộ danh sách danh mục từ server' });
    }
};
let timer = null;
watch([() => filters.value.month, () => filters.value.year], async ([newMonth, newYear]) => {
    if (timer) clearTimeout(timer);
    timer = setTimeout(async () => {
        if (newMonth && newYear) {
            const token = localStorage.getItem('token');
            const res = await fetch(`http://localhost:8080/admin/activities/by-month-year?month=${newMonth}&year=${newYear}`, {
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (res.ok) {
                const data = await res.json();
                activities.value = data.map(act => ({ label: act.title, value: act.id }));
                toast.add({ severity: 'info', summary: 'Đã tìm thấy sự kiện', detail: `Tìm thấy ${data.length} sự kiện trong tháng ${newMonth}/${newYear}`, life: 3000 });
            }
        }
    }, 500);
});
const showAccommodationCols = computed(() => {
    return filters.value.accommodationType !== null || 
           filters.value.isDeclared !== null;
});

const showActivityCols = computed(() => {
    return filters.value.activityId !== null;
});

const showPointsCols = computed(() => {
    return filters.value.activityId !== null || 
           filters.value.isDeficientPoints === true;
});
const loadStudents = async (page = 0, size = 10) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const payload = {
            ...filters.value,
            facultyId: filters.value.facultyId || null,
            classId: filters.value.classId || null,
            academicYearId: filters.value.academicYearId || null,
            groupId: filters.value.groupId || null,
            schoolYear: filters.value.schoolYear ? parseInt(filters.value.schoolYear) : null,
            activityId: filters.value.activityId || null,
            month: filters.value.month ? parseInt(filters.value.month) : null,
            year: filters.value.year ? parseInt(filters.value.year) : null,
        };

        const response = await fetch(`http://localhost:8080/admin/students/advanced-search?page=${page}&size=${size}`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            const data = await response.json();
            students.value = data.content || [];
            totalRecords.value = data.totalElements || 0;
            currentPage.value = page;
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách sinh viên' });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng' });
    } finally {
        loading.value = false;
    }
};
const handleExportExcel = async () => {
    try {
        const token = localStorage.getItem('token');
        const payload = {
            ...filters.value,
            facultyId: filters.value.facultyId || null,
            classId: filters.value.classId || null,
            academicYearId: filters.value.academicYearId || null,
            groupId: filters.value.groupId || null,
            schoolYear: filters.value.schoolYear ? parseInt(filters.value.schoolYear) : null,
            activityId: filters.value.activityId || null,
            month: filters.value.month ? parseInt(filters.value.month) : null,
            year: filters.value.year ? parseInt(filters.value.year) : null,
        };

        const response = await fetch(`http://localhost:8080/admin/students/export-excel`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `Bao_cao_danh_sach_SV_${new Date().getTime()}.xlsx`);
            document.body.appendChild(link);
            link.click();
            link.remove();
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xuất file báo cáo Excel', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể xuất file Excel lúc này' });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng' });
    }
};

const resetFilters = () => {
    filters.value = {
        facultyId: null,
        classId: null,
        academicYearId: null,
        academicStatus: null,
        schoolYear: null,
        groupId: null,
        accommodationType: null,
        isDeclared: null,
        activityId: null,
        month:null,
        year:null,
        isDeficientPoints: false
    };
    loadStudents(0, rowsPerPage.value);
};

const onPageChange = (event) => {
    rowsPerPage.value = event.rows;
    loadStudents(event.page, event.rows);
};

onMounted(() => {
    fetchDropdownData(); 
    loadStudents(0, rowsPerPage.value); 
});
</script>
<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-4">
            <div>
                <h2 class="text-xl font-bold">Thống kê & Xuất danh sách Sinh viên</h2>
                <p class="text-gray-500 text-xs mt-1">Tìm kiếm nâng cao liên thông dữ liệu Phân ban, Cư trú và Hoạt động rèn luyện</p>
            </div>
            <div class="flex gap-2">
                <Button label="Làm mới bộ lọc" icon="pi pi-refresh" severity="secondary" outlined @click="resetFilters" />
                <Button label="Xuất file Excel" icon="pi pi-file-excel" severity="success" @click="handleExportExcel" />
            </div>
        </div>
        <div class="bg-surface-50 p-4 rounded-xl border mb-4 text-left">
            <div class="text-sm font-bold text-surface-700 mb-3 flex items-center gap-2 border-b pb-2">
                <i class="pi pi-filter text-primary"></i> Thiết lập tiêu chí sàng lọc
            </div>
            
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="flex flex-col gap-3">
                    <span class="text-xs font-bold text-surface-400 uppercase tracking-wider"><i class="pi pi-id-card mr-1"></i>Hành chính</span>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Khoa / Ngành học</label>
                        <Select v-model="filters.facultyId" :options="faculties" optionLabel="label" optionValue="value" @change="onFacultyChange(filters.facultyId)" placeholder="Chọn khoa..." class="w-full" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Lớp học hành chính</label>
                        <Select v-model="filters.classId" :options="classes" optionLabel="label" optionValue="value" placeholder="Chọn lớp..." class="w-full" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Niên khóa khóa học</label>
                        <Select v-model="filters.academicYearId" :options="academicYears" optionLabel="label" optionValue="value" placeholder="Chọn niên khóa..." class="w-full" />
                    </div>
                </div>
                <div class="flex flex-col gap-3">
                    <span class="text-xs font-bold text-surface-400 uppercase tracking-wider"><i class="pi pi-book mr-1"></i>Học vụ & Trạng thái</span>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Trạng thái sinh viên</label>
                        <Select v-model="filters.academicStatus" :options="academicStatusList" optionLabel="label" optionValue="value" placeholder="Chọn trạng thái..." class="w-full" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Năm học xét trạng thái</label>
                        <InputText v-model="filters.schoolYear" type="number" placeholder="Ví dụ: 2026" class="w-full p-2 border rounded" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Phân loại khóa học</label>
                        <Select v-model="filters.groupId" :options="groupList" optionLabel="label" optionValue="value" placeholder="Chọn phân loại..." class="w-full" />
                    </div>
                </div>
                <div class="flex flex-col gap-3">
                    <span class="text-xs font-bold text-surface-400 uppercase tracking-wider"><i class="pi pi-home mr-1"></i>Địa bàn cư trú</span>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Tình trạng khai báo</label>
                        <Select v-model="filters.isDeclared" :options="isDeclaredList" optionLabel="label" optionValue="value" placeholder="Chọn trạng thái..." class="w-full" />
                    </div>
                    <div class="flex flex-col gap-1">
                        <label class="text-xs font-semibold text-surface-600">Hình thức cư trú</label>
                        <Select v-model="filters.accommodationType" :options="accommodationTypeList" optionLabel="label" optionValue="value" placeholder="Chọn hình thức..." class="w-full" />
                    </div>
                </div>
                <div class="flex flex-col gap-3">
                        <span class="text-xs font-bold text-surface-400 uppercase tracking-wider"><i class="pi pi-star mr-1"></i>Ngày Công Tác Xã Hội</span>
                        <div class="flex flex-col gap-1">
                            <label class="text-xs font-semibold text-surface-600">Tháng</label>
                            <InputText v-model="filters.month" type="number" placeholder="Ví dụ: 7" class="w-full p-2 border rounded" />
                        </div>
                        <div class="flex flex-col gap-1">
                            <label class="text-xs font-semibold text-surface-600">Năm</label>
                            <InputText v-model="filters.year" type="number" placeholder="Ví dụ: 2026" class="w-full p-2 border rounded" />
                        </div>
                        <small class="text-blue-500 italic text-[10px]">Nhập tháng/năm để lọc danh sách sự kiện trước</small>
                        <div class="flex flex-col gap-1 ">
                            <label class="text-xs font-semibold text-surface-600">Sự kiện cụ thể</label>
                            <Select v-model="filters.activityId" :options="activities" optionLabel="label" optionValue="value" placeholder="Chọn sự kiện..." class="w-full" />
                        </div>
                    <div class="flex items-center gap-2 mt-auto p-2 bg-red-50 rounded-lg border border-red-100">
                        <Checkbox v-model="filters.isDeficientPoints" binary id="deficientPoints" />
                        <label for="deficientPoints" class="text-xs font-bold text-red-600 cursor-pointer">
                            Sàng lọc SV CHƯA ĐỦ số ngày CTXH (< 10 ngày)
                        </label>
                    </div>
                </div>
            </div>
            <div class="flex justify-end gap-2 mt-4 pt-3 border-t">
                <Button label="Bắt đầu tìm kiếm" icon="pi pi-search" class="bg-blue-600 text-white border-none hover:bg-blue-700" @click="loadStudents(0, rowsPerPage)" />
            </div>
        </div>
        <DataTable :value="students" lazy paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" responsiveLayout="scroll" class="text-left simple-table">
            <Column header="STT" class="text-center w-[60px]">
                <template #body="s">
                    {{ currentPage * rowsPerPage + s.index + 1 }}
                </template>
            </Column>
            <Column field="studentCode" header="Mã số SV" class="font-bold"></Column>
            <Column field="fullName" header="Họ và tên" style="min-width: 12rem"></Column>
            <Column header="Ngày sinh" class="text-center">
                <template #body="s">
                    {{ s.data.birthDate ? new Date(s.data.birthDate).toLocaleDateString('vi-VN') : '---' }}
                </template>
            </Column>
            <Column header="Giới tính" class="text-center">
                <template #body="s">
                    {{ s.data.gender === 'MALE' ? 'Nam' : 'Nữ' }}
                </template>
            </Column>
            <Column field="classCode" header="Lớp" class="text-center"></Column>
            <Column field="academicYearName" header="Niên khóa" class="text-center"></Column>

                <!-- Cột sự kiện -->
            <Column v-if="showActivityCols" field="facultyName" header="Khoa" style="min-width: 10rem"></Column>
            <Column v-if="showActivityCols" field="activityTitle" header="Sự kiện tham dự" style="max-width: 15rem"></Column>
            <Column v-if="showActivityCols" header="Thời gian tham gia" class="text-center">
                <template #body="s">
                    {{ s.data.checkinTime ? new Date(s.data.checkinTime).toLocaleDateString('vi-VN') : '---' }}
                </template>
            </Column>
            <Column v-if="showActivityCols" header="Số ngày CTXH được tính" class="text-center font-bold">
                <template #body="s">
                    {{ s.data.pointsEarned ?? 0 }}
                </template>
            </Column>
            <Column v-if="!showActivityCols && filters.isDeficientPoints" header="Tổng số ngày tích lũy" class="text-center font-bold">
                <template #body="s">
                    {{ s.data.pointsEarned ?? 0 }} ngày
                </template>
            </Column>
            <Column v-if="!showActivityCols && filters.isDeficientPoints" header="Số ngày còn thiếu" class="text-center font-bold text-red-600">
                <template #body="s">
                    <span v-if="s.data.pointsMissing > 0">Thiếu {{ s.data.pointsMissing }} ngày</span>
                    <span v-else class="text-green-600">Đủ chỉ tiêu</span>
                </template>
            </Column>
            <Column v-if="showGroupCol" header="Nhóm" class="text-center">
                <template #body="s">
                    <span v-if="s.data.groupId === 1" class="font-semibold text-blue-600">Đầu khóa</span>
                    <span v-else-if="s.data.groupId === 2" class="font-semibold text-teal-600">Giữa khóa</span>
                    <span v-else-if="s.data.groupId === 3" class="font-semibold text-orange-600">Cuối khóa</span>
                    <span v-else class="text-gray-400 italic">Chưa phân loại</span>
                </template>
            </Column>

            <!-- Cột cư trú -->
            <Column v-if="showAccommodationCols" header="Trạng thái cư trú" class="text-center">
                <template #body="s">
                    <span :class="s.data.accommodationStatus === 'Đã khai báo' ? 'text-green-600 font-bold' : 'text-red-500'">
                        {{ s.data.accommodationStatus || 'Chưa khai báo' }}
                    </span>
                </template>
            </Column>
            <Column v-if="showAccommodationCols" header="Hình thức cư trú" class="text-center">
                <template #body="s">
                    {{ s.data.accommodationType === 'INTERNAL' ? 'Ký túc xá' : s.data.accommodationType === 'EXTERNAL' ? 'Ngoại trú' : 'N/A' }}
                </template>
            </Column>
        </DataTable>
    </div>
</template>

<style scoped>
.times-font,
.times-font :deep(*),
.times-font :deep(.p-component),
.times-font :deep(.p-inputtext),
.times-font :deep(.p-select-label),
.times-font :deep(.p-datatable) {
    font-family: 'Times New Roman', Times, serif !important;
}
:deep(.p-datatable .p-datatable-thead > tr > th.bg-indigo-50) {
    background-color: #f5f3ff !important;
    color: #4c1d95 !important;
}
:deep(.p-datatable .p-datatable-thead > tr > th.bg-orange-50) {
    background-color: #fff7ed !important;
    color: #7c2d12 !important;
}
:deep(.p-datatable .p-datatable-thead > tr > th.bg-teal-50) {
    background-color: #f0fdf4 !important;
    color: #14532d !important;
}
</style>