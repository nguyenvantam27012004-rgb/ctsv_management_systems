<script setup>
import { useToast } from 'primevue/usetoast';
import { useConfirm } from 'primevue/useconfirm';
import { onMounted, ref } from 'vue';

const toast = useToast();
const confirm = useConfirm();

// State phân trang & danh sách
const totalRecords = ref(0);
const rows = ref(10);
const first = ref(0);
const academicYears = ref([]);

// State Tìm kiếm
const searchStartYear = ref(null);

// State Dialog Tạo/Sửa
const academicYearDialog = ref(false);
const statusDialog = ref(false);
const submitted = ref(false);

const academicYearData = ref({
    startYear: new Date().getFullYear(),
    status: 'UPCOMING'
});

const selectedAcademicYear = ref(null);

onMounted(() => {
    fetchAcademicYears();
});

const onPage = (event) => {
    first.value = event.first;
    fetchAcademicYears(event.page, event.rows);
};

// 1. TẢI DANH SÁCH TẤT CẢ NIÊN KHÓA
const fetchAcademicYears = async (page = 0, size = 10) => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/academicyears?page=${page}&size=${size}`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            const data = await response.json();
            academicYears.value = data.content;
            totalRecords.value = data.totalElements;
        }
    } catch (error) {
        console.error('Lỗi tải danh sách niên khóa:', error);
    }
};

// 2. TÌM KIẾM CHÍNH XÁC THEO NĂM BẮT ĐẦU
const searchByStartYear = async () => {
    if (!searchStartYear.value) {
        // Nếu xóa ô tìm kiếm thì tải lại toàn bộ danh sách
        first.value = 0;
        await fetchAcademicYears(0, rows.value);
        return;
    }

    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/academicyears/search?startYear=${searchStartYear.value}`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const data = await response.json();
            academicYears.value = [data]; // Trả về 1 kết quả nên bỏ vào mảng
            totalRecords.value = 1;
        } else {
            const errData = await response.json();
            academicYears.value = [];
            totalRecords.value = 0;
            toast.add({
                severity: 'info',
                summary: 'Thông báo',
                detail: errData.message || 'Không tìm thấy niên khóa!',
                life: 3000
            });
        }
    } catch (error) {
        console.error('Lỗi tìm kiếm:', error);
    }
};

// Reset tìm kiếm
const clearSearch = () => {
    searchStartYear.value = null;
    first.value = 0;
    fetchAcademicYears(0, rows.value);
};

// 3. TẠO MỚI NIÊN KHÓA
const openNew = () => {
    academicYearData.value = {
        startYear: new Date().getFullYear(),
        status: 'UPCOMING'
    };
    submitted.value = false;
    academicYearDialog.value = true;
};

const saveAcademicYear = async () => {
    submitted.value = true;

    if (!academicYearData.value.startYear || !academicYearData.value.status) {
        return;
    }

    const token = localStorage.getItem('token');
    try {
        const response = await fetch('http://localhost:8080/admin/academicyears', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(academicYearData.value)
        });

        const result = await response.text();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: 'Tạo niên khóa mới thành công!',
                life: 3000
            });
            academicYearDialog.value = false;
            await fetchAcademicYears(0, rows.value);
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result || 'Không thể tạo niên khóa.',
                life: 3000
            });
        }
    } catch (error) {
        console.error(error);
        toast.add({
            severity: 'error',
            summary: 'Lỗi',
            detail: 'Không thể kết nối máy chủ',
            life: 3000
        });
    }
};

// 4. SỬA TRẠNG THÁI NIÊN KHÓA
const editStatus = (data) => {
    selectedAcademicYear.value = { ...data };
    statusDialog.value = true;
};

const updateStatus = async () => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/academicyears/${selectedAcademicYear.value.id}/status`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({ status: selectedAcademicYear.value.status })
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message,
                life: 3000
            });
            statusDialog.value = false;
            fetchAcademicYears(Math.floor(first.value / rows.value), rows.value);
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message || 'Không thể cập nhật trạng thái',
                life: 3000
            });
        }
    } catch (error) {
        toast.add({
            severity: 'error',
            summary: 'Lỗi',
            detail: 'Không thể kết nối máy chủ',
            life: 3000
        });
    }
};

// 5. XÓA NIÊN KHÓA (CÓ RÀNG BUỘC CHECK LỚP)
const confirmDelete = (data) => {
    confirm.require({
        message: `Bạn có chắc chắn muốn xóa niên khóa ${data.name}?`,
        header: 'Xác nhận xóa',
        icon: 'pi pi-exclamation-triangle',
        acceptClass: 'p-button-danger',
        acceptLabel: 'Xóa',
        rejectLabel: 'Hủy',
        accept: () => deleteAcademicYear(data.id)
    });
};

const deleteAcademicYear = async (id) => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`http://localhost:8080/admin/academicyears/${id}`, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message,
                life: 3000
            });
            fetchAcademicYears(Math.floor(first.value / rows.value), rows.value);
        } else {
            // Hiển thị thông báo lỗi (VD: Đã có lớp thuộc niên khóa này)
            toast.add({
                severity: 'warn',
                summary: 'Không thể xóa',
                detail: result.message,
                life: 4000
            });
        }
    } catch (error) {
        toast.add({
            severity: 'error',
            summary: 'Lỗi',
            detail: 'Không thể kết nối máy chủ',
            life: 3000
        });
    }
};

