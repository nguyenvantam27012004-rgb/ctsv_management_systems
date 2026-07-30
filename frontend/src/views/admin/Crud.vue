<script setup>
import { FilterMatchMode } from '@primevue/core/api';
import { useToast } from 'primevue/usetoast';
import { computed, onMounted, ref } from 'vue';

onMounted(() => {
    fetchStudentsFromBackend();
    fetchClasses();
    fetchAcademicYears();
});

const isProcessing = ref(false);
const classList = ref([]);
const academicYears = ref([]);
const displayAcademicYear = computed(() => {
    if (!Student.value.academicYearId || !academicYears.value.length) return '';
    const found = academicYears.value.find((y) => y.id === Student.value.academicYearId);
    return found ? found.startYear : '';
});
const groupOptions = ref([1, 2, 3]);
const lockDialog = ref(false);
const studentToLock = ref(null);
const selectedLockReason = ref('SUSPENDED');
const lockReasons = ref([
    { label: 'Bị đình chỉ / Bảo lưu', value: 'SUSPENDED' },
    { label: 'Đã thôi học', value: 'DROPPED_OUT' },
    { label: 'Đã tốt nghiệp', value: 'GRADUATED' }
]);

const confirmLockStudent = (studentData) => {
    studentToLock.value = studentData;
    selectedLockReason.value = 'SUSPENDED';
    lockDialog.value = true;
};
const fetchAcademicYears = async () => {
    const token = localStorage.getItem('token');
    const response = await fetch('http://localhost:8080/admin/academicyears/latest-10', {
        headers: { Authorization: `Bearer ${token}` }
    });
    academicYears.value = await response.json();
};

const onClassChange = () => {
    const selectedClass = classList.value.find((c) => c.id === Student.value.classId);
    if (selectedClass && selectedClass.classCode) {
        const match = selectedClass.classCode.match(/\d{2}/);

        if (match) {
            const startYear = 2000 + parseInt(match[0]);
            const foundYear = academicYears.value.find((y) => y.startYear === startYear);

            if (foundYear) {
                Student.value.academicYearId = foundYear.id;
            }
        }
    }
};

const fetchClasses = async () => {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch('http://localhost:8080/admin/classes', {
            method: 'GET',
            headers: { Authorization: `Bearer ${token}` }
        });

        if (response.status === 200) {
            const result = await response.json();
            classList.value = result.data || result.content || result;
        } else {
            console.error('Không thể tải danh sách lớp');
        }
    } catch (error) {
        console.error('Lỗi kết nối:', error);
    }
};

const totalRecords = ref(0);
const loading = ref(false);
const lazyParams = ref({ page: 0, rows: 25 });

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

const onPage = (event) => {
    lazyParams.value = event;
    fetchStudentsFromBackend();
};

const fetchStudentsFromBackend = async () => {
    const token = localStorage.getItem('token');

    if (!token) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Phiên làm việc hết hạn. Vui lòng đăng nhập lại!', life: 4000 });
        return;
    }
    loading.value = true;

    try {
        const keyword = filters.value['global'].value;
        let url = '';

        if (keyword && keyword.trim() !== '') {
            url = `http://localhost:8080/admin/students/search?keyword=${encodeURIComponent(keyword.trim())}`;
        } else {
            const page = lazyParams.value.page;
            const size = lazyParams.value.rows;
            url = `http://localhost:8080/admin/students?page=${page}&size=${size}`;
        }

        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.status === 200) {
            const data = await response.json();
            const studentList = data.content || data.data || data;
            students.value = studentList.map((item) => ({
                ...item,
                academicStatusText: item.academicStatus === 'STUDYING' ? 'Đang học' : item.academicStatus,
                genderText: item.gender === 'MALE' ? 'Nam' : item.gender === 'FEMALE' ? 'Nữ' : item.gender === 'OTHER' ? 'Khác' : item.gender,
                userId: item.userId,
                userStatus: item.userStatus
            }));
            totalRecords.value = data.totalElements || studentList.length;
        } else if (response.status === 400) {
            students.value = [];
            totalRecords.value = 0;
            toast.add({ severity: 'info', summary: 'Thông báo', detail: 'Không tìm thấy sinh viên nào khớp với từ khóa.', life: 3000 });
        } else if (response.status === 403) {
            toast.add({ severity: 'error', summary: 'Từ chối', detail: 'Bạn không có quyền truy cập chức năng Admin này.', life: 4000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể lấy dữ liệu sinh viên.', life: 3000 });
        }
    } catch (error) {
        console.error('Lỗi kết nối API:', error);
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể kết nối đến máy chủ Back-end.', life: 3000 });
    } finally {
        loading.value = false;
    }
};

