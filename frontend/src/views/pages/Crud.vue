<script setup>
import { FilterMatchMode } from '@primevue/core/api';
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

onMounted(() => {
    fetchStudentsFromBackend();
});
const totalRecords=ref(0);
const loading=ref(false);
const lazyParams= ref({page:0, rows:25});

const toast = useToast();
const dt = ref();
const students = ref([]); 
const studentDialog = ref(false);
const deleteStudentDialog = ref(false);
const deleteStudentsDialog = ref(false); 
const Student = ref({});
const selectedStudents = ref();
const filters = ref({
    global: { value: null, matchMode: FilterMatchMode.CONTAINS }
});
const submitted = ref(false);
const getStatusLabel = (status) => {
    switch (status) {
        case 'Đang học':
        case 'STUDYING':
            return 'success';
        case 'Đã tốt nghiệp':
        case 'GRADUATED':
            return 'info';
        case 'Bị đình chỉ':
        case 'SUSPENDED':
            return 'danger';
        default:
            return 'warn';
    }
};
const onPage=(event) =>{
    lazyParams.value=event;
    fetchStudentsFromBackend();
}

const fetchStudentsFromBackend = async () => {
    const token = localStorage.getItem("token"); 

    if (!token) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Phiên làm việc hết hạn. Vui lòng đăng nhập lại!', life: 4000 });
        return;
    }
    loading.value=true;

    try {
        const page = lazyParams.value.page; 
        const size = lazyParams.value.rows;
        const response = await fetch(`http://localhost:8080/admin/students?page=${page}&size=${size}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            }
        });

        if (response.status === 200) {
            const data = await response.json();
            const studentList = data.content || data;
            students.value = studentList.map(item => ({
                ...item,
                id: item.studentCode,
                academicStatusText: item.academicStatus === "STUDYING" ? "Đang học" : item.academicStatus,
                genderText: item.gender === "MALE" ? "Nam" : (item.gender === "FEMALE" ? "Nữ" : (item.gender === "OTHER" ? "Khác" : item.gender))
            }));
            totalRecords.value = data.totalElements || studentList.length;
        } else if (response.status === 403) {
            toast.add({ severity: 'error', summary: 'Từ chối', detail: 'Bạn không có quyền truy cập chức năng Admin này.', life: 4000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể lấy dữ liệu sinh viên.', life: 3000 });
        }
    } catch (error) {
        console.error("Lỗi kết nối API:", error);
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể kết nối đến máy chủ Back-end.', life: 3000 });
    }finally {
        loading.value = false; 
    }
};
const lockStudentAccount = async (studentData) => {
    const token = localStorage.getItem("token");
    if (!studentData.user || !studentData.user.id) {
        toast.add({ severity: 'error', summary: 'Lỗi dữ liệu', detail: 'Không tìm thấy thông tin User liên kết của sinh viên này.', life: 3000 });
        return;
    }
    const userId = studentData.user.id;
    try {
        const response = await fetch(`http://localhost:8080/admin/users/${userId}/lock`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            }
        });
        const data = await response.json();
        if (data.status === "alreadyLocked") {
            toast.add({ severity: 'warn', summary: 'Thông báo', detail: data.message, life: 3000 });
        } else if (data.status === "successResult") {
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã khóa tài khoản sinh viên thành công!', life: 3000 });
            studentData.user.status = 'LOCKED';
        } else if (data.status === "failResult") {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: data.message, life: 3000 });
        }
    } catch (error) {
        console.error("Lỗi thực thi khóa:", error);
        toast.add({ severity: 'error', summary: 'Lỗi hệ thống', detail: 'Không thể kết nối đến máy chủ để thực hiện khóa tài khoản.', life: 3000 });
    }
};

function openNew() {
    Student.value = {};
    submitted.value = false;
    studentDialog.value = true;
}

function hideDialog() {
    studentDialog.value = false;
    submitted.value = false;
}

