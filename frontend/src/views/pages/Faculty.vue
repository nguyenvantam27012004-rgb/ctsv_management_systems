<script setup>
import { ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const toast = useToast();

// Dữ liệu trống hoàn toàn
const faculties = ref([]); 

// Các biến trạng thái Dialog
const facultyDialog = ref(false);
const deleteFacultyDialog = ref(false);
const faculty = ref({});
const submitted = ref(false);

// Hàm mở form thêm
const openNew = () => {
    faculty.value = {};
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

// Hàm Lưu (Giả lập)
const saveFaculty = () => {
    submitted.value = true;
    if (faculty.value.faculty_code && faculty.value.faculty_name) {
        console.log("Dữ liệu lưu:", faculty.value);
        facultyDialog.value = false;
        toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã lưu thông tin' });
    }
};

// Hàm Xóa thực tế (Giả lập)
const deleteFaculty = () => {
    console.log("Đã xóa khoa:", faculty.value.faculty_name);
    deleteFacultyDialog.value = false;
    toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa khoa' });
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
            <Column field="faculty_code" header="Mã Khoa"></Column>
            <Column field="faculty_name" header="Tên Khoa"></Column>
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
                <InputText v-model="faculty.faculty_code" class="w-full" />
            </div>
            <div class="field mb-3">
                <label class="font-bold block mb-2">Tên Khoa <span class="text-red-500">*</span></label>
                <InputText v-model="faculty.faculty_name" class="w-full" />
            </div>
            <template #footer>
                <Button label="Hủy" text @click="facultyDialog = false" />
                <Button label="Lưu" @click="saveFaculty" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteFacultyDialog" header="Xác nhận" :modal="true" :style="{ width: '450px' }">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl" />
                <span>Bạn chắc chắn muốn xóa <b>{{ faculty.faculty_name }}</b>?</span>
            </div>
            <template #footer>
                <Button label="No" text @click="deleteFacultyDialog = false" />
                <Button label="Yes" severity="danger" @click="deleteFaculty" />
            </template>
        </Dialog>
    </div>
</template>