const lockStudentAccount = async () => {
    const token = localStorage.getItem('token');
    if (!studentToLock.value?.userId) return;

    try {
        const response = await fetch(`http://localhost:8080/admin/students/${studentToLock.value.userId}/lock?reason=${selectedLockReason.value}`, {
            method: 'PUT',
            headers: { Authorization: `Bearer ${token}` }
        });

        const message = await response.text();

        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: message, life: 3000 });
            lockDialog.value = false;
            fetchStudentsFromBackend();
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: message, life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể kết nối máy chủ.', life: 3000 });
    }
};

const unlockStudentAccount = async (studentData) => {
    const token = localStorage.getItem('token');

    if (!studentData.userId) {
        toast.add({ severity: 'error', summary: 'Lỗi dữ liệu', detail: 'Không tìm thấy thông tin User liên kết của sinh viên này.', life: 3000 });
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/admin/students/${studentData.userId}/unlock`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (!response.ok) {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: `Máy chủ trả về mã lỗi: ${response.status}`, life: 3000 });
            return;
        }

        const message = await response.text();

        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: message, life: 3000 });
            fetchStudentsFromBackend();
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: message, life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể kết nối máy chủ.', life: 3000 });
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

async function saveStudent() {
    submitted.value = true;
    const isUpdate = !!Student.value.id;

    // Validate bắt buộc
    if ((!isUpdate && !Student.value.studentCode) || !Student.value.fullname || !Student.value.classId) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Vui lòng điền đầy đủ thông tin bắt buộc.', life: 3000 });
        return;
    }
    if (!Student.value.academicYearId) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Vui lòng chọn lớp để tự động xác định niên khóa!', life: 3000 });
        return;
    }

    // Validate Regex cho Thêm mới
    if (!isUpdate) {
        const studentCodeRegex = /^(DH|CD|LT)\d{8}$/;
        if (!studentCodeRegex.test(Student.value.studentCode)) {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mã số sinh viên phải có dạng DH/CD/LT + 8 chữ số', life: 3000 });
            return;
        }
    }

    // Validate Regex Phone
    if (Student.value.phone && Student.value.phone.trim() !== '') {
        const phoneRegex = /^0[0-9]{9}$/;
        if (!phoneRegex.test(Student.value.phone)) {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Số điện thoại bắt đầu bằng 0 và gồm 10 số', life: 3000 });
            return;
        }
    }

    const token = localStorage.getItem('token');

    let formattedDate = null;
    if (Student.value.birthDate) {
        const d = new Date(Student.value.birthDate);
        formattedDate = d.toLocaleDateString('en-CA');
    }

    const studentPayload = {
        fullName: Student.value.fullname,
        email: Student.value.email && Student.value.email.trim() !== '' ? Student.value.email : null,
        phone: Student.value.phone,
        classId: Student.value.classId,
        academicYearId: Student.value.academicYearId,
        birthDate: formattedDate,
        gender: Student.value.gender,
        schoolYear: new Date().getFullYear(),
        group: Student.value.group ? Number(Student.value.group) : null
    };

    // Chỉ đính kèm studentCode nếu là phương thức POST (Thêm mới)
    if (!isUpdate) {
        studentPayload.studentCode = Student.value.studentCode;
    }

    try {
        const url = isUpdate ? `http://localhost:8080/admin/students/${Student.value.id}` : 'http://localhost:8080/admin/students';
        const method = isUpdate ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(studentPayload)
        });

        const responseData = await response.json().catch(() => ({}));

        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: responseData.message || (isUpdate ? 'Cập nhật thông tin sinh viên thành công!' : 'Thêm mới sinh viên thành công!'), life: 3000 });

            // Reload lại table sau khi thêm / sửa để đồng bộ 100% data
            fetchStudentsFromBackend();

            studentDialog.value = false;
            Student.value = {};
            submitted.value = false;
        } else {
            toast.add({
                severity: 'error',
                summary: 'Thất bại',
                detail: responseData.message || 'Không thể lưu thông tin sinh viên.',
                life: 4000
            });
        }
    } catch (error) {
        console.error('Lỗi lưu thông tin sinh viên:', error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ hệ thống.', life: 3000 });
    }
}