function saveStudent() { 
    submitted.value = true;

    if (Student?.value.fullname?.trim()) { 
        if (Student.value.id) {
            students.value[findIndexById(Student.value.id)] = Student.value;
            toast.add({ severity: 'success', summary: 'Successful', detail: 'Student Updated', life: 3000 });
        } else {
            Student.value.id = createId();
            Student.value.studentCode = Student.value.id;
            students.value.push(Student.value);
            toast.add({ severity: 'success', summary: 'Successful', detail: 'Student Created', life: 3000 });
        }

        studentDialog.value = false;
        Student.value = {};
    }
}

function editStudent(studentData) { 
    Student.value = { ...studentData };
    studentDialog.value = true;
}

function confirmDeleteStudent(studentData) { 
    Student.value = studentData;
    deleteStudentDialog.value = true;
}

async function deleteStudent() { 
    const token = localStorage.getItem("token");
    const targetCode = Student.value.studentCode;

    try {
        const response = await fetch(`http://localhost:8080/admin/students/${targetCode}/soft-delete`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            }
        });
        if (response.status === 200) {
            students.value = students.value.filter((studentItem) => studentItem.id !== Student.value.id);
            deleteStudentDialog.value = false;
            Student.value = {};
            fetchStudentsFromBackend();
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa mềm sinh viên thành công!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể thực hiện hành động xóa mềm sinh viên này.', life: 3000 });
        }
    } catch (error) {
        console.error("Lỗi xóa mềm sinh viên:", error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ hệ thống.', life: 3000 });
    }
}

function findIndexById(id) {
    let index = -1;
    for (let i = 0; i < students.value.length; i++) {
        if (students.value[i].studentCode === id) {
            index = i;
            break;
        }
    }
    return index;
}