// Hàm định dạng Badge hiển thị màu sắc theo trạng thái
const getStatusSeverity = (status) => {
    switch (status) {
        case 'ACTIVE': return 'success';
        case 'UPCOMING': return 'info';
        case 'CONCLUDED': return 'secondary';
        default: return null;
    }
};
</script>

<template>
    <div class="card">
        <!-- Toast & ConfirmDialog của PrimeVue -->
        <Toast />
        <ConfirmDialog />

        <!-- Toolbar trên cùng chứa nút Thêm và Tìm kiếm -->
        <Toolbar class="mb-4">
            <template #start>
                <Button label="Thêm Niên Khóa" icon="pi pi-plus" class="mr-2" @click="openNew" />
            </template>
            <template #end>
                <div class="flex gap-2 align-items-center">
                    <InputNumber v-model="searchStartYear" placeholder="Nhập năm bắt đầu..." :useGrouping="false" @keyup.enter="searchByStartYear" />
                    <Button icon="pi pi-search" severity="secondary" @click="searchByStartYear" />
                    <Button v-if="searchStartYear" icon="pi pi-times" severity="help" text @click="clearSearch" />
                </div>
            </template>
        </Toolbar>

        <div class="font-bold text-2xl mb-6 text-surface-900 dark:text-surface-0">Danh Sách Niên Khóa</div>

        <!-- Bảng danh sách Niên khóa -->
        <DataTable :value="academicYears" :lazy="true" :paginator="true" :rows="rows" :totalRecords="totalRecords" :first="first" @page="onPage" responsiveLayout="scroll">
            <Column field="name" header="Tên niên khóa" />
            <Column field="startYear" header="Năm bắt đầu" />
            <Column field="endYear" header="Năm kết thúc" />

            <Column field="status" header="Trạng thái">
                <template #body="slotProps">
                    <Tag :value="slotProps.data.status" :severity="getStatusSeverity(slotProps.data.status)" />
                </template>
            </Column>

            <!-- Cột Thao Tác (Sửa trạng thái & Xóa) -->
            <Column header="Thao tác" style="min-width: 8rem">
                <template #body="slotProps">
                    <Button icon="pi pi-pencil" outlined  rounded class="mr-2" @click="editStatus(slotProps.data)" title="Sửa trạng thái" />
                    <Button icon="pi pi-trash" outlined rounded @click="confirmDelete(slotProps.data)" title="Xóa niên khóa" />
                </template>
            </Column>
        </DataTable>

        <!-- Dialog Tạo mới Niên Khóa -->
        <Dialog v-model:visible="academicYearDialog" header="Thông Tin Niên Khóa" :modal="true" :style="{ width: '450px' }">
            <div class="p-fluid">
                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Năm bắt đầu <span class="text-red-500">*</span> </label>
                    <InputNumber v-model="academicYearData.startYear" :useGrouping="false" class="w-full" :invalid="submitted && !academicYearData.startYear" />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Trạng thái khóa học <span class="text-red-500">*</span> </label>
                    <Dropdown v-model="academicYearData.status" :options="['UPCOMING', 'ACTIVE', 'CONCLUDED']" placeholder="-- Chọn trạng thái --" class="w-full" :invalid="submitted && !academicYearData.status" />
                </div>
            </div>
            <template #footer>
                <Button label="Hủy" text @click="academicYearDialog = false" />
                <Button label="Lưu" @click="saveAcademicYear" />
            </template>
        </Dialog>

        <!-- Dialog Sửa Trạng Thái Niên Khóa -->
        <Dialog v-model:visible="statusDialog" header="Cập Nhật Trạng Thái" :modal="true" :style="{ width: '400px' }">
            <div class="p-fluid" v-if="selectedAcademicYear">
                <div class="field mb-3">
                    <label class="font-bold block mb-2">Niên khóa: {{ selectedAcademicYear.name }}</label>
                </div>
                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Trạng thái <span class="text-red-500">*</span> </label>
                    <Dropdown v-model="selectedAcademicYear.status" :options="['UPCOMING', 'ACTIVE', 'CONCLUDED']" placeholder="-- Chọn trạng thái --" class="w-full" />
                </div>
            </div>
            <template #footer>
                <Button label="Hủy" text @click="statusDialog = false" />
                <Button label="Cập nhật" severity="warning" @click="updateStatus" />
            </template>
        </Dialog>
    </div>
</template>
