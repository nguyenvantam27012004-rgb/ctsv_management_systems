<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

const onPage = (event) => {
    first.value = event.first;
    fetchAcademicYears(event.page, event.rows);
};

onMounted(() => {
    fetchAcademicYears();
});

const toast = useToast();
const totalRecords = ref(0);
const rows = ref(10);
const first = ref(0);
const academicYears = ref([]);

const academicYearDialog = ref(false);
const submitted = ref(false);

// Chỉ cần truyền startYear và status theo cấu trúc Request DTO rút gọn mới
const academicYearData = ref({
    startYear: new Date().getFullYear(),
    status: 'UPCOMING'
});

const openNew = () => {
    academicYearData.value = {
        startYear: new Date().getFullYear(),
        status: 'UPCOMING'
    };
    submitted.value = false;
    academicYearDialog.value = true;
};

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
</script>

<template>
    <div class="card">
        <Toolbar class="mb-4">
            <template #start>
                <Button label="Thêm Niên Khóa" icon="pi pi-plus" @click="openNew" />
            </template>
        </Toolbar>
        <div class="font-bold text-2xl mb-6 text-surface-900 dark:text-surface-0">Danh Sách Niên Khóa</div>

        <DataTable :value="academicYears" :lazy="true" :paginator="true" :rows="rows" :totalRecords="totalRecords" :first="first" @page="onPage" responsiveLayout="scroll">
            <Column field="name" header="Tên niên khóa" />

            <Column field="startYear" header="Năm bắt đầu" />

            <Column field="endYear" header="Năm kết thúc" />

            <Column field="status" header="Trạng thái" />
        </DataTable>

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
    </div>
</template>