function editStudent(studentData) {
    Student.value = { ...studentData };

    if (Student.value.birthDate) {
        Student.value.birthDate = new Date(Student.value.birthDate);
    }

    if (studentData.classCode && Array.isArray(classList.value)) {
        const foundClass = classList.value.find((c) => c.classCode === studentData.classCode);
        if (foundClass) {
            Student.value.classId = foundClass.id;

            const match = foundClass.classCode.match(/\d{2}/);
            if (match) {
                const startYear = 2000 + parseInt(match[0]);
                const foundYear = academicYears.value.find((y) => y.startYear === startYear);
                if (foundYear) {
                    Student.value.academicYearId = foundYear.id;
                }
            }
        }
    }

    Student.value.fullname = studentData.fullName || studentData.fullname;
    studentDialog.value = true;
}

function confirmDeleteStudent(studentData) {
    Student.value = studentData;
    deleteStudentDialog.value = true;
}

async function deleteStudent() {
    const token = localStorage.getItem('token');
    const targetCode = Student.value.studentCode;

    try {
        const response = await fetch(`http://localhost:8080/admin/students/${targetCode}/soft-delete`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });
        if (response.status === 200) {
            students.value = students.value.filter((studentItem) => studentItem.id !== Student.value.id);
            deleteStudentDialog.value = false;
            Student.value = {};
            fetchStudentsFromBackend();
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa sinh viên thành công!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể thực hiện hành động xóa sinh viên này.', life: 3000 });
        }
    } catch (error) {
        console.error('Lỗi xóa mềm sinh viên:', error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ hệ thống.', life: 3000 });
    }
}

