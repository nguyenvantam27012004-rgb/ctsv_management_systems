<script setup>
import { onMounted, ref, watch } from 'vue';
import { useToast } from 'primevue/usetoast';
const requests = ref([]);
const formTypes = ref([]);
const activeTabCode = ref('');
const loading = ref(false);
const totalRecords = ref(0);
const rowsPerPage = ref(10);
const currentPage = ref(0);
const toast = useToast();
const isEditing = ref(false);
const editingRequestId = ref(null);
const displaySubmitModal = ref(false);
const uploadLoading = ref(false);
const studentProfile = ref({
    id: null,
    studentCode: '',
    classCode: '',
    email: '',
    fullName: '',
    phone: '',
    gender: '',
    birthDate: '',
    userId: null,
    faculty: 'Công nghệ Thông tin',
    degreeType: 'Đại học',
    programType: 'Chính quy',
    academicYear: '2023-2027',
    currentYear: '3',
    currentSemester: '2',
    schoolYear: '2025-2026'
});
const formExtraData = ref({
    permanentAddress: '',
    phone: '',
    schoolYear: '2025-2026',
    reasonNVQS: 'Bổ sung hồ sơ xin tạm hoãn nghĩa vụ quân sự tại địa phương.',
    isFamilyDifficult: false,
    otherReason: '',
    idCard: '',
    idCardDate: '',
    idCardPlace: '',
    major: 'Công nghệ thông tin',
    admissionDate: '25/08/2022',
    durationMonths: '46',
    tuitionFee: '3.500.000',
    policyType: 'NONE',
    orphanStatus: 'NOT_ORPHAN',
    currentDay: String(new Date().getDate()).padStart(2, '0'),
    currentMonth: String(new Date().getMonth() + 1).padStart(2, '0'),
    currentYear: '2026',
    studentNote: '',
});
const getStartOfCurrentSemester = () => {
    const now = new Date();
    const month = now.getMonth() + 1; 
    const year = now.getFullYear();
    
    if (month >= 9 && month <= 12) {
        return new Date(year, 8, 1, 0, 0, 0);
    } else if (month >= 1 && month <= 6) {
        return new Date(year, 1, 1, 0, 0, 0);
    } else {
        return new Date(year, 6, 1, 0, 0, 0);
    }
};
const newRequest = ref({
    requestTypeId: null,    
    title: '',
    reason: '',
    fileUrl: ''
});
const getStudentStatusLabel = (status) => {
    switch (status) {
        case 'PENDING': return { label: 'Đang chờ xử lý', class: 'text-orange-600 font-bold' };
        case 'PROCESSING': return { label: 'Đang xử lý', class: 'text-blue-600 font-bold' };
        case 'APPROVED': return { label: 'Đã phê duyệt', class: 'text-green-600 font-bold' };
        case 'REJECTED': return { label: 'Đã bị từ chối', class: 'text-red-600 font-bold' };
        default: return { label: status, class: 'text-gray-600' };
    }
};
const fetchActiveStudentProfile = async () => {
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/profile`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
           studentProfile.value.id = data.id;
            studentProfile.value.studentCode = data.studentCode;
            studentProfile.value.classCode = data.classCode;
            studentProfile.value.email = data.email;
            studentProfile.value.fullName = data.fullname;
            studentProfile.value.phone = data.phone;
            studentProfile.value.gender = data.gender;
            studentProfile.value.birthDate = data.birthDate;
            studentProfile.value.userId = data.userId;
            formExtraData.value.phone = data.phone || '';
            if (data.classCode) {
                const upperClass = data.classCode.toUpperCase();
                const firstChar = upperClass.charAt(0);
                let isCaoDang = false;
                if (firstChar === 'D') {
                    studentProfile.value.degreeType = 'Đại học';
                    isCaoDang = false;
                } else if (firstChar === 'C') {
                    studentProfile.value.degreeType = 'Cao đẳng';
                    isCaoDang = true;
                } else {
                    studentProfile.value.degreeType = 'Đại học';
                }
                let startYear = 2022; 
                const match = upperClass.match(/D(\d{2})/); 
                if (match && match[1]) {
                    startYear = 2000 + parseInt(match[1]);
                }
                const endYear = startYear + 4; 
                studentProfile.value.academicYear = `${startYear}-${endYear}`;
                const now = new Date();
                const currentRealYear = now.getFullYear(); 
                const currentRealMonth = now.getMonth() + 1;
                let schoolYearStart = currentRealYear;
                let currentSemester = "1";
                if (currentRealMonth >= 2 && currentRealMonth <= 6) {
                    schoolYearStart = currentRealYear - 1;
                    currentSemester = "2";
                } else if (currentRealMonth === 7 || currentRealMonth === 8) {
                    schoolYearStart = currentRealYear - 1;
                    currentSemester = "3"; 
                } else if (currentRealMonth >= 9) {
                    schoolYearStart = currentRealYear;
                    currentSemester = "1";
                }
                studentProfile.value.schoolYear = `${schoolYearStart}-${schoolYearStart + 1}`;
                studentProfile.value.currentSemester = currentSemester;
                let calculatedYear = schoolYearStart - startYear + 1;
                if (calculatedYear < 1) calculatedYear = 1;
                if (calculatedYear > 4) calculatedYear = 4; 
                studentProfile.value.currentYear = String(calculatedYear);
            if (data.classCode) {
                const upperClass = data.classCode.toUpperCase();
                if (upperClass.includes('TH')) {
                    studentProfile.value.faculty = 'Công nghệ Thông tin';
                    formExtraData.value.major = 'Công nghệ thông tin';
                } else if (upperClass.includes('VT')) {
                    studentProfile.value.faculty = 'Điện tử - Viễn thông';
                    formExtraData.value.major = 'Công nghệ Kỹ thuật Điện tử - Viễn thông';
                } else if (upperClass.includes('QT')) {
                    studentProfile.value.faculty = 'Quản trị Kinh doanh';
                    formExtraData.value.major = 'Quản trị Kinh doanh';
                } else if (upperClass.includes('KT')) {
                    studentProfile.value.faculty = 'Kế toán';
                    formExtraData.value.major = 'Kế toán';
                } else if (upperClass.includes('DS')) {
                    studentProfile.value.faculty = 'Thiết kế Đồ họa';
                    formExtraData.value.major = 'Thiết kế Đồ họa';
                }
            }
        }
    }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi đồng bộ', detail: 'Không thể bóc tách thông tin tài khoản',life: 3000  });
    }
};

const loadFormTypes = async () => {
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/administrative-requests/types`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            formTypes.value = data.map(type => {
                let label = type.typeCode; 
                if (type.typeCode.includes('nghĩa vụ quân sự')) label = "2. Đơn xin xác nhận hoãn nghĩa vụ quân sự";
                else if (type.typeCode.includes('xác nhận khác')) label = "1. Đơn xin xác nhận khác";
                else if (type.typeCode.includes('vay vốn')) label = "3. Giấy xác nhận vay vốn sinh viên";
                
                return {
                    ...type,
                    labelName: label
                };
            });

            if (formTypes.value.length > 0) {
                activeTabCode.value = formTypes.value[0].typeCode;
            }
        }
    } catch (e) {
        console.error(e);
    }
};
const loadMyRequests = async (page = 0, size = 10) => {
    if (!activeTabCode.value) return;
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/administrative-requests?page=${page}&size=${size}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            const allRequests = data.content || [];
            requests.value = allRequests.filter(r => r.typeCode === activeTabCode.value);
            totalRecords.value = requests.value.length;
        }
    } catch (e) {
        console.error(e);
    } finally {
        loading.value = false;
    }
};

