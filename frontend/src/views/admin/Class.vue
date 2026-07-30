<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';
const onPage = (event) => {
    first.value = event.first;
    fetchClasses(event.page, event.rows);
};
onMounted(() => {
    fetchClasses();
    fetchFaculties();
    fetchAcademicYears();
});
const toast = useToast();
const totalRecords = ref(0);
const rows = ref(10);
const first = ref(0);
const classes = ref([]);
const faculties = ref([]);
const academicYears = ref([]);

const classDialog = ref(false);
const submitted = ref(false);

const classData = ref({
    facultyId: null,
    educationLevel: '',
    academicYearId: null,
    classNumber: null,
    createdAt: null
});

const openNew = () => {
    classData.value = {
        facultyId: null,
        educationLevel: '',
        academicYearId: null,
        classNumber: null,
        createdAt: new Date().toISOString()
    };

    submitted.value = false;
    classDialog.value = true;
};
const fetchFaculties = async () => {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch('http://localhost:8080/admin/faculty', {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });

        if (response.ok) {
            const data = await response.json();
            faculties.value = data.content;
        }
    } catch (error) {
        console.error('Lỗi tải danh sách khoa:', error);
    }
};
const fetchAcademicYears = async () => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch('http://localhost:8080/admin/academicyears/latest-10', {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });
        if (response.ok) {
            const data = await response.json();
            academicYears.value = data;
        } else {
            console.error('Lỗi khi lấy danh sách niên khóa');
        }
    } catch (error) {
        console.error('Lỗi kết nối API niên khóa:', error);
    }
};
const fetchClasses = async (page = 0, size = 10) => {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`http://localhost:8080/admin/classes?page=${page}&size=${size}`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const data = await response.json();
            classes.value = data.content;
            totalRecords.value = data.totalElements;
        }
    } catch (error) {
        console.error('Lỗi tải danh sách lớp:', error);
    }
};
const saveClass = async () => {
    submitted.value = true;

    if (!classData.value.facultyId || !classData.value.educationLevel || !classData.value.academicYearId || !classData.value.classNumber) {
        return;
    }

    const token = localStorage.getItem('token');

    try {
        const response = await fetch('http://localhost:8080/admin/classes/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(classData.value)
        });

        const result = await response.json();

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message,
                life: 3000
            });

            classDialog.value = false;
            await fetchClasses(0, rows.value);
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message,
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
const deleteClass = async (id) => {
    if (!confirm('Bạn có chắc chắn muốn xóa lớp học này không?')) {
        return;
    }

    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`http://localhost:8080/admin/classes/delete/${id}`, {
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
                detail: result.message || 'Xóa lớp thành công!',
                life: 3000
            });
            await fetchClasses(Math.floor(first.value / rows.value), rows.value);
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message || 'Không thể xóa lớp này.',
                life: 3000
            });
        }
    } catch (error) {
        console.error('Lỗi khi xóa lớp:', error);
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
                <Button label="Thêm Lớp" icon="pi pi-plus" @click="openNew" />
            </template>
        </Toolbar>
        <div class="font-bold text-2xl mb-6 text-surface-900 dark:text-surface-0">Danh Sách Lớp</div>

        <DataTable :value="classes" :lazy="true" :paginator="true" :rows="rows" :totalRecords="totalRecords" :first="first" @page="onPage" responsiveLayout="scroll">
            <Column field="classCode" header="Mã lớp" />

            <Column field="className" header="Tên lớp" />

            <Column field="educationLevel" header="Hệ" />

            <Column field="academicYear" header="Niên khóa">
                <template #body="slotProps">
                    {{ slotProps.data.academicYear?.name }}
                </template>
            </Column>

            <Column field="faculty.facultyName" header="Khoa">
                <template #body="slotProps">
                    {{ slotProps.data.faculty?.facultyName }}
                </template>
            </Column>
            <Column header="Hành động" headerStyle="width: 8rem; text-align: center" bodyStyle="text-align: center; overflow: visible">
                <template #body="slotProps">
                    <Button icon="pi pi-trash" class="p-button-rounded p-button-danger text-red-500" @click="deleteClass(slotProps.data.id)" v-tooltip="'Xóa lớp'" />
                </template>
            </Column>
        </DataTable>

        <Dialog v-model:visible="classDialog" header="Thông Tin Lớp" :modal="true" :style="{ width: '500px' }">
            <div class="p-fluid">
                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Khoa <span class="text-red-500">*</span> </label>

                    <Dropdown v-model="classData.facultyId" :options="faculties" optionLabel="facultyName" optionValue="id" placeholder="-- Chọn khoa --" class="w-full" />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Hệ đào tạo <span class="text-red-500">*</span> </label>

                    <Dropdown v-model="classData.educationLevel" :options="['D', 'C']" placeholder="-- Chọn hệ đào tạo --" class="w-full" :invalid="submitted && !classData.educationLevel" />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Niên khóa <span class="text-red-500">*</span> </label>

                    <Dropdown v-model="classData.academicYearId" :options="academicYears" optionLabel="name" optionValue="id" placeholder="-- Chọn niên khóa --" class="w-full" :invalid="submitted && !classData.academicYearId" />
                </div>

                <div class="field mb-3">
                    <label class="font-bold block mb-2"> Số lớp <span class="text-red-500">*</span> </label>

                    <InputNumber v-model="classData.classNumber" class="w-full" :invalid="submitted && !classData.classNumber" />
                </div>
            </div>
            <template #footer>
                <Button label="Hủy" text @click="classDialog = false" />

                <Button label="Lưu" @click="saveClass" />
            </template>
        </Dialog>
    </div>
</template>