const handleFileUpload = async (event) => {
    const file = event.target.files[0];

    if (!file) return;

    const token = localStorage.getItem('token');

    const formData = new FormData();
    formData.append('file', file);
    isProcessing.value = true;

    try {
        const response = await fetch('http://localhost:8080/admin/students/import', {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`
            },
            body: formData
        });

        const responseText = await response.text();
        let result = {};
        try {
            result = JSON.parse(responseText);
        } catch {
            result = { message: responseText };
        }

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: result.message || 'Nhập danh sách sinh viên thành công.',
                life: 3000
            });

            await fetchStudentsFromBackend();
        } else {
            toast.add({
                severity: 'error',
                summary: 'Lỗi',
                detail: result.message || 'Có lỗi xảy ra khi import dữ liệu.',
                life: 4000
            });
        }
    } catch (error) {
        console.error(error);
        toast.add({
            severity: 'error',
            summary: 'Lỗi',
            detail: 'Không thể kết nối máy chủ',
            life: 4000
        });
    } finally {
        isProcessing.value = false;
        if (event.target) event.target.value = '';
    }
};

function confirmDeleteSelected() {
    deleteStudentsDialog.value = true;
}

async function deleteSelectedStudents() {
    const token = localStorage.getItem('token');
    const codesToDelete = selectedStudents.value.map((s) => s.studentCode);

    try {
        const response = await fetch('http://localhost:8080/admin/students/delete-multiple', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(codesToDelete)
        });

        if (response.ok) {
            fetchStudentsFromBackend();
            deleteStudentsDialog.value = false;
            selectedStudents.value = null;
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã xóa các sinh viên đã chọn!', life: 3000 });
        }
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể xóa danh sách sinh viên.', life: 3000 });
    }
}
</script>

<template>
    <div>
        <Toast />
        <BlockUI :blocked="isProcessing" fullScreen />
        <div class="card">
            <Toolbar class="mb-6">
                <template #start>
                    <Button label="Thêm" icon="pi pi-plus" severity="secondary" class="mr-2" @click="openNew" />
                    <Button label="Xóa" icon="pi pi-trash" severity="secondary" @click="confirmDeleteSelected" :disabled="!selectedStudents || !selectedStudents.length" />
                </template>

                <Dialog v-model:visible="isProcessing" modal :closable="false" :draggable="false" :dismissableMask="false" :showHeader="false" class="p-4 rounded-xl max-w-sm">
                    <div class="flex flex-col items-center justify-center p-4 gap-4 text-center">
                        <ProgressSpinner style="width: 50px; height: 50px" strokeWidth="4" animationDuration=".8s" />
                        <div class="space-y-1">
                            <p class="font-bold text-gray-800 text-base">Đang nhập dữ liệu...</p>
                            <p class="text-xs text-gray-500">Hệ thống đang xử lý file Excel. Vui lòng không đóng trình duyệt hoặc thao tác khác.</p>
                        </div>
                    </div>
                </Dialog>
                <template #end>
                    <input type="file" ref="fileInput" @change="handleFileUpload" accept=".xlsx, .xls" class="hidden" />
                    <Button label="Import Excel" icon="pi pi-file-import" severity="info" class="mr-2" :disabled="isProcessing" @click="$refs.fileInput.click()" />
                </template>
            </Toolbar>

            <DataTable
                ref="dt"
                v-model:selection="selectedStudents"
                :value="students"
                dataKey="studentCode"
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
                        <h4 class="m-0">Danh sách sinh viên</h4>
                        <IconField>
                            <InputIcon>
                                <i class="pi pi-search" />
                            </InputIcon>
                            <InputText v-model="filters['global'].value" placeholder="Tìm kiếm..." @keyup.enter="fetchStudentsFromBackend" showClear />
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
                        <div class="flex items-center justify-center gap-2">
                            <Button icon="pi pi-pencil" outlined rounded class="!m-0" @click="editStudent(slotProps.data)" />
                            <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteStudent(slotProps.data)" />
                            <Button
                                :icon="slotProps.data.userStatus === 'LOCKED' ? 'pi pi-unlock' : 'pi pi-lock'"
                                outlined
                                rounded
                                class="!m-0"
                                :severity="slotProps.data.userStatus === 'LOCKED' ? 'success' : 'warn'"
                                v-tooltip.top="slotProps.data.userStatus === 'LOCKED' ? 'Mở khóa tài khoản' : 'Khóa tài khoản'"
                                @click="slotProps.data.userStatus === 'LOCKED' ? unlockStudentAccount(slotProps.data) : confirmLockStudent(slotProps.data)"
                            />
                        </div>
                    </template>
                </Column>
            </DataTable>
        </div>

        <Dialog v-model:visible="studentDialog" :style="{ width: '750px' }" :header="Student.id ? 'Sửa Thông Tin Sinh Viên' : 'Thêm Sinh Viên Mới'" :modal="true">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-2">
                <div class="flex flex-col gap-2">
                    <label for="studentCode" class="font-bold">Mã số SV <span class="text-red-500">*</span></label>
                    <InputText id="studentCode" v-model.trim="Student.studentCode" required="true" autofocus :invalid="submitted && !Student.studentCode" placeholder="Nhập MSSV" :disabled="!!Student.id" />
                    <small v-if="submitted && !Student.studentCode" class="text-red-500">Vui lòng nhập mã số SV.</small>
                </div>

                <div class="flex flex-col gap-2">
                    <label for="name" class="font-bold">Họ và tên <span class="text-red-500">*</span></label>
                    <InputText id="name" v-model.trim="Student.fullname" required="true" :invalid="submitted && !Student.fullname" placeholder="Nhập họ tên" />
                    <small v-if="submitted && !Student.fullname" class="text-red-500">Vui lòng nhập họ tên.</small>
                </div>

                <div class="flex flex-col gap-2">
                    <label for="email" class="font-bold">Email</label>
                    <InputText id="email" type="email" v-model.trim="Student.email" placeholder="Nhập email" />
                </div>

                <div class="flex flex-col gap-2">
                    <label for="phone" class="font-bold">Số điện thoại</label>
                    <InputText id="phone" v-model.trim="Student.phone" placeholder="Nhập số điện thoại" />
                </div>

                <div class="flex flex-col gap-2 md:col-span-2">
                    <label class="font-bold">Lớp học <span class="text-red-500">*</span></label>
                    <Dropdown
                        v-model="Student.classId"
                        :options="classList"
                        optionLabel="classCode"
                        optionValue="id"
                        @change="onClassChange"
                        placeholder="-- Tìm kiếm theo mã lớp --"
                        :filter="true"
                        filterPlaceholder="Gõ mã lớp (VD: D23_TH01)..."
                        :filterFields="['classCode']"
                        class="w-full"
                        :invalid="submitted && !Student.classId"
                    >
                        <template #option="slotProps">
                            <div class="flex flex-col">
                                <span class="font-bold text-primary">{{ slotProps.option.classCode }}</span>
                            </div>
                        </template>
                    </Dropdown>
                    <small v-if="submitted && !Student.classId" class="text-red-500">Vui lòng chọn lớp học.</small>
                </div>
                <div class="flex flex-col gap-2 md:col-span-2">
                    <label class="font-bold">Niên khóa</label>
                    <InputText :value="displayAcademicYear" disabled placeholder="-- Tự động điền theo Lớp học --" class="w-full font-bold text-gray-500 bg-gray-100" />
                </div>
                <div class="flex flex-col gap-2">
                    <label for="dob" class="font-bold">Ngày sinh</label>
                    <DatePicker id="dob" v-model="Student.birthDate" dateFormat="dd/mm/yy" showIcon placeholder="Chọn ngày sinh" fluid />
                </div>
                <div class="flex flex-col gap-2">
                    <label for="group" class="font-bold">Nhóm</label>
                    <Dropdown id="group" v-model="Student.group" :options="groupOptions" placeholder="-- Chọn nhóm --" class="w-full" showClear />
                </div>
                <div class="flex flex-col gap-2">
                    <label class="font-bold">Giới tính</label>
                    <div class="flex items-center gap-4 mt-1">
                        <div class="flex items-center gap-2">
                            <RadioButton id="genderM" v-model="Student.gender" name="gender" value="MALE" />
                            <label for="genderM" class="cursor-pointer">Nam</label>
                        </div>
                        <div class="flex items-center gap-2">
                            <RadioButton id="genderF" v-model="Student.gender" name="gender" value="FEMALE" />
                            <label for="genderF" class="cursor-pointer">Nữ</label>
                        </div>
                        <div class="flex items-center gap-2">
                            <RadioButton id="genderO" v-model="Student.gender" name="gender" value="OTHER" />
                            <label for="genderO" class="cursor-pointer">Khác</label>
                        </div>
                    </div>
                </div>
            </div>

            <template #footer>
                <Button label="Hủy" icon="pi pi-times" text @click="hideDialog" severity="secondary" />
                <Button label="Lưu" icon="pi pi-check" @click="saveStudent" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteStudentDialog" :style="{ width: '450px' }" header="Confirm" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl!" />
                <span v-if="Student"
                    >Are you sure you want to delete <b>{{ Student.fullname }}</b
                    >?</span
                >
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
        <Dialog v-model:visible="lockDialog" :style="{ width: '450px' }" header="Xác nhận Khóa tài khoản" :modal="true">
            <div class="flex flex-col gap-4 mt-2">
                <div class="flex items-center gap-4 text-orange-500">
                    <i class="pi pi-exclamation-triangle text-3xl" />
                    <span v-if="studentToLock">
                        Bạn đang khóa tài khoản sinh viên: <b>{{ studentToLock.fullname }}</b
                        >. Vui lòng chọn lý do khóa.
                    </span>
                </div>
                <div class="flex flex-col gap-2 mt-4">
                    <label class="font-bold">Lý do khóa <span class="text-red-500">*</span></label>
                    <Dropdown v-model="selectedLockReason" :options="lockReasons" optionLabel="label" optionValue="value" placeholder="-- Chọn lý do --" class="w-full" />
                </div>
            </div>
            <template #footer>
                <Button label="Hủy" icon="pi pi-times" text @click="lockDialog = false" severity="secondary" />
                <Button label="Khóa tài khoản" icon="pi pi-check" severity="danger" @click="lockStudentAccount" />
            </template>
        </Dialog>
    </div>
</template>
