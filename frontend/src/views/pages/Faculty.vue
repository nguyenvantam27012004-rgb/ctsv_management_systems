<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

const toast = useToast();

// URL gốc của API Spring Boot
const API_URL = 'http://localhost:8080/admin/faculty';

const faculties = ref([]);

const facultyDialog = ref(false);
const deleteFacultyDialog = ref(false);
const faculty = ref({});
const submitted = ref(false);

const loadFaculties = async () => {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch('http://localhost:8080/admin/faculty', {
            headers: {
                method: 'GET',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            faculties.value = await response.json();
        }
    } catch (error) {
        console.error('Lỗi tải danh sách khoa:', error);
    }
};

// Gọi hàm load dữ liệu khi component mounted
onMounted(() => {
    loadFaculties();
});

// Hàm mở form thêm mới
const openNew = () => {
    faculty.value = { faculty_code: '', faculty_name: '' };
    submitted.value = false;
    facultyDialog.value = true;
};

// Hàm Sửa (Mở Dialog)
const editFaculty = (data) => {
    faculty.value = { ...data };
    facultyDialog.value = true;
};

// Hàm Xóa (Mở Dialog xác nhận)
const confirmDeleteFaculty = (data) => {
    faculty.value = data;
    deleteFacultyDialog.value = true;
};

const saveFaculty = async () => {
    submitted.value = true;

    // Kiểm tra validate các trường bắt buộc (Mã khoa và Tên khoa)
    if (!faculty.value.faculty_code || !faculty.value.faculty_name) {
        return;
    }

    // Lấy token bảo mật từ localStorage
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`${API_URL}/create`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}` // Đính kèm token xác thực
            },
            body: JSON.stringify({
                facultyCode: faculty.value.faculty_code, // Map chuẩn sang camelCase của Java
                facultyName: faculty.value.faculty_name
            })
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message || 'Tạo khoa thành công!',
                life: 3000
            });

            facultyDialog.value = false;
            await loadFaculties(); // Tải lại danh sách khoa mới nhất
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message || 'Tạo khoa thất bại',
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

// 3. Hàm Xóa sử dụng fetch
const deleteFaculty = async () => {
    if (!faculty.value.id) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không tìm thấy ID của khoa cần xóa' });
        return;
    }

    try {
        const response = await fetch(`${API_URL}/delete/${faculty.value.id}`, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${localStorage.getItem('token')}`
            }
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message || 'Đã xóa khoa' });
            deleteFacultyDialog.value = false;
            loadFaculties(); // Reload lại danh sách
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: result.message || 'Xóa khoa thất bại' });
        }
    } catch (error) {
        console.error('Lỗi khi xóa khoa:', error);
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể kết nối đến server' });
    }
};
</script>

<template>
    <div class="card">
        <Toolbar class="mb-4">
            <template #start>
                <Button label="Thêm Khoa" icon="pi pi-plus" @click="openNew" />
            </template>
        </Toolbar>

        <DataTable :value="faculties" tableStyle="min-width: 50rem">
            <Column field="facultyCode" header="Mã Khoa"></Column>
            <Column field="facultyName" header="Tên Khoa"></Column>
            <Column header="Hành động" style="min-width: 8rem">
                <template #body="slotProps">
                    <Button icon="pi pi-pencil" outlined rounded class="mr-2" @click="editFaculty(slotProps.data)" />
                    <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteFaculty(slotProps.data)" />
                </template>
            </Column>
            <template #empty>
                <div class="text-center p-4 text-gray-500">Chưa có dữ liệu</div>
            </template>
        </DataTable>

        <Dialog v-model:visible="facultyDialog" header="Thông tin Khoa" :modal="true" :style="{ width: '450px' }">
            <div class="field mb-3">
                <label class="font-bold block mb-2">Mã Khoa <span class="text-red-500">*</span></label>
                <InputText v-model="faculty.faculty_code" class="w-full" :class="{ 'p-invalid': submitted && !faculty.faculty_code }" />
                <small class="p-error" v-if="submitted && !faculty.faculty_code">Mã khoa không được để trống.</small>
            </div>
            <div class="field mb-3">
                <label class="font-bold block mb-2">Tên Khoa <span class="text-red-500">*</span></label>
                <InputText v-model="faculty.faculty_name" class="w-full" :class="{ 'p-invalid': submitted && !faculty.faculty_name }" />
                <small class="p-error" v-if="submitted && !faculty.faculty_name">Tên khoa không được để trống.</small>
            </div>
            <template #footer>
                <Button label="Hủy" text @click="facultyDialog = false" />
                <Button label="Lưu" @click="saveFaculty" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteFacultyDialog" header="Xác nhận" :modal="true" :style="{ width: '450px' }">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl" />
                <span
                    >Bạn chắc chắn muốn xóa <b>{{ faculty.facultyName }}</b
                    >?</span
                >
            </div>
            <template #footer>
                <Button label="No" text @click="deleteFacultyDialog = false" />
                <Button label="Yes" severity="danger" @click="deleteFaculty" />
            </template>
        </Dialog>
    </div>
</template>
