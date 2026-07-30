<script setup>
import { onMounted, ref, computed } from 'vue';
import { useToast } from 'primevue/usetoast';
import * as XLSX from 'xlsx';
const accommodations = ref([]);
const loading = ref(false);
const totalRecords = ref(0);
const rowsPerPage = ref(10);
const currentPage = ref(0);
const toast = useToast();
const saveLoading = ref(false);
const facultiesList = ref([]);
const classesList = ref([]);
const academicYearsList = ref([]);
const periodData = ref({
    startDate: null,
    endDate: null
});

const handleUpdatePeriod = async () => {
    if (!periodData.value.startDate || !periodData.value.endDate) {
        toast.add({ severity: 'warn', summary: 'Thiếu dữ liệu', detail: 'Vui lòng chọn đầy đủ ngày mở và đóng cổng!',life: 3000  });
        return;
    }
    if (periodData.value.startDate >= periodData.value.endDate) {
        toast.add({ severity: 'warn', summary: 'Sai logic', detail: 'Ngày kết thúc phải lớn hơn ngày bắt đầu!',life: 3000  });
        return;
    }
    saveLoading.value = true;
    try {
        const token = localStorage.getItem('token');
        const formatLocalDate = (date) => {
            const pad = (num) => (num < 10 ? '0' : '') + num;
            return date.getFullYear() +
                '-' + pad(date.getMonth() + 1) +
                '-' + pad(date.getDate()) +
                ' ' + pad(date.getHours()) +
                ':' + pad(date.getMinutes()) +
                ':' + pad(date.getSeconds());
        };
        const payload = {
            startDate: formatLocalDate(periodData.value.startDate),
            endDate: formatLocalDate(periodData.value.endDate)
        };
        const res = await fetch('http://localhost:8080/admin/accommodation/period/update', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(payload) 
        });
        
        if (res.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Áp dụng thời hạn khai báo mới toàn trường thành công!',life: 3000  });
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể cập nhật cấu hình.',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối hệ thống máy chủ.',life: 3000  });
    } finally {
        saveLoading.value = false;
    }
};
const typeOptions = ref([
    { label: 'Tất cả loại hình', value: null },
    { label: 'Nội trú (KTX)', value: 'INTERNAL' },
    { label: 'Ngoại trú (Trọ tự do)', value: 'EXTERNAL' }
]);
const filteredClassesList = computed(() => {
    if (!filters.value.facultyId) {
        return classesList.value;
    }
    return classesList.value.filter(c => c.faculty && c.faculty.id === filters.value.facultyId);
});
const filters = ref({
    facultyId: null,
    classId: null,
    academicYearId: null,
    type: null,
    keyword: ''
});
const getTypeBadge = (type) => {
    switch (type) {
        case 'INTERNAL': return { label: 'Nội trú (KTX)', class: 'bg-green-100 text-green-700 font-bold' };
        case 'EXTERNAL': return { label: 'Ngoại trú', class: 'bg-blue-100 text-blue-700 font-bold' };
        default: return { label: type, class: 'bg-surface-100 text-surface-700' };
    }
};
const loadAccommodations = async (page = 0, size = 10) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        let url = `http://localhost:8080/admin/accommodation/list?page=${page + 1}&size=${size}`;
        if (filters.value.facultyId) url += `&facultyId=${filters.value.facultyId}`;
        if (filters.value.classId) url += `&classId=${filters.value.classId}`;
        if (filters.value.academicYearId) url += `&academicYearId=${filters.value.academicYearId}`;
        if (filters.value.type) url += `&type=${filters.value.type}`;
        if (filters.value.keyword?.trim()) url += `&keyword=${encodeURIComponent(filters.value.keyword.trim())}`;
        const response = await fetch(url, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            accommodations.value = data.content || [];
            totalRecords.value = data.totalElements || 0;
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể lấy dữ liệu cư trú',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối tới máy chủ!',life: 3000  });
    } finally {
        loading.value = false;
    }
};

const loadFilterDropdowns = async () => {
    try {
        const token = localStorage.getItem('token');
        const headers = { 'Authorization': `Bearer ${token}` };
        const resFaculties = await fetch('http://localhost:8080/admin/faculty?page=0&size=100', { headers }); 
        if (resFaculties.ok) {
            const data = await resFaculties.json();
            facultiesList.value = data.content || []; 
        }
        const resClasses = await fetch('http://localhost:8080/admin/classes?page=0&size=100', { headers }); 
        if (resClasses.ok) {
            const data = await resClasses.json();
            classesList.value = data.content || [];   
        }
        const resYears = await fetch('http://localhost:8080/admin/academicyears?page=0&size=100', { headers }); 
        if (resYears.ok) {
            const data = await resYears.json();
            academicYearsList.value = data.content || []; 
        }
    } catch (e) {
        console.error('Không thể đồng bộ danh sách bộ lọc phụ trợ:', e);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh mục bộ lọc từ máy chủ',life: 3000  });
    }
};
const handleFilterSubmit = () => {
    currentPage.value = 0;
    loadAccommodations(0, rowsPerPage.value);
};
const handleResetFilter = () => {
    filters.value = { facultyId: null, classId: null, academicYearId: null, type: null, keyword: '' };
    handleFilterSubmit();
};