function createId() {
    let id = '';
    var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    for (var i = 0; i < 5; i++) {
        id += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return id;
}

function exportCSV() {
    dt.value.exportCSV();
}

function confirmDeleteSelected() {
    deleteStudentsDialog.value = true;
}

function deleteSelectedStudents() { 
    students.value = students.value.filter((studentItem) => !selectedStudents.value.includes(studentItem));
    deleteStudentsDialog.value = false;
    selectedStudents.value = null;
    toast.add({ severity: 'success', summary: 'Successful', detail: 'Students Deleted', life: 3000 });
}
</script>

<template>
    <div>
        <Toast />
        <div class="card">
            <Toolbar class="mb-6">
                <template #start>
                    <Button label="New" icon="pi pi-plus" severity="secondary" class="mr-2" @click="openNew" />
                    <Button label="Delete" icon="pi pi-trash" severity="secondary" @click="confirmDeleteSelected" :disabled="!selectedStudents || !selectedStudents.length" />
                </template>

                <template #end>
                    <Button label="Export" icon="pi pi-upload" severity="secondary" @click="exportCSV($event)" />
                </template>
            </Toolbar>

            <DataTable
                ref="dt"
                v-model:selection="selectedStudents"
                :value="students"
                dataKey="studentCode""
                :paginator="true"
                :rows="25"
                :lazy="true"
                :totalRecords="totalRecords"
                :loading="loading"
                @page="onPage"
                :filters="filters"
                paginatorTemplate="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink CurrentPageReport RowsPerPageDropdown"
                :rowsPerPageOptions="[5, 10, 25]"
                currentPageReportTemplate="Showing {first} to {last} of {totalRecords} students"
            >
                <template #header>
                    <div class="flex flex-wrap gap-2 items-center justify-between">
                        <h4 class="m-0">List of students</h4>
                        <IconField>
                            <InputIcon>
                                <i class="pi pi-search" />
                            </InputIcon>
                            <InputText v-model="filters['global'].value" placeholder="Search..." />
                        </IconField>
                    </div>
                </template>

                <Column selectionMode="multiple" style="width: 3rem" :exportable="false"></Column>
                
                <Column field="studentCode" header="Mã Số SV" sortable style="min-width: 8rem"></Column>
                <Column field="fullname" header="Họ Và Tên" sortable style="min-width: 14rem"></Column>
                <Column field="classCode" header="Mã Lớp" sortable style="min-width: 8rem"></Column>
                <Column field="email" header="Email Liên Hệ" sortable style="min-width: 14rem"></Column>
                <Column field="phone" header="Số Điện Thoại" sortable style="min-width: 10rem"></Column>
                <Column field="genderText" header="Giới Tính" sortable style="min-width: 7rem"></Column>
                <Column field="birthDate" header="Ngày Sinh" sortable style="min-width: 9rem"></Column>
                
                <Column field="academicStatusText" header="Trạng Thái Học" sortable style="min-width: 10rem">
                    <template #body="slotProps">
                        <Tag :value="slotProps.data.academicStatusText" :severity="getStatusLabel(slotProps.data.academicStatus)" />
                    </template>
                </Column>
                
                <Column :exportable="false" style="min-width: 14rem">
                    <template #body="slotProps">
                        <Button icon="pi pi-pencil" outlined rounded class="mr-2" @click="editStudent(slotProps.data)" />
                        <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteStudent(slotProps.data)" />
                        <Button 
                            icon="pi pi-lock" 
                            outlined rounded 
                            :severity="slotProps.data.user && slotProps.data.user.status === 'LOCKED' ? 'secondary' : 'warn'" 
                            class="mr-2" 
                            v-tooltip="'Khóa tài khoản'"
                            @click="lockStudentAccount(slotProps.data)" 
                        />
                    </template>
                </Column>
            </DataTable>
        </div>

        <Dialog v-model:visible="studentDialog" :style="{ width: '700px' }" header="Student Details" :modal="true">
            <div class="flex flex-col gap-6">
                <div>
                    <label for="code" class="block font-bold mb-3">Student Code</label>
                    <InputText id="code" v-model.trim="Student.studentCode" required="true" autofocus :invalid="submitted && !Student.studentCode" fluid />
                    <small v-if="submitted && !Student.studentCode" class="text-red-500">Student Code is required.</small>
                </div>
                <div>
                    <label for="name" class="block font-bold mb-3">Full Name</label>
                    <InputText id="name" v-model.trim="Student.fullname" required="true" :invalid="submitted && !Student.fullname" fluid />
                    <small v-if="submitted && !Student.fullname" class="text-red-500">Full Name is required.</small>
                </div>
                <div>
                    <label for="category" class="block font-bold mb-3">Class</label>
                    <InputText id="category" v-model.trim="Student.classCode" required="true" :invalid="submitted && !Student.classCode" fluid />
                    <small v-if="submitted && !Student.classCode" class="text-red-500">Class is required.</small>
                </div>
                <div>
                    <label for="phone" class="block font-bold mb-3">Number phone</label>
                    <InputText id="phone" v-model.trim="Student.phone" fluid />
                </div>
                <div>
                    <label class="block font-bold mb-3">Gender</label>
                    <div class="grid grid-cols-12 gap-4">
                        <div class="flex items-center gap-2 col-span-6">
                            <RadioButton id="gender1" v-model="Student.gender" name="gender" value="MALE" />
                            <label for="gender1">Male</label>
                        </div>
                        <div class="flex items-center gap-2 col-span-6">
                            <RadioButton id="gender2" v-model="Student.gender" name="gender" value="FEMALE" />
                            <label for="gender2">Female</label>
                        </div>
                    </div>
                </div>
                <div>
                    <label for="dob" class="block font-bold mb-3">Date of Birth</label>
                    <DatePicker id="dob" v-model="Student.birthDate" fluid />
                </div>
            </div>

            <template #footer>
                <Button label="Cancel" icon="pi pi-times" text @click="hideDialog" />
                <Button label="Save" icon="pi pi-check" @click="saveStudent" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteStudentDialog" :style="{ width: '450px' }" header="Confirm" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl!" />
                <span v-if="Student">Are you sure you want to delete <b>{{ Student.fullname }}</b>?</span>
            </div>
            <template #footer>
                <Button label="No" icon="pi pi-times" text @click="deleteStudentDialog = false" />
                <Button label="Yes" icon="pi pi-check" @click="deleteStudent" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteStudentsDialog" :style="{ width: '450px' }" header="Confirm" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl!" />
                <span v-if="Student">Are you sure you want to delete the selected students?</span>
            </div>
            <template #footer>
                <Button label="No" icon="pi pi-times" text @click="deleteStudentsDialog = false" />
                <Button label="Yes" icon="pi pi-check" text @click="deleteSelectedStudents" />
            </template>
        </Dialog>
    </div>
</template>