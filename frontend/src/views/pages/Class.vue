<script setup>
import { ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const toast = useToast();
const classes = ref([]);
const faculties = ref([]); 
const classDialog = ref(false);
const classData = ref({});
const submitted = ref(false);
const openNew = () => {
    classData.value = {};
    submitted.value = false;
    classDialog.value = true;
};
const saveClass = () => {
    submitted.value = true;
    if (classData.value.class_code && classData.value.faculty_id && classData.value.academic_year) {
        console.log("Dữ liệu gửi đi:", classData.value);
        
        classDialog.value = false;
        toast.add({ severity: 'success', summary: 'Thông báo', detail: 'Đã lưu lớp', life: 3000 });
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

        <DataTable :value="classes" tableStyle="min-width: 50rem">
            <Column field="class_code" header="Mã Lớp"></Column>
            <Column field="academic_year" header="Niên Khóa"></Column>
            <Column header="Khoa">
                <template #body="slotProps">
                    {{ faculties.find(f => f.id === slotProps.data.faculty_id)?.faculty_name }}
                </template>
            </Column>
            <Column header="Hành động" style="min-width: 8rem">
                <template #body="slotProps">
                    <Button icon="pi pi-pencil" outlined rounded class="mr-2" @click="editClass(slotProps.data)" />
                    <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteClass(slotProps.data)" />
                </template>
            </Column>
        </DataTable>

        <Dialog v-model:visible="classDialog" header="Thông Tin Lớp" :modal="true" :style="{ width: '450px' }">
            <div class="field mb-3">
                <label class="font-bold block mb-2">Mã Lớp <span class="text-red-500">*</span></label>
                <InputText v-model="classData.class_code" class="w-full" :invalid="submitted && !classData.class_code" />
            </div>
            <div class="field mb-3">
                <label class="font-bold block mb-2">Khoa <span class="text-red-500">*</span></label>
                <Dropdown 
                    v-model="classData.faculty_id" 
                    :options="faculties" 
                    optionLabel="faculty_name" 
                    optionValue="id" 
                    placeholder="-- Chọn khoa --" 
                    class="w-full" 
                    :invalid="submitted && !classData.faculty_id"
                />
            </div>
            <div class="field mb-3">
                <label class="font-bold block mb-2">Niên khóa <span class="text-red-500">*</span></label>
                <InputText v-model="classData.academic_year" class="w-full" placeholder="2023-2027" :invalid="submitted && !classData.academic_year" />
            </div>
            <template #footer>
                <Button label="Hủy" text @click="classDialog = false" />
                <Button label="Lưu" @click="saveClass" />
            </template>
        </Dialog>
    </div>
</template>