watch(activeTabCode, () => {
    currentPage.value = 0;
    loadMyRequests(0, rowsPerPage.value);
});

const openCreateModal = () => {
    isEditing.value = false;
    editingRequestId.value = null;
    const currentType = formTypes.value.find(t => t.typeCode === activeTabCode.value);
    if (!currentType) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không xác định được cấu trúc biểu mẫu!',life: 3000  });
        return;
    }
    const startOfSemester = getStartOfCurrentSemester();
    const hasExistingInSemester = requests.value.some(r => {
        const createdDate = new Date(r.createdAt);
        return r.typeCode === currentType.typeCode && createdDate >= startOfSemester && r.status !== 'REJECTED';
    });

    if (hasExistingInSemester) {
        toast.add({ 
            severity: 'warn', 
            summary: 'Chặn trùng lặp', 
            detail: `Trong học kỳ này, bạn đã gửi đơn "${currentType.typeCode}" rồi. Mỗi học kỳ bạn chỉ được tạo 01 đơn cho mỗi loại thủ tục!`,
            life: 5000
        });
        return;
    }
    newRequest.value = {
        requestTypeId: currentType.id, 
        title: currentType.typeCode,   
        reason: '',
        fileUrl: ''
    };
    displaySubmitModal.value = true;
};

const validateForm = () => {
    if (!formExtraData.value.currentDay || !formExtraData.value.currentMonth || !formExtraData.value.currentYear) {
        toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng điền đầy đủ Ngày / Tháng / Năm làm đơn ở cuối văn bản!',life: 3000  });
        return false;
    }
    const regexOnlyLetters = /^[\p{L}\s]+$/u;
    const regexOnlyNumbers = /^\d+$/;
    const regexCccd = /^\d{12}$/;
    if (activeTabCode.value.includes('nghĩa vụ quân sự')) {
        if (!formExtraData.value.permanentAddress.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Hộ khẩu thường trú là bắt buộc, vui lòng không để trống!',life: 3000  });
            return false;
        }
        if (!formExtraData.value.phone.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng nhập Số điện thoại liên lạc!',life: 3000  });
            return false;
        }
        if (!regexOnlyNumbers.test(formExtraData.value.phone.trim())) {
            toast.add({ severity: 'warn', summary: 'Sai định dạng', detail: 'Số điện thoại liên lạc bắt buộc phải là ký tự số!',life: 3000  });
            return false;
        }
        if (!formExtraData.value.reasonNVQS.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng điền chi tiết Lý do xác nhận hoãn NVQS!',life: 3000  });
            return false;
        }
    } 
    else if (activeTabCode.value.includes('vay vốn')) {
        if (!formExtraData.value.idCard.trim() || !formExtraData.value.idCardDate.trim() || !formExtraData.value.idCardPlace.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng nhập đầy đủ thông tin CMND/CCCD (Số, ngày cấp, nơi cấp)!',life: 3000  });
            return false;
        }
        const cleanIdCard = formExtraData.value.idCard.trim();
        if (!regexCccd.test(cleanIdCard)) {
            toast.add({ severity: 'warn', summary: 'Sai định dạng', detail: 'Số CCCD không hợp lệ! Bản khai bắt buộc phải nhập đúng 12 chữ số!',life: 3000  });
            return false;
        }
        if (!formExtraData.value.major.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng điền tên Ngành học của bạn!',life: 3000  });
            return false;
        }
        if (!regexOnlyLetters.test(formExtraData.value.major.trim())) {
            toast.add({ severity: 'warn', summary: 'Sai định dạng', detail: 'Tên ngành học chỉ được chứa ký tự chữ, không chứa chữ số!',life: 3000  });
            return false;
        }
        const cleanTuition = formExtraData.value.tuitionFee ? String(formExtraData.value.tuitionFee).trim() : '';
        if (!cleanTuition) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng điền số tiền học phí hàng tháng!',life: 3000  });
            return false;
        }
        const rawNumbersOnly = cleanTuition.replace(/[\.,\sđđ]/g, ''); 
        if (!/^\d+$/.test(rawNumbersOnly)) {
            toast.add({ severity: 'warn', summary: 'Sai định dạng', detail: 'Số tiền học phí bắt buộc phải là ký tự số!',life: 3000  });
            return false;
        }
    } 
    else {
        if (!formExtraData.value.permanentAddress.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Hộ khẩu thường trú là bắt buộc, vui lòng không để trống!',life: 3000  });
            return false;
        }
        if (!formExtraData.value.isFamilyDifficult && !formExtraData.value.otherReason.trim()) {
            toast.add({ 
                severity: 'warn', 
                summary: 'Thiếu thông tin', 
                detail: 'Vui lòng nhập nội dung yêu cầu cần xác nhận khác hoặc tích chọn xác nhận hoàn cảnh khó khăn!' ,life: 3000 
            });
            return false;
        }
    }
    return true;
};
const openEditModal = (request) => {
    editingRequestId.value = request.id;
    isEditing.value = true;
    const currentType = formTypes.value.find(t => t.typeCode === request.typeCode);
    if (currentType) {
        newRequest.value.requestTypeId = currentType.id;
    }
    newRequest.value.title = request.title;
    newRequest.value.fileUrl = request.fileUrl;
    if (request.reason) {
        if (request.typeCode.includes('nghĩa vụ quân sự')) {
            const match = request.reason.match(/Lý do hoãn NVQS:\s*(.*?)(?:\.\.\.|$)/);
            if (match) formExtraData.value.reasonNVQS = match[1];
        } else if (request.typeCode.includes('vay vốn')) {
        } else {
            const match = request.reason.match(/Nội dung:\s*(.*?)(?:\.\.\.|$)/);
            if (match) formExtraData.value.otherReason = match[1];
        }
    }
    displaySubmitModal.value = true;
};
const handleFileUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    uploadLoading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/api/files/upload', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` }, // KHÔNG thêm Content-Type
            body: formData
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            newRequest.value.fileUrl = result.fileUrl; // Gán URL thật từ Backend trả về
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Tải minh chứng lên thành công!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Tải ảnh thất bại', life: 3000 });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ', life: 3000 });
    } finally {
        uploadLoading.value = false;
    }
};
const handleSaveRequest = async () => {
    if (!validateForm()) return;
    const baseDateString = `[Ngày làm đơn: ${formExtraData.value.currentDay}/${formExtraData.value.currentMonth}/${formExtraData.value.currentYear}]`;
     const birthDateValue = studentProfile.value.birthDate 
        ? new Date(studentProfile.value.birthDate).toLocaleDateString('vi-VN') 
        : '';
    if (activeTabCode.value.includes('nghĩa vụ quân sự')) {
        newRequest.value.reason = `${baseDateString} | SĐT: ${formExtraData.value.phone.trim()} | Địa chỉ: ${formExtraData.value.permanentAddress.trim()} | Ngày sinh: ${birthDateValue} | Khóa học: ${studentProfile.value.academicYear} | Học kỳ: ${studentProfile.value.currentSemester} | Năm học: ${studentProfile.value.schoolYear} | Lý do hoãn NVQS: ${formExtraData.value.reasonNVQS.trim()}`;
    } else if (activeTabCode.value.includes('vay vốn')) {
        newRequest.value.reason = `${baseDateString} | CCCD: ${formExtraData.value.idCard.trim()} | Ngày cấp: ${formExtraData.value.idCardDate} | Nơi cấp: ${formExtraData.value.idCardPlace.trim()} | Ngành: ${formExtraData.value.major.trim()} | Học phí: ${formExtraData.value.tuitionFee.trim()} | Diện: ${formExtraData.value.policyType} | Đối tượng: ${formExtraData.value.orphanStatus} | Ngày sinh: ${birthDateValue} | Khóa học: ${studentProfile.value.academicYear} | Học kỳ: ${studentProfile.value.currentSemester} | Năm học: ${studentProfile.value.schoolYear}`;
    } else {
        newRequest.value.reason = `${baseDateString} | Địa chỉ: ${formExtraData.value.permanentAddress.trim()} | Ngày sinh: ${birthDateValue} | Khóa học: ${studentProfile.value.academicYear} | Học kỳ: ${studentProfile.value.currentSemester} | Năm học: ${studentProfile.value.schoolYear} | Nội dung yêu cầu: ${formExtraData.value.otherReason.trim()}`;
    }
    loading.value = true; 
    try {
        const token = localStorage.getItem('token');
        const url = isEditing.value 
            ? `http://localhost:8080/student/administrative-requests/update/${editingRequestId.value}`
            : 'http://localhost:8080/student/administrative-requests/create';
        const method = isEditing.value ? 'PUT' : 'POST';
        const response = await fetch(url, {
            method: method,
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}` 
            },
            body: JSON.stringify(newRequest.value)
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            displaySubmitModal.value = false;
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đơn của bạn đã gửi thành công lên phòng CTSV!',life: 3000  });
            loadMyRequests(currentPage.value, rowsPerPage.value);
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ không thể gửi đơn',life: 3000  });
    } finally {
        loading.value = false;
    }
};
const handleDeleteStudentRequest = async (id) => {
    if (!confirm("Bạn có chắc chắn muốn hủy bỏ và xóa vĩnh viễn đơn yêu cầu hành chính này không?")) return;
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/administrative-requests/delete/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            toast.add({ severity: 'success', summary: 'Đã hủy đơn', detail: result.message });
            loadMyRequests(currentPage.value, rowsPerPage.value); // Tải lại danh sách sau khi xóa
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Không thể xóa đơn tại thời điểm này',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ khi thực hiện xóa',life: 3000  });
    } finally {
        loading.value = false;
    }
};
const onPageChange = (event) => {
    currentPage.value = event.page;
    rowsPerPage.value = event.rows;
    loadMyRequests(event.page, event.rows);
};
const formatBirthDate = (dateStr) => {
    if (!dateStr) return { d: '', m: '', y: '' };
    const date = new Date(dateStr);
    return {
        d: String(date.getDate()).padStart(2, '0'),
        m: String(date.getMonth() + 1).padStart(2, '0'),
        y: String(date.getFullYear())
    };
};
onMounted(() => {
    fetchActiveStudentProfile();
    loadFormTypes();
});
</script>

<template>
    <div class="card p-4 bg-gray-100 min-h-screen">
        
        <div class="flex flex-wrap gap-1 mb-4 border border-gray-300 bg-white p-2 rounded shadow-sm">
            <button v-for="type in formTypes" :key="type.id"
                @click="activeTabCode = type.typeCode"
                :class="['px-4 py-2 text-xs font-semibold border border-gray-300 transition-colors', 
                    activeTabCode === type.typeCode 
                    ? 'bg-blue-600 text-white shadow' 
                    : 'bg-white text-gray-700 hover:bg-gray-100']">
                {{ type.labelName || type.typeCode }}
            </button>
        </div>

        <div class="bg-white p-4 rounded shadow-sm border border-gray-300">
            <div class="flex justify-between items-center mb-4">
                <div class="flex items-center gap-2 text-xs text-gray-600">
                    <span>Xem</span>
                    <select class="border rounded p-1" v-model="rowsPerPage" @change="loadMyRequests(0, rowsPerPage)">
                        <option :value="10">10</option>
                        <option :value="25">25</option>
                    </select>
                    <span>mục</span>
                </div>
                <Button label="Tạo giấy xác nhận" class="bg-cyan-500 hover:bg-cyan-600 text-white border-none py-2 px-4 rounded text-xs shadow font-bold" @click="openCreateModal" />
            </div>
            <DataTable :value="requests" lazy paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" 
                responsiveLayout="scroll" class="p-datatable-sm custom-table text-xs" emptyMessage="Không tìm thấy dòng nào phù hợp">
                <Column field="id" header="ID" class="w-[70px] font-bold text-center"></Column>
                <Column field="title" header="Tên form"></Column>
                <Column header="Sinh viên">
                    <template #body>{{ studentProfile.fullName }}</template>
                </Column>
                <Column header="Ngày tạo">
                    <template #body="s">
                        {{ s.data.createdAt ? new Date(s.data.createdAt).toLocaleDateString('vi-VN') : '---' }}
                    </template>
                </Column>
                <Column header="Trạng thái" class="text-center w-[130px]">
                    <template #body="s">
                        <span :class="getStudentStatusLabel(s.data.status).class">
                            {{ getStudentStatusLabel(s.data.status).label }}
                        </span>
                    </template>
                </Column>
                <Column header="Ngày hẹn trả">
                    <template #body="s">
                        <span v-if="s.data.dueDate" class="text-green-600 font-semibold">
                            {{ new Date(s.data.dueDate).toLocaleDateString('vi-VN') }}
                        </span>
                        <span v-else class="text-gray-400 italic">---</span>
                    </template>
                </Column>
                <Column field="adminNote" header="Ghi chú"></Column>
                <Column header="Thao tác" class="text-center w-[120px]">
                    <template #body="s">
                        <div class="flex gap-2 justify-center">
                            <Button v-if="s.data.status === 'PENDING' || s.data.status === 'REJECTED'" icon="pi pi-pencil" severity="secondary" size="small" outlined 
                                @click="openEditModal(s.data)" title="Xem & Chỉnh sửa nội dung" />
                            <Button v-if="s.data.status === 'PENDING'" icon="pi pi-trash" severity="danger" size="small" outlined 
                                @click="handleDeleteStudentRequest(s.data.id)" title="Hủy đơn vĩnh viễn" />
                        </div>
                    </template>
                </Column>
            </DataTable>
            <div class="text-xs text-gray-500 mt-3">Đang xem 0 đến {{ requests.length }} trong tổng số {{ totalRecords }} mục</div>
        </div>
        <Dialog v-model:visible="displaySubmitModal" :header="isEditing ? 'Cập nhật, sửa đổi đơn trực tuyến' : 'Tạo giấy xác nhận hành chính trực tuyến'" modal class="w-full sm:w-[95vw] md:w-[85vw] lg:w-[65vw]" appendTo="body">
            
            <div class="border border-gray-300 p-6 bg-white mx-auto font-times text-gray-800 text-[13px] leading-relaxed max-w-[800px]">
                <!-- MẪU 1: ĐƠN XIN XÁC NHẬN 1 - HOÃN NVQS -->
                <div v-if="activeTabCode.includes('nghĩa vụ quân sự')">
                    <div class="text-center mb-4">
                        <h5 class="font-bold uppercase tracking-wider text-xs mb-0.5">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                        <div class="font-bold text-[11px]">Độc lập – Tự do – Hạnh phúc</div>
                        <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
                    </div>
                    <div class="text-center mb-4"><h4 class="font-bold text-sm uppercase">ĐƠN XIN XÁC NHẬN TẠM HOÃN NGHĨA VỤ QUÂN SỰ</h4></div>
                    <div class="mb-4">Kính gửi: Ban Giám Học Trường Đại học Công nghệ Sài Gòn</div>

                    <div class="flex flex-wrap gap-y-2.5 text-xs font-times items-center">
                        <div class="w-full sm:w-1/2">Họ và tên: <input type="text" :value="studentProfile.fullName" disabled class="border-b border-gray-400 w-2/3 bg-gray-50 px-1 focus:outline-none font-medium" /></div>
                        <div class="w-full sm:w-1/2">
                            Sinh ngày: <input type="text" :value="formatBirthDate(studentProfile.birthDate).d" disabled class="border-b border-gray-400 w-7 text-center bg-gray-50 focus:outline-none" /> 
                            tháng <input type="text" :value="formatBirthDate(studentProfile.birthDate).m" disabled class="border-b border-gray-400 w-7 text-center bg-gray-50 focus:outline-none" /> 
                            năm <input type="text" :value="formatBirthDate(studentProfile.birthDate).y" disabled class="border-b border-gray-400 w-12 text-center bg-gray-50 focus:outline-none" />
                            <span class="ml-2">Giới tính:</span>
                            <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'MALE'" disabled /> Nam</label>
                            <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'FEMALE'" disabled /> Nữ</label>
                        </div>
                        <div class="w-full">Hộ khẩu thường trú: <input type="text" v-model="formExtraData.permanentAddress" class="border-b border-gray-400 w-4/5 px-1 focus:outline-none" placeholder="Nhập địa chỉ đăng ký thường trú..." /></div>
                        <div class="w-full sm:w-1/2">Số điện thoại: <input type="text" v-model="formExtraData.phone" class="border-b border-gray-400 w-2/3 px-1 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/2">Hiện đang học lớp: <input type="text" :value="studentProfile.classCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none font-medium" /></div>
                        <div class="w-full sm:w-1/2">Mã số sinh viên: <input type="text" :value="studentProfile.studentCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none font-medium" /></div>
                        <div class="w-full sm:w-1/2">Hệ đào tạo: <input type="text" :value="studentProfile.degreeType" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/2">Khóa học: <input type="text" :value="studentProfile.academicYear" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/2">Loại hình đào tạo: <input type="text" :value="studentProfile.programType" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full">Khoa: <input type="text" :value="studentProfile.faculty" disabled class="border-b border-gray-400 w-2/3 bg-gray-50 focus:outline-none" /></div>
                    </div>

                    <div class="text-justify my-4 text-xs font-times leading-6">
                        Nay tôi làm đơn này gửi tới Ban Giám Hiệu Trường Đại học Công nghệ Sài Gòn xin xác nhận tôi hiện là sinh viên của Trường, năm học: 
                        <input type="text" v-model="formExtraData.schoolYear" class="border border-gray-400 w-24 text-center mx-1 focus:outline-none font-sans" /> 
                        Lý do xác nhận: <input type="text" v-model="formExtraData.reasonNVQS" class="border-b border-gray-400 w-1/2 px-1 focus:outline-none font-sans text-red-600 font-semibold" /> tại địa phương.
                        <br>Rất mong được sự chấp thuận của Ban Giám Hiệu.
                    </div>
                    <table class="w-full text-xs mt-4" style="font-family: 'Times New Roman', Times, serif;">
                    <tr>
                        <td style="width: 45%;"></td>
                        <td style="width: 55%; text-align: center;">
                            <div class="italic text-gray-800">
                                Tp.Hồ Chí Minh, ngày {{ formExtraData.currentDay }} tháng {{ formExtraData.currentMonth }} năm {{ formExtraData.currentYear }}
                            </div>
                            <div class="font-bold text-gray-900 uppercase mt-1">Người làm đơn</div>
                            <div class="h-16"></div>
                            <div class="italic text-gray-700 font-semibold uppercase">{{ studentProfile.fullName }}</div>
                        </td>
                    </tr>
                </table>

                <div class="border-t border-dashed border-gray-400 my-4"></div>

                <div class="text-center font-bold text-xs uppercase mb-2" style="font-family: 'Times New Roman', Times, serif;">XÁC NHẬN CỦA TRƯỜNG ĐẠI HỌC CÔNG NGHỆ SÀI GÒN</div>
                <div class="text-xs mb-2" style="font-family: 'Times New Roman', Times, serif;">Xác nhận sinh viên: <span class="font-bold uppercase">{{ studentProfile.fullName }}</span></div>

                <table class="w-full text-xs" style="font-family: 'Times New Roman', Times, serif; border-collapse: collapse;">
                    <tr>
                        <td style="width: 28%; padding: 2px 0;">Sinh viên năm thứ: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.currentYear }}</span></td>
                        <td style="width: 17%; padding: 2px 0;">Học kỳ: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.currentSemester }}</span></td>
                        <td style="width: 28%; padding: 2px 0;">Năm học: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.schoolYear }}</span></td>
                        <td style="width: 27%; padding: 2px 0;">Khóa học: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.academicYear }}</span></td>
                    </tr>
                </table>

                <table class="w-full text-xs mt-1" style="font-family: 'Times New Roman', Times, serif;">
                    <tr>
                        <td style="width: 35%; padding: 2px 0;">MSSV: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.studentCode }}</span></td>
                        <td style="width: 65%; padding: 2px 0;">Khoa: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.faculty }}</span></td>
                    </tr>
                    <tr>
                        <td colspan="2" style="padding: 4px 0;">Hệ đào tạo: <span class="inline-block border border-black px-2 font-bold">{{ studentProfile.programType }}</span> của Trường Đại học Công nghệ Sài Gòn.</td>
                    </tr>
                </table>

                <table class="w-full text-xs mt-4" style="font-family: 'Times New Roman', Times, serif;">
                    <tr>
                        <td style="width: 45%;"></td>
                        <td style="width: 55%; text-align: center; vertical-align: top;">
                            <div class="italic text-gray-800">Tp.Hồ Chí Minh, ngày ..... tháng ..... năm 2026</div>
                            <div class="font-bold text-gray-900 uppercase mt-1">HIỆU TRƯỞNG</div>
                            <div class="text-[10px] italic text-gray-600 font-normal">(Hoặc người thừa lệnh ký duyệt)</div>
                            <div class="h-16"></div>
                            <div class="font-bold text-gray-900">PGS. TS. Cao Hào Thi</div>
                        </td>
                    </tr>
                </table>
                </div>
                <div v-else-if="activeTabCode.includes('xác nhận khác')">
                    <div class="text-center mb-4">
                        <h5 class="font-bold uppercase tracking-wider text-xs mb-0.5">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                        <div class="font-bold text-[11px]">Độc lập – Tự do – Hạnh phúc</div>
                        <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
                    </div>
                    <div class="text-center mb-4"><h4 class="font-bold text-sm uppercase">ĐƠN XIN XÁC NHẬN </h4></div>
                    <div class="mb-4">Kính gửi: Phòng Công tác Sinh viên</div>

                    <div class="flex flex-wrap gap-y-2.5 text-xs font-times items-center">
                        <div class="w-full sm:w-2/3">Tôi tên: <input type="text" :value="studentProfile.fullName" disabled class="border-b border-gray-400 w-2/3 bg-gray-50 px-1 focus:outline-none font-medium" /></div>
                        <div class="w-full sm:w-1/3">Sinh ngày: <input type="text" :value="studentProfile.birthDate" disabled class="border-b border-gray-400 w-24 text-center bg-gray-50 focus:outline-none" /> 
                            Giới tính: <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'MALE'" disabled />Nam</label>
                            <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'FEMALE'" disabled />Nữ</label>
                        </div>
                        <div class="w-full sm:w-1/3">Học lớp: <input type="text" :value="studentProfile.classCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/3">Khoa: <input type="text" :value="studentProfile.faculty" disabled class="border-b border-gray-400 w-2/3 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/3">MSSV: <input type="text" :value="studentProfile.studentCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none font-medium" /></div>
                        <div class="w-full">Hộ khẩu thường trú: <textarea v-model="formExtraData.permanentAddress" class="border border-gray-300 w-full p-1 rounded focus:outline-none font-sans" rows="2" placeholder="Nhập địa chỉ thường trú..."></textarea></div>
                        <div class="w-full sm:w-1/3">Bậc đào tạo: <input type="text" :value="studentProfile.degreeType" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 focus:outline-none" /></div>
                        <div class="w-full sm:w-2/3">Hệ đào tạo: <input type="text" :value="studentProfile.programType" disabled class="border-b border-gray-400 w-1/3 bg-gray-50 focus:outline-none" /> của Trường Đại học Công nghệ Sài Gòn.</div>
                        <div class="w-full">Số điện thoại liên lạc: <input type="text" v-model="formExtraData.phone" class="border-b border-gray-400 w-1/3 px-1 focus:outline-none" /></div>
                    </div>

                    <div class="text-xs font-times mt-3">
                        Nay tôi làm đơn này xin nhà trường cấp giấy chứng nhận tôi là sinh viên đang theo học tại trường để bổ túc hồ sơ xin:
                        <div class="mt-2 ml-4 flex flex-col gap-2">
                            <label class="flex items-center gap-2 font-semibold text-blue-700"><input type="checkbox" v-model="formExtraData.isFamilyDifficult" /> Xác nhận giảm trừ gia cảnh</label>
                            <div class="flex items-center gap-1">Xác nhận khác (Ghi rõ yêu cầu cần xác nhận): <input type="text" v-model="formExtraData.otherReason" class="border-b border-gray-400 flex-1 px-1 focus:outline-none text-red-600 font-semibold" /></div>
                        </div>
                        <div class="mt-3">Trân trọng kính chào.</div>
                    </div>

                    <div class="text-right text-xs italic mb-2">
                        Tp.Hồ Chí Minh, ngày 
                        <input type="text" v-model="formExtraData.currentDay" class="border border-gray-400 w-8 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="dd" /> 
                        tháng 
                        <input type="text" v-model="formExtraData.currentMonth" class="border border-gray-400 w-8 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="mm" /> 
                        năm 
                        <input type="text" v-model="formExtraData.currentYear" class="border border-gray-400 w-12 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="yyyy" />
                    </div>
                    
                    <div class="grid grid-cols-2 text-center text-xs font-times mt-4 border-b border-dashed pb-6">
                        <div>
                            Hiện là sinh viên năm thứ <input type="text" :value="studentProfile.currentYear" disabled class="w-7 border bg-gray-100 text-center" /> Học kỳ: <input type="text" :value="studentProfile.currentSemester" disabled class="w-7 border bg-gray-100 text-center" /><br class="mb-1">
                            Năm học <input type="text" :value="studentProfile.schoolYear" disabled class="w-20 border bg-gray-100 text-center mt-1" /> Khóa học: <input type="text" :value="studentProfile.academicYear" disabled class="w-20 border bg-gray-100 text-center" />
                        </div>
                        <div class="font-bold">HIỆU TRƯỞNG<br><br><br><input type="text" disabled value="PGS. TS. Cao Hào Thi" class="border border-gray-300 text-center text-xs w-40 bg-gray-50" /></div>
                    </div>
                </div>
                <!-- MẪU 3: GIẤY XÁC NHẬN - VAY VỐN TÍN DỤNG-->
                <div v-else-if="activeTabCode.includes('vay vốn')">
                    <div class="text-center mb-4">
                        <h5 class="font-bold uppercase tracking-wider text-xs mb-0.5">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                        <div class="font-bold text-[11px]">Độc lập – Tự do – Hạnh phúc</div>
                        <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
                    </div>
                    <div class="text-center mb-4"><h4 class="font-bold text-sm uppercase">GIẤY XÁC NHẬN VAY VỐN SINH VIÊN</h4></div>
                    <div class="flex flex-wrap gap-y-2.5 text-xs font-times items-center">
                        <div class="w-full sm:w-1/2">Họ và tên: <input type="text" :value="studentProfile.fullName" disabled class="border-b border-gray-400 w-2/3bg-transparent px-1 focus:outline-none font-medium text-gray-900" style="opacity: 1; -webkit-text-fill-color: currentcolor;" /></div>
                        <div class="w-full sm:w-1/2">Sinh ngày: <input type="text" :value="studentProfile.birthDate" disabled class="border-b border-gray-400 w-24 text-center bg-gray-50 focus:outline-none" /> 
                            Giới tính: <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'MALE'" disabled /> Nam</label>
                            <label class="ml-1"><input type="radio" :checked="studentProfile.gender === 'FEMALE'" disabled /> Nữ</label></div>
                        <div class="w-full">CMND số: <input type="text" v-model="formExtraData.idCard" class="border-b border-gray-400 w-32 px-1 focus:outline-none font-semibold text-blue-700" placeholder="Nhập số CMND/CCCD..." /> ngày cấp <input type="date" v-model="formExtraData.idCardDate" class="border-b border-gray-400 px-1 focus:outline-none text-blue-700 font-semibold" /> Nơi cấp <input type="text" v-model="formExtraData.idCardPlace" class="border-b border-gray-400 w-44 px-1" placeholder="Công an tỉnh..." /></div>
                        <div class="w-full">Mã trường theo học (mã quy ước tuyển sinh ĐH, CĐ, TCCN): <b>DSG</b></div>
                        <div class="w-full">Tên trường: Trường Đại học Công nghệ Sài Gòn</div>
                        <div class="w-full">Ngành học: <input type="text" v-model="formExtraData.major" class="border-b border-gray-400 w-1/2 px-1 focus:outline-none" /></div>
                        <div class="w-full sm:w-1/3">Hệ đào tạo: <input type="text" :value="studentProfile.degreeType" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 text-center" /></div>
                        <div class="w-full sm:w-1/3">Khóa: <input type="text" :value="studentProfile.academicYear" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 text-center" /></div>
                        <div class="w-full sm:w-1/3">Loại hình đào tạo: Chính quy</div>
                        <div class="w-full sm:w-1/3">Lớp: <input type="text" :value="studentProfile.classCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 text-center" /></div>
                        <div class="w-full sm:w-1/3">Mã SV: <input type="text" :value="studentProfile.studentCode" disabled class="border-b border-gray-400 w-1/2 bg-gray-50 text-center font-medium" /></div>
                        <div class="w-full sm:w-1/3">Khoa: <input type="text" :value="studentProfile.faculty" disabled class="border-b border-gray-400 w-2/3 bg-gray-50" /></div>
                        <div class="w-full">Ngày nhập học: <input type="text" v-model="formExtraData.admissionDate" class="border-b border-gray-400 w-24 text-center" /> Thời gian ra trường (dự kiến): <input type="text" class="border-b border-gray-400 w-6 text-center" /> tháng <input type="text" class="border-b border-gray-400 w-6 text-center" /> năm <input type="text" class="border-b border-gray-400 w-12 text-center" /></div>
                        <div class="w-full">(Thời gian học tại trường: <input type="text" v-model="formExtraData.durationMonths" class="border-b border-gray-400 w-10 text-center" /> tháng)</div>
                        <div class="w-full">- Số tiền học phí hàng tháng:(Học phí học kỳ) <input type="text" v-model="formExtraData.tuitionFee" class="border-b border-gray-400 w-32 text-center font-semibold text-red-600" /> đồng.</div>
                        <div class="w-full flex items-start gap-4 mt-1">
                            <div>Thuộc diện:</div>
                            <div class="flex flex-col gap-1">
                                <label><input type="radio" name="dien" v-model="formExtraData.policyType" value="NONE" /> Không miễn giảm</label>
                                <label><input type="radio" name="dien" v-model="formExtraData.policyType" value="REDUCED" /> Giảm học phí</label>
                                <label><input type="radio" name="dien" v-model="formExtraData.policyType" value="EXEMPTED" /> Miễn học phí</label>
                            </div>
                        </div>
                        <div class="w-full flex items-start gap-4 mt-1">
                            <div>Thuộc đối tượng:</div>
                            <div class="flex flex-col gap-1">
                                <label><input type="radio" name="doituong" v-model="formExtraData.orphanStatus" value="ORPHAN" /> Mồ côi</label>
                                <label><input type="radio" name="doituong" v-model="formExtraData.orphanStatus" value="NOT_ORPHAN" /> Không mồ côi</label>
                            </div>
                        </div>
                        <div class="w-full">- Trong thời gian theo học tại trường, anh (chị) <b>{{ studentProfile.fullName }}</b> không bị xử phạt hành chính trở lên về các hành vi: cờ bạc, nghiện hút, trộm cắp, buôn lậu.</div>
                        <div class="w-full">- Số tài khoản của nhà trường: 8770199, tại ngân hàng Á Châu (ACB).</div>
                    </div>

                    <div class="text-right text-xs italic mb-2">
                        Tp.Hồ Chí Minh, ngày 
                        <input type="text" v-model="formExtraData.currentDay" class="border border-gray-400 w-8 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="dd" /> 
                        tháng 
                        <input type="text" v-model="formExtraData.currentMonth" class="border border-gray-400 w-8 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="mm" /> 
                        năm 
                        <input type="text" v-model="formExtraData.currentYear" class="border border-gray-400 w-12 text-center focus:ring-1 focus:ring-blue-400 focus:outline-none" placeholder="yyyy" />
                    </div>
                    <div class="text-right text-xs font-bold mr-16 mt-2 border-b border-dashed pb-6">Hiệu trưởng<br><br><br><br><input type="text" disabled value="PGS. TS. Cao Hào Thi" class="border border-gray-300 text-center text-xs w-40 bg-gray-50 font-medium" /></div>
                </div>
                <div class="mt-4 pt-4 font-times text-xs border-t border-gray-200">
                    <div class="mb-3">
                        <span class="font-bold block mb-1">Thêm các minh chứng (Các file hình)</span>
                        <div class="flex gap-2 items-center">
                            <div class="flex flex-col gap-2">
                                <input type="file" accept=".jpg,.png,.pdf" class="w-full text-xs text-gray-600 file:cursor-pointer file:mr-3 file:py-1.5 file:px-4 file:rounded-md file:border-0 file:font-bold file:bg-blue-100 file:text-blue-700 hover:file:bg-blue-200 transition-colors border border-gray-300 rounded p-1"
                                 @change="handleFileUpload" :disabled="uploadLoading" />
                                <span v-if="uploadLoading" class="text-blue-500 italic text-xs"><i class="pi pi-spin pi-spinner mr-1"></i>Đang xử lý file...</span>
                                <span v-if="newRequest.fileUrl" class="text-green-600 font-semibold text-xs"><i class="pi pi-check mr-1"></i>Đã tải file thành công</span>
                            </div>
                            <span class="text-gray-400 italic">(Hệ thống tự động lưu trữ liên kết minh chứng)</span>
                        </div>
                    </div>

                    <div class="mb-3">
                        <span class="font-bold">Phương thức nhận hồ sơ:</span>
                        <label class="ml-2 text-blue-600 font-semibold"><input type="radio" checked disabled /> Phòng CTSV</label>
                    </div>

                    <div class="mb-1"><span class="font-bold text-gray-700">Ghi chú các giấy tờ bổ sung còn thiếu</span></div>
                    <textarea v-model="formExtraData.studentNote" class="w-full p-2 border bg-gray-50 border-gray-300 rounded text-gray-400 italic" rows="3" placeholder="Thông báo phản hồi kết quả hoặc nhắc nhở bổ túc hồ sơ từ Phòng CTSV sẽ hiển thị tại đây khi cán bộ duyệt đơn..."></textarea>
                </div>

            </div>

            <template #footer>
                <div class="flex justify-end gap-2 mt-2 pt-2 border-t">
                    <Button label="Close" text severity="secondary" class="border px-3 py-1.5 rounded text-xs" @click="displaySubmitModal = false" :disabled="loading" />
                    <Button label="Lưu" class="bg-green-600 hover:bg-green-700 text-white border-none px-4 py-1.5 text-xs rounded shadow font-bold" @click="handleSaveRequest" :loading="loading" />
                </div>
            </template>
        </Dialog>
    </div>
</template>

<style scoped>
.custom-table :deep(th) {
    background-color: #f8f9fa !important;
    color: #333333 !important;
    font-weight: 700 !important;
    text-align: left !important;
    border: 1px solid #dee2e6 !important;
}
.custom-table :deep(td) {
    border: 1px solid #dee2e6 !important;
    padding: 8px !important;
}
.font-times {
    font-family: "Times New Roman", Times, serif !important;
}
.font-times input, 
.font-times textarea, 
.font-times select,
.font-times label {
    font-family: "Times New Roman", Times, serif !important;
}
</style>