const onPageChange = (event) => {
    currentPage.value = event.page;
    rowsPerPage.value = event.rows;
    loadAccommodations(event.page, event.rows);
};
const exportToExcel = () => {
    if (accommodations.value.length === 0) {
        toast.add({ severity: 'warn', summary: 'Cảnh báo', detail: 'Không có dữ liệu trong bảng để xuất file!' });
        return;
    }
    const excelData = accommodations.value.map((item, index) => ({
        'STT': index + 1,
        'Mã số SV': item.studentCode,
        'Họ và tên': item.fullName,
        'Khoa': item.facultyName,
        'Lớp sinh hoạt': item.classCode,
        'Hình thức ở': item.type === 'INTERNAL' ? 'Nội trú (KTX)' : 'Ngoại trú',
        'Địa chỉ cư trú cụ thể': item.fullAddress,
        'Tên chủ trọ / Người bảo lãnh': item.hostName || '---',
        'SĐT chủ trọ': item.hostPhone || '---',
        'Ngày cập nhật': item.updatedAt ? new Date(item.updatedAt).toLocaleString('vi-VN') : '---'
    }));
    const worksheet = XLSX.utils.json_to_sheet(excelData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Danh sách Cư Trú');
    const maxCols = [{ wch: 6 }, { wch: 15 }, { wch: 25 }, { wch: 25 }, { wch: 12 }, { wch: 15 }, { wch: 40 }, { wch: 25 }, { wch: 15 }, { wch: 20 }];
    worksheet['!cols'] = maxCols;
    XLSX.writeFile(workbook, `Bao_Cao_Nhan_Khau_Cu_Tru_${new Date().toISOString().slice(0,10)}.xlsx`);  
    toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã kết xuất báo cáo Excel tổng hợp nhân khẩu thành công!',life: 3000  });
};
onMounted(() => {
    loadFilterDropdowns();
    loadAccommodations(currentPage.value, rowsPerPage.value);
});
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-4 border-b pb-3">
            <h2 class="text-xl font-bold text-surface-900">Quản Lý Thông Tin Nơi Ở Sinh Viên</h2>
            <span class="text-xs text-surface-500 italic">Tổng số sinh viên đã khai báo: <b>{{ totalRecords }}</b></span>
        </div>

        <div class="mb-4 bg-blue-50/50 p-4 rounded-lg border border-blue-200 text-left">
            <div class="font-bold text-xs text-blue-800 uppercase mb-3 flex items-center gap-1">
                <i class="pi pi-clock"></i> Cấu hình thời hạn mở cổng khai báo toàn hệ thống
            </div>
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
                <div class="flex flex-col gap-1">
                    <label class="text-xs font-semibold text-surface-700">Thời gian mở cổng tự động</label>
                    <Calendar v-model="periodData.startDate" showTime hourFormat="24" dateFormat="dd/mm/yy" class="w-full text-xs" placeholder="Chọn ngày giờ mở cổng..." showIcon />
                </div>
                <div class="flex flex-col gap-1">
                    <label class="text-xs font-semibold text-surface-700">Thời gian đóng cổng tự động</label>
                    <Calendar v-model="periodData.endDate" showTime hourFormat="24" dateFormat="dd/mm/yy" class="w-full text-xs" placeholder="Chọn ngày giờ đóng cổng..." showIcon />
                </div>
                <div>
                    <Button label="Áp dụng thời hạn" icon="pi pi-save" severity="primary" size="small" class="w-full font-bold py-2" :loading="saveLoading" @click="handleUpdatePeriod" />
                </div>
            </div>
        </div>

        <div class="grid grid-cols-12 gap-3 mb-4 bg-surface-50 p-3 rounded-lg border border-surface text-left">
            <div class="col-span-12 md:col-span-2 flex flex-col gap-1">
                <label class="text-xs font-semibold text-surface-600">Khoa / Ban</label>
                <select v-model="filters.facultyId" class="w-full p-2 border border-surface rounded bg-white text-xs">
                    <option :value="null">Tất cả khoa</option>
                    <option v-for="f in facultiesList" :key="f.id" :value="f.id">{{ f.facultyName }}</option>
                </select>
            </div>

            <div class="col-span-12 md:col-span-2 flex flex-col gap-1">
                <label class="text-xs font-semibold text-surface-600">Lớp sinh hoạt</label>
                <select v-model="filters.classId" class="w-full p-2 border border-surface rounded bg-white text-xs">
                    <option :value="null">Tất cả lớp</option>
                    <option v-for="c in filteredClassesList" :key="c.id" :value="c.id">{{ c.classCode }}</option>
                </select>
            </div>

            <div class="col-span-12 md:col-span-2 flex flex-col gap-1">
                <label class="text-xs font-semibold text-surface-600">Niên khóa học</label>
                <select v-model="filters.academicYearId" class="w-full p-2 border border-surface rounded bg-white text-xs">
                    <option :value="null">Tất cả năm học</option>
                    <option v-for="ay in academicYearsList" :key="ay.id" :value="ay.id">{{ ay.name }}</option>
                </select>
            </div>

            <div class="col-span-12 md:col-span-2 flex flex-col gap-1">
                <label class="text-xs font-semibold text-surface-600">Loại hình cư trú</label>
                <select v-model="filters.type" class="w-full p-2 border border-surface rounded bg-white text-xs">
                    <option v-for="opt in typeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
                </select>
            </div>

            <div class="col-span-12 md:col-span-3 flex flex-col gap-1">
                <label class="text-xs font-semibold text-surface-600">Tìm kiếm nâng cao</label>
                <InputText v-model="filters.keyword" placeholder="Nhập họ tên hoặc MSSV..." class="w-full p-2 border border-surface rounded text-xs" @keyup.enter="handleFilterSubmit" />
            </div>

            <div class="col-span-12 flex justify-end gap-2 mt-2 border-t pt-2">
                <Button label="Xuất file Excel" icon="pi pi-file-excel" severity="success" size="small" outlined :disabled="loading" @click="exportToExcel" />
                <Button label="Làm mới bộ lọc" icon="pi pi-refresh" severity="secondary" size="small" outlined @click="handleResetFilter" />
                <Button label="Lọc kết quả" icon="pi pi-search" severity="info" size="small" :loading="loading" @click="handleFilterSubmit" />
            </div>
        </div>

        <DataTable :value="accommodations" lazy paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" 
                   responsiveLayout="scroll" class="p-datatable-sm text-xs custom-table" :loading="loading" emptyMessage="Không tìm thấy thông tin cư trú nào khớp với điều kiện lọc">
            
            <Column header="STT" class="w-[50px] text-center">
                <template #body="slotProps">
                    {{ currentPage * rowsPerPage + slotProps.index + 1 }}
                </template>
            </Column>

            <Column field="studentCode" header="Mã số SV" class="font-bold w-[110px]"></Column>
            
            <Column field="fullName" header="Họ và tên sinh viên" style="min-width: 12rem"></Column>
            
            <Column field="facultyName" header="Khoa quản lý"></Column>
            
            <Column field="classCode" header="Lớp SH" class="text-center w-[90px]"></Column>
            
            <Column header="Hình thức ở" class="text-center w-[120px]">
                <template #body="s">
                    <span :class="['px-2 py-1 rounded text-[10px]', getTypeBadge(s.data.type).class]">
                        {{ getTypeBadge(s.data.type).label }}
                    </span>
                </template>
            </Column>
            
            <Column field="fullAddress" header="Địa chỉ cư trú hiện tại" style="min-width: 16rem"></Column>
            
            <Column header="Thông tin chủ trọ (Nếu có)" style="min-width: 12rem">
                <template #body="s">
                    <div v-if="s.data.type === 'EXTERNAL' && (s.data.hostName || s.data.hostPhone)">
                        <div class="font-medium text-surface-900"><i class="pi pi-user text-xs text-surface-400 mr-1"></i>{{ s.data.hostName || 'Chưa rõ tên' }}</div>
                        <div class="text-[11px] text-surface-500 mt-0.5"><i class="pi pi-phone text-xs text-surface-400 mr-1"></i>{{ s.data.hostPhone || 'Không có SĐT' }}</div>
                    </div>
                    <span v-else class="text-surface-400 italic">---</span>
                </template>
            </Column>

            <Column header="Ngày cập nhật">
                <template #body="s">
                    <div v-if="s.data.updatedAt" class="text-xs text-surface-600">
                        <i class="pi pi-clock text-surface-400 mr-1"></i>{{ new Date(s.data.updatedAt).toLocaleString('vi-VN') }}
                    </div>
                </template>
            </Column>
        </DataTable>
    </div>
</template>

<style scoped>
.font-times,
.font-times :deep(i),
.font-times :deep(th),
.font-times :deep(td),
.font-times :deep(input),
.font-times :deep(button),
.font-times :deep(select),
.font-times :deep(.p-inputtext),
.font-times :deep(.p-calendar),
.font-times :deep(.p-button-label),
.font-times :deep(.p-column-title),
.font-times select,
.font-times option,
.font-times label {
    font-family: "Times New Roman", Times, serif !important;
}
.custom-table :deep(th) {
    background-color: #f8f9fa !important;
    color: #333333 !important;
    font-weight: 700 !important;
    text-align: center !important;
    border: 1px solid #dee2e6 !important;
}
.custom-table :deep(td) {
    border: 1px solid #dee2e6 !important;
    padding: 8px !important;
}

</style>