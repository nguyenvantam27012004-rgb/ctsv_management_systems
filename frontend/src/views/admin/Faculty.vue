<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

const toast = useToast();
const API_URL = 'http://localhost:8080/admin/faculty';

const faculties = ref([]);
const totalRecords = ref(0);
const rows = ref(10);
const first = ref(0);
const facultyDialog = ref(false);
const deleteFacultyDialog = ref(false);
const faculty = ref({});
const submitted = ref(false);

const loadFaculties = async (page = 0, size = 10) => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch(`${API_URL}?page=${page}&size=${size}`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });
        if (response.ok) {
            const data = await response.json();
            faculties.value = data.content;
            totalRecords.value = data.totalElements;
        }
    } catch (error) {
        console.error('Lỗi tải danh sách khoa:', error);
    }
};

const onPage = (event) => {
    first.value = event.first;
    loadFaculties(event.page, event.rows);
};

onMounted(() => {
    loadFaculties(0, rows.value);
});

// SỬA: Đổi tên trường thành camelCase khi mở form mới
const openNew = () => {
    faculty.value = { facultyCode: '', facultyName: '' };
    submitted.value = false;
    facultyDialog.value = true;
};

const editFaculty = (data) => {
    faculty.value = { ...data };
    submitted.value = false;
    facultyDialog.value = true;
};

const confirmDeleteFaculty = (data) => {
    faculty.value = data;
    deleteFacultyDialog.value = true;
};

const saveFaculty = async () => {
    submitted.value = true;

    // SỬA: Kiểm tra validation theo camelCase
    if (!faculty.value.facultyCode || !faculty.value.facultyName) {
        return;
    }

    const token = localStorage.getItem('token');
    const isUpdate = !!faculty.value.id;
    const url = isUpdate ? `${API_URL}/update/${faculty.value.id}` : `${API_URL}/create`;
    const method = isUpdate ? 'PUT' : 'POST';

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({
                facultyCode: faculty.value.facultyCode,
                facultyName: faculty.value.facultyName
            })
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message || (isUpdate ? 'Cập nhật khoa thành công!' : 'Tạo khoa thành công!'),
                life: 3000
            });

            facultyDialog.value = false;
            await loadFaculties();
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message || 'Thao tác thất bại',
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

const deleteFaculty = async () => {
    if (!faculty.value.id) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không tìm thấy ID của khoa cần xóa',life: 3000  });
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
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message || 'Đã xóa khoa',life: 3000  });
            deleteFacultyDialog.value = false;
            loadFaculties();
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: result.message || 'Xóa khoa thất bại',life: 3000  });
        }
    } catch (error) {
        console.error('Lỗi khi xóa khoa:', error);
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể kết nối đến server',life: 3000  });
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
        <div class="font-bold text-2xl mb-6 text-surface-900 dark:text-surface-0">Danh Sách Khoa</div>

        <DataTable :value="faculties" tableStyle="min-width: 50rem" :lazy="true" :paginator="true" :rows="rows" :totalRecords="totalRecords" :first="first" @page="onPage" responsiveLayout="scroll">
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

        <!-- SỬA: Đổi v-model thành camelCase (facultyCode & facultyName) -->
        <Dialog v-model:visible="facultyDialog" :header="faculty.id ? 'Sửa thông tin Khoa' : 'Thêm Khoa mới'" :modal="true" :style="{ width: '450px' }">
            <div class="field mb-3">
                <label class="font-bold block mb-2">Mã Khoa <span class="text-red-500">*</span></label>
                <InputText v-model="faculty.facultyCode" class="w-full" :class="{ 'p-invalid': submitted && !faculty.facultyCode }" />
                <small class="p-error" v-if="submitted && !faculty.facultyCode">Mã khoa không được để trống.</small>
            </div>
            <div class="field mb-3">
                <label class="font-bold block mb-2">Tên Khoa <span class="text-red-500">*</span></label>
                <InputText v-model="faculty.facultyName" class="w-full" :class="{ 'p-invalid': submitted && !faculty.facultyName }" />
                <small class="p-error" v-if="submitted && !faculty.facultyName">Tên khoa không được để trống.</small>
            </div>
            <template #footer>
                <Button label="Hủy" text @click="facultyDialog = false" />
                <Button label="Lưu" @click="saveFaculty" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteFacultyDialog" header="Xác nhận" :modal="true" :style="{ width: '450px' }">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl" />
                <span>Bạn chắc chắn muốn xóa <b>{{ faculty.facultyName }}</b>?</span>
            </div>
            <template #footer>
                <Button label="No" text @click="deleteFacultyDialog = false" />
                <Button label="Yes" severity="danger" @click="deleteFaculty" />
            </template>
        </Dialog>
    </div>
</template>
