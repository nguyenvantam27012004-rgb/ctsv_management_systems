<script setup>
import { onMounted, ref, computed,onUnmounted } from 'vue';
import { useToast } from 'primevue/usetoast';

const requests = ref([]);
const loading = ref(false);
const totalRecords = ref(0);
const rowsPerPage = ref(10);
const currentPage = ref(0);
const activeTab = ref('ALL');
const toast = useToast();

const displayProcessModal = ref(false);
const isEditingProcess = ref(false);
const selectedRequest = ref(null);
const selectedIds = ref([]);
const displayBatchModal = ref(false);
const batchStepAction = ref('PROCESSING');
const batchForm = ref({
    dueDate: null,
    signedBy: 'Hiệu Trưởng',
    adminNote: 'Đã phê duyệt hàng loạt'
});
const pendingCount = ref(0);
let pollingInterval = null;
const fetchPendingCount = async () => {
    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/admin/administrative-requests/pending-count', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        
        if (response.ok) {
            const data = await response.json();
            const newCount = data.count;
            if (pendingCount.value !== null && newCount > pendingCount.value) {
                const diff = newCount - pendingCount.value;
                toast.add({
                    severity: 'info',
                    summary: 'Thông báo mới',
                    detail: `Có ${diff} đơn đăng ký mới vừa được sinh viên gửi lên!`,
                    life: 5000
                });
                // Nạp lại danh sách đơn nếu admin đang ở trang danh sách
                if (typeof loadRequests === 'function') {
                    loadRequests(currentPage.value, rowsPerPage.value);
                }
            }
            
            pendingCount.value = newCount;
        }
    } catch (error) {
        console.error('Lỗi khi tải số lượng đơn mới:', error);
    }
};
onMounted(() => {
    fetchPendingCount();
    pollingInterval = setInterval(fetchPendingCount, 10000);
});

onUnmounted(() => {
    if (pollingInterval) clearInterval(pollingInterval);
});

const isAllSelected = computed(() => {
 const selectableRequests = requests.value.filter(r => {
        if (activeTab.value === 'PENDING') return r.status === 'PENDING';
        if (activeTab.value === 'PROCESSING') return r.status === 'PROCESSING';
        return r.status === 'PENDING' || r.status === 'PROCESSING';
    });
    return selectableRequests.length > 0 && selectedIds.value.length === selectableRequests.length;
});

const toggleSelectAll = (e) => {
    if (e.target.checked) {
        selectedIds.value = requests.value
            .filter(r => {
                if (activeTab.value === 'PENDING') return r.status === 'PENDING';
                if (activeTab.value === 'PROCESSING') return r.status === 'PROCESSING';
                return r.status === 'PENDING' || r.status === 'PROCESSING';
            })
            .map(r => r.id);
    } else {
        selectedIds.value = [];
    }
};

// Mở duyệt hàng loạt
const openBatchModal = (targetAction) => {
    if (selectedIds.value.length === 0) {
        toast.add({ severity: 'warn', summary: 'Thông báo', detail: 'Vui lòng chọn ít nhất 01 hồ sơ để xử lý hàng loạt!' });
        return;
    }
    batchStepAction.value = targetAction;
    if (targetAction === 'PROCESSING') {
        batchForm.value.adminNote = 'Đã tiếp nhận hồ sơ và hẹn ngày trả kết quả.';
    } else if (targetAction === 'APPROVED') {
        batchForm.value.adminNote = 'Đã phê duyệt và hoàn tất hồ sơ.';
    } else if (targetAction === 'REJECTED') {
        batchForm.value.adminNote = 'Hồ sơ chưa đạt yêu cầu, vui lòng kiểm tra lại.';
    }
    displayBatchModal.value = true;
};

// Hàm duyệt hàng loạt
const handleSaveBatchProcess = async () => {
    if (batchStepAction.value === 'PROCESSING' && !batchForm.value.dueDate) {
        toast.add({ severity: 'warn', summary: 'Cảnh báo', detail: 'Bắt buộc phải chọn Ngày hẹn trả kết quả khi phê duyệt hàng loạt!' });
        return;
    }

    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const formattedDueDate = (batchStepAction.value === 'PROCESSING' && batchForm.value.dueDate)
            ? new Date(batchForm.value.dueDate).toISOString()
            : null;
        const payload = {
            requestIds: selectedIds.value,
            status: batchStepAction.value,
            adminNote: batchForm.value.adminNote,
            dueDate: formattedDueDate,
            signedBy: batchStepAction.value === 'APPROVED' ? batchForm.value.signedBy : null
        };

        const response = await fetch('http://localhost:8080/admin/administrative-requests/batch-process', {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}` 
            },
            body: JSON.stringify(payload)
        });

        const result = await response.json();
        if (response.ok) {
            displayBatchModal.value = false;
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message || 'Đã xử lý hàng loạt thành công!',life: 3000  });
            selectedIds.value = []; 
            loadRequests(currentPage.value, rowsPerPage.value); 
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: result.message || 'Lỗi xử lý hàng loạt',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ',life: 3000  });
    } finally {
        loading.value = false;
    }
};

const statusFilters = ref([
    { label: 'Tất cả đơn', value: 'ALL' },
    { label: 'Chờ tiếp nhận', value: 'PENDING' },
    { label: 'Đang xử lý', value: 'PROCESSING' },
    { label: 'Đã phê duyệt', value: 'APPROVED' },
    { label: 'Đã từ chối', value: 'REJECTED' }
]);

const processForm = ref({
    status: 'PROCESSING',
    dueDate: null,
    adminNote: '',
    signedBy: 'Hiệu Trưởng'
});

const getStatusBadge = (status) => {
    switch (status) {
        case 'PENDING': return { label: 'Chờ tiếp nhận', class: 'bg-orange-100 text-orange-700' };
        case 'PROCESSING': return { label: 'Đang xử lý', class: 'bg-blue-100 text-blue-700' };
        case 'APPROVED': return { label: 'Đã duyệt ký', class: 'bg-green-100 text-green-700' };
        case 'REJECTED': return { label: 'Bị từ chối', class: 'bg-red-100 text-red-700' };
        default: return { label: status, class: 'bg-surface-100' };
    }
};
const loadRequests = async (page = 0, size = 10) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        let url = `http://localhost:8080/admin/administrative-requests?page=${page}&size=${size}`;
        if (activeTab.value !== 'ALL') {
            url = `http://localhost:8080/admin/administrative-requests/filter?status=${activeTab.value}&page=${page}&size=${size}`;
        }
        const response = await fetch(url, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const data = await response.json();
        requests.value = data.content || [];
        totalRecords.value = data.totalElements || 0;
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách hồ sơ hành chính',life: 3000  });
    } finally {
        loading.value = false;
    }
};
const switchTab = (statusValue) => {
    activeTab.value = statusValue;
    currentPage.value = 0;
    loadRequests(0, rowsPerPage.value);
};

const openProcessModal = (request, isUpdate) => {
    selectedRequest.value = request;
    isEditingProcess.value = isUpdate;
    
    processForm.value = {
        status: request.status === 'PENDING' ? 'PROCESSING' : request.status,
        dueDate: request.dueDate ? request.dueDate.slice(0, 16) : null,
        adminNote: request.adminNote || '',
        signedBy: request.signedBy || 'Trưởng phòng CTSV'
    };
    displayProcessModal.value = true;
};
const displayViewModal = ref(false);
const viewData = ref({
    fullName: '',
    studentCode: '',
    classCode: '',
    faculty: '',
    createdAt: '',
    typeCode: '',
    degreeType: 'Đại học',
    phoneStr: 'Chưa cập nhật',
    addressStr: 'Chưa cập nhật',
    pureReason: '---',
    birthDateStr: '---',
    genderStr: 'Nam',
    idCardStr: '---',
    idCardDateStr: '---',
    idCardPlaceStr: '---',
    tuitionFeeStr: '17.500.000',
    policyStr: 'Không miễn giảm',
    orphanStr: 'Không mồ côi',
    majorName: 'Công nghệ thông tin',
    academicYearStr: '2023-2027',
    currentSemesterStr: '1',
    schoolYearStr: '2025-2026',
    currentYearStr: '1'
});
const openViewModal = (request) => {
    selectedRequest.value = request;
    viewData.value.fullName = request.studentName;
    viewData.value.studentCode = request.studentCode;
    viewData.value.classCode = request.classCode;
    viewData.value.typeCode = request.typeCode;
    viewData.value.createdAt = request.createdAt ? new Date(request.createdAt).toLocaleDateString('vi-VN') : '---';
    const upperClass = request.classCode ? request.classCode.toUpperCase().trim() : '';
    let isCaoDang = upperClass.startsWith('C');
    viewData.value.degreeType = isCaoDang ? 'Cao đẳng' : 'Đại học';
    viewData.value.faculty = 'Công nghệ Thông tin';
    viewData.value.majorName = 'Công nghệ thông tin';
    if (upperClass.includes('VT')) { viewData.value.faculty = 'Điện tử - Viễn thông'; viewData.value.majorName = 'Công nghệ Kỹ thuật Điện tử - Viễn thông'; }
    else if (upperClass.includes('QT')) { viewData.value.faculty = 'Quản trị Kinh doanh'; viewData.value.majorName = 'Quản trị Kinh doanh'; }
    else if (upperClass.includes('KT')) { viewData.value.faculty = 'Kế toán'; viewData.value.majorName = 'Kế toán'; }
    else if (upperClass.includes('DS')) { viewData.value.faculty = 'Thiết kế Đồ họa'; viewData.value.majorName = 'Thiết kế Đồ họa'; }

    // Tính toán niên khóa thời gian thực dựa trên mã lớp
    let startYear = 2023; 
    const matchYear = upperClass.match(/[DC](\d{2})/);
    if (matchYear && matchYear[1]) { startYear = 2000 + parseInt(matchYear[1]); }
    const endYear = startYear + (isCaoDang ? 3 : 4);
    viewData.value.academicYearStr = `${startYear}-${endYear}`;

    const targetDate = request.createdAt ? new Date(request.createdAt) : new Date();
    const schoolYearStart = targetDate.getMonth() + 1 >= 2 && targetDate.getMonth() + 1 <= 8 ? targetDate.getFullYear() - 1 : targetDate.getFullYear();
    viewData.value.schoolYearStr = `${schoolYearStart}-${schoolYearStart + 1}`;
    
    let currentSemester = "1";
    if (targetDate.getMonth() + 1 >= 2 && targetDate.getMonth() + 1 <= 6) currentSemester = "2";
    else if (targetDate.getMonth() + 1 === 7 || targetDate.getMonth() + 1 === 8) currentSemester = "3";
    viewData.value.currentSemesterStr = currentSemester;

    let calcYear = schoolYearStart - startYear + 1;
    calcYear = calcYear < 1 ? 1 : calcYear;
    const maxYear = isCaoDang ? 3 : 4;
    viewData.value.currentYearStr = String(calcYear > maxYear ? maxYear : calcYear);

    // Bóc tách chuỗi gộp động " | " từ lý do của sinh viên
    const reasonRaw = request.reason || '';
    const parts = reasonRaw.split(' | ');

    viewData.value.birthDateStr = request.birthDate ? new Date(request.birthDate).toLocaleDateString('vi-VN') : '---';
    viewData.value.genderStr = request.gender === 'FEMALE' ? 'Nữ' : 'Nam';
    viewData.value.phoneStr = 'Chưa cập nhật';
    viewData.value.addressStr = 'Chưa cập nhật';
    viewData.value.pureReason = reasonRaw;

    if (parts.length > 1) {
        parts.forEach(p => {
            if (p.startsWith('SĐT:')) viewData.value.phoneStr = p.replace('SĐT:', '').trim();
            if (p.startsWith('Địa chỉ:')) viewData.value.addressStr = p.replace('Địa chỉ:', '').trim();
            if (p.startsWith('Ngày sinh:')) viewData.value.birthDateStr = p.replace('Ngày sinh:', '').trim();
            if (p.startsWith('Giới tính:')) viewData.value.genderStr = p.replace('Giới tính:', '').trim();
            if (p.startsWith('Lý do hoãn NVQS:')) viewData.value.pureReason = p.replace('Lý do hoãn NVQS:', '').trim();
            if (p.startsWith('Nội dung yêu cầu:')) viewData.value.pureReason = p.replace('Nội dung yêu cầu:', '').trim();
            if (p.startsWith('CCCD:')) viewData.value.idCardStr = p.replace('CCCD:', '').trim();
            if (p.startsWith('Ngày cấp:')) {
                const rawDate = p.replace('Ngày cấp:', '').trim();
                viewData.value.idCardDateStr = rawDate ? new Date(rawDate).toLocaleDateString('vi-VN') : '---';
            }
            if (p.startsWith('Nơi cấp:')) viewData.value.idCardPlaceStr = p.replace('Nơi cấp:', '').trim();
            if (p.startsWith('Ngành:')) viewData.value.majorName = p.replace('Ngành:', '').trim();
            if (p.startsWith('Học phí:')) viewData.value.tuitionFeeStr = p.replace('Học phí:', '').trim();
            if (p.startsWith('Diện:')) {
                const val = p.replace('Diện:', '').trim();
                viewData.value.policyStr = val === 'EXEMPTED' ? 'Miễn học phí' : val === 'REDUCED' ? 'Giảm học phí' : 'Không miễn giảm';
            }
            if (p.startsWith('Đối tượng:')) {
                viewData.value.orphanStr = p.replace('Đối tượng:', '').trim() === 'ORPHAN' ? 'Mồ côi' : 'Không mồ côi';
            }
        });
    } else {
        if (viewData.value.pureReason.includes(' - ')) {
            viewData.value.pureReason = viewData.value.pureReason.split(' - ').slice(1).join(' - ');
        }
    }
    
    displayViewModal.value = true;
};

const handleSaveProcess = async () => {
    const currentStatus = processForm.value.status;
    if (currentStatus === 'PROCESSING' && !processForm.value.dueDate) {
        toast.add({ 
            severity: 'warn', 
            summary: 'Cảnh báo', 
            detail: 'Bắt buộc phải thiết lập ngày hẹn trả kết quả khi tiếp nhận hoặc phê duyệt hồ sơ!' ,life: 3000 
        });
        return;
    }
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const payload = {
            ...processForm.value,
            dueDate: currentStatus === 'REJECTED' 
                ? null 
                : new Date(processForm.value.dueDate).toISOString()
        };
        const baseUrl = 'http://localhost:8080/admin/administrative-requests';
        const url = isEditingProcess.value 
            ? `${baseUrl}/update-process/${selectedRequest.value.id}`
            : `${baseUrl}/process/${selectedRequest.value.id}`;
        const response = await fetch(url, {
            method: 'PUT',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}` 
            },
            body: JSON.stringify(payload)
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            displayProcessModal.value = false;
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message, life: 3000 });
            loadRequests(currentPage.value, rowsPerPage.value);
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: result.message || 'Lỗi xử lý đơn',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ',life: 3000  });
    } finally {
        loading.value = false;
    }
};
const deleteRequest = async (id) => {
    if (!confirm("Xác nhận xóa hoặc ẩn hồ sơ hành chính này khỏi hệ thống?")) return;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/administrative-requests/delete/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message,life: 3000  });
            loadRequests(currentPage.value, rowsPerPage.value);
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể xóa hồ sơ',life: 3000  });
    }
};
const onPageChange = (event) => {
    currentPage.value = event.page;
    rowsPerPage.value = event.rows;
    loadRequests(event.page, event.rows);
};
const triggerPrintRequest = (request) => {
    // 1. Lấy chuỗi reason thô từ API response và bẻ mảng
    const reasonRaw = request.reason || '';
    const parts = reasonRaw.split(' | ');
    const signedByTitle = (request.signedBy || 'Hiệu trưởng').toUpperCase();

    // 2. Khởi tạo sẵn các biến động mặc định chứa thông tin bóc tách
    let phoneStr = 'Chưa cập nhật';
    let addressStr = 'Chưa cập nhật';
    let pureReason = '---';
    let birthDateStr = request.birthDate ? new Date(request.birthDate).toLocaleDateString('vi-VN') : '08/02/2004';
    let genderStr = request.gender === 'FEMALE' ? 'Nữ' : 'Nam';

    let academicYearStr = '2023-2027'; 
    let currentSemesterStr = '2';
    let schoolYearStr = '2025-2026';
    let currentYearStr = '3';
    
    let idCardStr = '---';
    let idCardDateStr = '---';
    let idCardPlaceStr = '---';
    let tuitionFeeStr = '17.500.000';
    let policyStr = 'Không miễn giảm';
    let orphanStr = 'Không mồ côi';
    
    const typeCodeStr = request.typeCode ? String(request.typeCode).toLowerCase() : '';

    // Định dạng Khoa chuyên ngành & Ngành học tự động theo lớp cứu cánh
    const upperClass = request.classCode ? request.classCode.toUpperCase() : '';
    let degreeTypeStr = 'Đại học'; // Mặc định cứu cánh
    if (upperClass.startsWith('D')) {
        degreeTypeStr = 'Đại học';
    } else if (upperClass.startsWith('C')) {
        degreeTypeStr = 'Cao đẳng';
    }
    let facultyName = 'Công nghệ Thông tin';
    let majorName = 'Công nghệ thông tin';
    
    if (upperClass.includes('VT')) { 
        facultyName = 'Điện tử - Viễn thông'; 
        majorName = 'Công nghệ Kỹ thuật Điện tử - Viễn thông'; 
    } else if (upperClass.includes('QT')) { 
        facultyName = 'Quản trị Kinh doanh'; 
        majorName = 'Quản trị Kinh doanh'; 
    } else if (upperClass.includes('KT')) { 
        facultyName = 'Kế toán'; 
        majorName = 'Kế toán'; 
    } else if (upperClass.includes('DS')) { 
        facultyName = 'Thiết kế Đồ họa'; 
        majorName = 'Thiết kế Đồ họa'; 
    }

    // =========================================================================
    // 🌟 BỘ LỌC BÓC TÁCH DỮ LIỆU ĐỘNG ĐÃ ĐỒNG BỘ THEO CẤU TRÚC FORM SINH VIÊN
    // =========================================================================
    if (parts.length > 1) {
        parts.forEach(p => {
            if (p.startsWith('SĐT:')) phoneStr = p.replace('SĐT:', '').trim();
            if (p.startsWith('Địa chỉ:')) addressStr = p.replace('Địa chỉ:', '').trim();
            if (p.startsWith('Ngày sinh:')) birthDateStr = p.replace('Ngày sinh:', '').trim();
            
            // 🌟 ĐOẠN ĐỔI MỚI: Bóc tách trực tiếp Khóa học, Học kỳ, Năm học thật
            if (p.startsWith('Khóa học:')) academicYearStr = p.replace('Khóa học:', '').trim();
            if (p.startsWith('Học kỳ:')) currentSemesterStr = p.replace('Học kỳ:', '').trim();
            if (p.startsWith('Năm học:')) schoolYearStr = p.replace('Năm học:', '').trim();
            
            if (p.startsWith('Lý do hoãn NVQS:')) pureReason = p.replace('Lý do hoãn NVQS:', '').trim();
            if (p.startsWith('Nội dung yêu cầu:')) pureReason = p.replace('Nội dung yêu cầu:', '').trim();
            
            // Dành cho mẫu Vay Vốn
            if (p.startsWith('CCCD:')) idCardStr = p.replace('CCCD:', '').trim();
            if (p.startsWith('Ngày cấp:')) {
                const rawDate = p.replace('Ngày cấp:', '').trim();
                idCardDateStr = rawDate ? new Date(rawDate).toLocaleDateString('vi-VN') : '---';
            }
            if (p.startsWith('Nơi cấp:')) idCardPlaceStr = p.replace('Nơi cấp:', '').trim();
            if (p.startsWith('Ngành:')) majorName = p.replace('Ngành:', '').trim();
            if (p.startsWith('Học phí:')) tuitionFeeStr = p.replace('Học phí:', '').trim();
            if (p.startsWith('Diện:')) {
                const val = p.replace('Diện:', '').trim();
                policyStr = val === 'EXEMPTED' ? 'Miễn học phí' : val === 'REDUCED' ? 'Giảm học phí' : 'Không miễn giảm';
            }
            if (p.startsWith('Đối tượng:')) {
                orphanStr = p.replace('Đối tượng:', '').trim() === 'ORPHAN' ? 'Mồ côi' : 'Không mồ côi';
            }
        });

        // 🌟 TỰ ĐỘNG TÍNH TOÁN SINH VIÊN NĂM THỨ MẤY DỰA VÀO NĂM HỌC VÀ KHÓA HỌC THẬT ĐÃ BÓC TÁCH
        try {
            const startYear = parseInt(academicYearStr.split('-')[0]); // Ví dụ: 2023
            const currentSchoolYearStart = parseInt(schoolYearStr.split('-')[0]); // Ví dụ: 2025
            let calcYear = currentSchoolYearStart - startYear + 1;
            if (calcYear >= 1 && calcYear <= 4) {
                currentYearStr = String(calcYear);
            }
        } catch (e) {
            currentYearStr = '3';
        }
    } else {
        pureReason = reasonRaw;
        if (pureReason.includes(' - ')) pureReason = pureReason.split(' - ').slice(1).join(' - ');
    }

    // Tự động tính toán ngày nhập học và tốt nghiệp động dựa theo Khóa học bóc tách được
    let startYearNum = 2023;
    try { startYearNum = parseInt(academicYearStr.split('-')[0]); } catch(e){}
    const admissionDateStr = `25/08/${startYearNum}`; 
    const graduationDateStr = `Tháng 06 Năm ${startYearNum + 4}`;

    const today = new Date();
    const currentDay = String(today.getDate()).padStart(2, '0');
    const currentMonth = String(today.getMonth() + 1).padStart(2, '0');
    const currentYear = today.getFullYear();

    let htmlContent = '';
    if (typeCodeStr.includes('nghĩa vụ quân sự')) {
        htmlContent = `
            <div class="print-container">
                <div class="text-center">
                    <div class="font-bold text-13">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</div>
                    <div class="font-bold text-11">Độc lập – Tự do – Hạnh phúc</div>
                    <div class="print-line"></div>
                </div>
                <div class="text-center" style="margin-top: 15px; margin-bottom: 15px;">
                    <h4 class="font-bold text-14 uppercase">ĐƠN XIN XÁC NHẬN TẠM HOÃN NGHĨA VỤ QUÂN SỰ</h4>
                </div>
                <div class="mb-3"><b>Kính gửi:</b> Ban Giám Hiệu Trường Đại học Công nghệ Sài Gòn</div>

                <table class="table-data">
                    <tr>
                        <td style="width: 50%;">Họ và tên: <span class="uppercase font-bold">${request.studentName || '---'}</span></td>
                        <td style="width: 50%;">Sinh ngày: ${birthDateStr} &nbsp;&nbsp;&nbsp; Giới tính: ${genderStr}</td>
                    </tr>
                    <tr>
                        <td>Số điện thoại: ${phoneStr}</td>
                        <td>Hiện đang học lớp: <span class="font-bold">${request.classCode || '---'}</span></td>
                    </tr>
                    <tr>
                        <td>Mã số sinh viên: <span class="font-bold">${request.studentCode || '---'}</span></td>
                        <td>Hệ đào tạo: ${degreeTypeStr}</td>
                    </tr>
                    <tr>
                        <td>Khóa học: ${academicYearStr}</td>
                        <td>Loại hình đào tạo: Chính quy</td>
                    </tr>
                    <tr>
                        <td colspan="2">Hộ khẩu thường trú: ${addressStr}</td>
                    </tr>
                    <tr>
                        <td colspan="2">Khoa: <span class="font-bold">${facultyName}</span></td>
                    </tr>
                </table>

                <div class="text-justify" style="margin-top: 15px; line-height: 1.8;">
                    Nay tôi làm đơn này gửi tới Ban Giám Hiệu Trường Đại học Công nghệ Sài Gòn xin xác nhận tôi hiện là sinh viên của Trường, năm học: ${schoolYearStr}.
                    <br><b>Lý do xác nhận:</b> <span class="font-bold">${pureReason}</span>.
                    <br>Rất mong được sự chấp thuận của Ban Giám Hiệu.
                </div>

                <table class="table-layout" style="margin-top: 15px;">
                    <tr>
                        <td style="width: 45%;"></td>
                        <td style="width: 55%; text-align: center;">
                            <div class="italic">Tp.Hồ Chí Minh, ngày ${currentDay} tháng ${currentMonth} năm ${currentYear}</div>
                            <div class="font-bold" style="margin-top: 5px;">Người làm đơn</div>
                            <div style="height: 50px;"></div>
                            <div class="italic font-normal">${request.studentName || '---'}</div>
                        </td>
                    </tr>
                </table>

                <div class="dash-line" style="margin: 10px 0;"></div>

                <div class="text-center font-bold text-13 uppercase" style="margin-bottom: 10px;">XÁC NHẬN CỦA TRƯỜNG ĐẠI HỌC CÔNG NGHỆ SÀI GÒN</div>
                <div style="margin-bottom: 5px;">Xác nhận sinh viên: <span class="font-bold uppercase">${request.studentName || '---'}</span></div>
                
                <table class="table-layout" style="margin-top: 5px;">
                    <tr>
                        <td style="width: 28%;">Sinh viên năm thứ: <span class="border-box">${currentYearStr}</span></td>
                        <td style="width: 17%;">Học kỳ: <span class="border-box">${currentSemesterStr}</span></td>
                        <td style="width: 28%;">Năm học: <span class="border-box" style="min-width:70px;">${schoolYearStr}</span></td>
                        <td style="width: 27%;">Khóa học: <span class="border-box" style="min-width:70px;">${academicYearStr}</span></td>
                    </tr>
                </table>
                
                <table class="table-layout" style="margin-top: 5px;">
                    <tr>
                        <td style="width: 35%;">MSSV: <span class="border-box" style="min-width:100px;">${request.studentCode || '---'}</span></td>
                        <td style="width: 65%;">Khoa: <span class="border-box" style="min-width:200px;">${facultyName}</span></td>
                    </tr>
                    <tr>
                        <td colspan="2" style="padding-top: 5px;">Hệ đào tạo: <span class="border-box" style="min-width:80px;">Chính quy</span> của Trường Đại học Công nghệ Sài Gòn.</td>
                    </tr>
                </table>

                <table class="table-layout" style="margin-top: 15px;">
                    <tr>
                        <td style="width: 45%;"></td>
                        <td style="width: 55%; text-align: center; vertical-align: top;">
                            <div class="italic">Tp.Hồ Chí Minh, ngày ..... tháng ..... năm 2026</div>
                            <!-- 🌟 Đã sửa: Tự động đổi theo signedByTitle (HIỆU TRƯỞNG hoặc PHÓ HIỆU TRƯỞNG) -->
                            <div class="font-bold uppercase" style="margin-top: 5px;">${signedByTitle}</div>
                            <div class="text-11 italic font-normal">(Hoặc người thừa lệnh ký duyệt)</div>
                            <div style="height: 55px;"></div>
                            <div class="font-bold">PGS. TS. Cao Hào Thi</div>
                        </td>
                    </tr>
                </table>
            </div>
        `;
    }
    else if (typeCodeStr.includes('vay vốn')) {
        htmlContent = `
            <div class="print-container">
                <div class="text-center" style="margin-bottom: 25px;">
                    <div class="font-bold text-16 uppercase" style="margin: 0; letter-spacing: 0.5px;">GIẤY XÁC NHẬN VAY VỐN TÍN DỤNG SINH VIÊN</div>
                </div>

                <table class="table-data" style="line-height: 1.8;">
                    <tr>
                        <td style="width: 55%;">Họ và tên: <span class="uppercase font-bold">${request.studentName || '---'}</span></td>
                        <td style="width: 45%;">Sinh ngày: ${birthDateStr} &nbsp;&nbsp;&nbsp; Giới tính: ${genderStr}</td>
                    </tr>
                    <tr>
                        <td colspan="2">CMND/CCCD số: <span class="font-bold">${idCardStr}</span> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Ngày cấp: ${idCardDateStr} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Nơi cấp: ${idCardPlaceStr}</td>
                    </tr>
                    <tr>
                        <td colspan="2">Mã trường theo học: <b>DSG</b> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Tên trường: Trường Đại học Công nghệ Sài Gòn</td>
                    </tr>
                    <tr>
                        <td colspan="2">Ngành học: <span class="font-bold">${majorName}</span></td>
                    </tr>
                    <tr>
                        <td>Hệ đào tạo: ${degreeTypeStr}</td>
                        <td>Khóa: ${academicYearStr}</td>
                    </tr>
                    <tr>
                        <td>Loại hình đào tạo: Chính quy</td>
                        <td>Lớp: <span class="font-bold">${request.classCode || '---'}</span></td>
                    </tr>
                    <tr>
                        <td>Mã SV: <span class="font-bold">${request.studentCode || '---'}</span></td>
                        <td>Khoa: <span class="font-bold">${facultyName}</span></td>
                    </tr>
                    <tr>
                        <td colspan="2">Ngày nhập học: ${admissionDateStr} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Thời gian ra trường dự kiến: ${graduationDateStr}</td>
                    </tr>
                    <tr>
                        <td colspan="2">(Thời gian học tại trường: 46 tháng)</td>
                    </tr>
                    <tr>
                        <td colspan="2">- Số tiền học phí học kỳ: <span class="font-bold text-red" style="font-size:14px;">${tuitionFeeStr}đ</span> / học kỳ.</td>
                    </tr>
                    <tr>
                        <td colspan="2">- Diện chính sách: ${policyStr} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Đối tượng: ${orphanStr}</td>
                    </tr>
                </table>

                <div class="text-justify" style="margin-top: 15px; font-size: 13px; line-height: 1.8;">
                    - Trong thời gian theo học tại trường, anh (chị) <b>${request.studentName || '---'}</b> không bị xử phạt hành chính trở lên về các hành vi: cờ bạc, nghiện hút, trộm cắp, buôn lậu.
                    <br>- Số tài khoản của nhà trường: 8770199, tại ngân hàng Á Châu (ACB).
                </div>

                <table class="table-layout" style="margin-top: 20px;">
                    <tr>
                        <td style="width: 45%; text-align: center; vertical-align: top;">
                            <div style="height: 20px;"></div> <div class="font-bold">KÝ NHẬN CỦA SINH VIÊN</div>
                            <div class="text-11 italic font-normal">(ký và ghi rõ họ tên)</div>
                            <div style="height: 65px;"></div>
                            <div class="font-bold">${request.studentName || '---'}</div>
                        </td>
                        <td style="width: 55%; text-align: center; vertical-align: top;">
                            <div class="italic">Tp.Hồ Chí Minh, ngày ..... tháng ..... năm 2026</div>
                            <div class="font-bold uppercase" style="margin-top: 5px;">${signedByTitle}</div>
                            <div class="text-11 italic font-normal">(Hoặc người thừa lệnh ký duyệt)</div>
                            <div style="height: 55px;"></div>
                            <div class="font-bold">PGS. TS. Cao Hào Thi</div>
                        </td>
                    </tr>
                </table>
            </div>
        `;
    }
    else {
        htmlContent = `
            <div class="print-container">
                <div class="text-center">
                    <div class="font-bold text-13">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</div>
                    <div class="font-bold text-11">Độc lập – Tự do – Hạnh phúc</div>
                    <div class="print-line"></div>
                </div>
                <div class="text-center" style="margin-top: 15px; margin-bottom: 20px;">
                    <h4 class="font-bold text-15 uppercase">ĐƠN XIN XÁC NHẬN SINH VIÊN</h4>
                </div>
                <div class="mb-3"><b>Kính gửi:</b> Phòng Công tác Sinh viên Trường ĐH Công nghệ Sài Gòn</div>

                <table class="table-data">
                    <tr>
                        <td style="width: 55%;">Tôi tên: <span class="uppercase font-bold">${request.studentName || '---'}</span></td>
                        <td style="width: 45%;">Sinh ngày: ${birthDateStr} &nbsp;&nbsp;&nbsp; Giới tính: ${genderStr}</td>
                    </tr>
                    <tr>
                        <td colspan="2">
                            Học lớp: <span class="font-bold">${request.classCode || '---'}</span> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                            Khoa: <span class="font-bold">${facultyName}</span> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                            MSSV: <span class="font-bold">${request.studentCode || '---'}</span>
                        </td>
                    </tr>
                    <tr>
                        <td colspan="2">Hộ khẩu thường trú: ${addressStr}</td>
                    </tr>
                    <tr>
                        <td>Hệ đào tạo: ${degreeTypeStr}</td>
                        <td>Loại hình đào tạo: Chính quy của Trường Đại học Công nghệ Sài Gòn.</td>
                    </tr>
                    <tr>
                        <td colspan="2">Số điện thoại liên lạc: ${phoneStr}</td>
                    </tr>
                </table>

                <div class="text-justify" style="margin-top: 20px; line-height: 1.8;">
                    Nay tôi làm đơn này xin nhà trường cấp giấy chứng nhận tôi là Sinh viên đang theo học tại trường để bổ túc hồ sơ xin: 
                    <b>${pureReason}</b>
                    <br><br>Trân trọng kính chào.
                </div>

                <table class="table-layout" style="margin-top: 20px; border-top: 1px dashed #ccc;">
                    <tr>
                        <td style="width: 45%; text-align: center; padding-top: 15px; vertical-align: top;">
                            <div class="font-normal">Hiện là sinh viên năm thứ <span class="font-bold">${currentYearStr}</span> Học kỳ: <span class="font-bold">${currentSemesterStr}</span></div>
                            <div class="font-normal">Năm học: <span class="font-bold">${schoolYearStr}</span> Khóa học: <span class="font-bold">${academicYearStr}</span></div>
                        </td>
                        <td style="width: 55%; text-align: center; vertical-align: top;">
                            <div class="italic">Tp.Hồ Chí Minh, ngày ..... tháng ..... năm 2026</div>
                            <div class="font-bold uppercase" style="margin-top: 5px;">${signedByTitle}</div>
                            <div class="text-11 italic font-normal">(Hoặc người thừa lệnh ký duyệt)</div>
                            <div style="height: 55px;"></div>
                            <div class="font-bold">PGS. TS. Cao Hào Thi</div>
                        </td>
                    </tr>
                </table>
            </div>
        `;
    }

    const printArea = document.createElement('div');
    printArea.id = 'dynamic-print-section';
    printArea.innerHTML = htmlContent;

    const styleTrack = document.createElement('style');
    styleTrack.innerHTML = `
        @media screen { 
            #dynamic-print-section { display: none !important; } 
        }
        @media print {
            /* 1. Ẩn tất cả các khối giao diện chính của Admin */
            body > :not(#dynamic-print-section) { 
                display: none !important; 
            }
            #dynamic-print-section {
                display: block !important;
                position: absolute; left: 0; top: 0; width: 100%;
                font-family: "Times New Roman", Times, serif !important; color: #000 !important; background: #fff !important;
                padding: 10px 30px !important; box-sizing: border-box; font-size: 13.5px !important; line-height: 1.5 !important;
            }
            #dynamic-print-section table { display: table !important; width: 100% !important; border-collapse: collapse !important; }
            #dynamic-print-section tr { display: table-row !important; }
            #dynamic-print-section td { display: table-cell !important; vertical-align: middle !important; padding: 5px 0 !important; }
            
            .text-center { text-align: center !important; }
            .text-right { text-align: right !important; }
            .text-justify { text-align: justify !important; }
            .font-bold { font-weight: bold !important; }
            .uppercase { text-transform: uppercase !important; }
            .italic { font-style: italic !important; }
            .text-red { color: #b91c1c !important; }
            .print-line { width: 130px; margin: 4px auto 0 auto; border-top: 1px solid #000; }
            .dash-line { border-top: 1px dashed #888; margin: 15px 0; }
            
            .border-box { display: inline-block !important; border: none !important; padding: 1px 8px !important; text-align: center !important; margin: 0 4px !important; font-weight: bold !important; background: #fff !important; }
            
            .text-11 { font-size: 11px !important; }
            .text-13 { font-size: 13px !important; }
            .text-14 { font-size: 14px !important; }
            .text-15 { font-size: 15px !important; }
            .text-16 { font-size: 16px !important; }
            #dynamic-print-section {
                display: block !important;
                position: absolute; left: 0; top: 0; width: 100%;
                font-family: "Times New Roman", Times, serif !important; color: #000 !important; background: #fff !important;
                padding: 10px 30px !important; box-sizing: border-box; font-size: 13px !important; line-height: 1.4 !important; /* Giảm nhẹ line-height */
            }
            #dynamic-print-section table { 
                display: table !important; 
                width: 100% !important; 
                border-collapse: collapse !important; 
                page-break-inside: avoid !important; /* Không cho phép ngắt bảng làm đôi sang trang mới */
            }
            #dynamic-print-section tr { display: table-row !important; page-break-inside: avoid !important; }
            #dynamic-print-section td { display: table-cell !important; vertical-align: middle !important; padding: 3px 0 !important; } /* Giảm padding ô */
            
            .dash-line { border-top: 1px dashed #888; margin: 10px 0; }
        }
    `;

    document.body.appendChild(printArea);
    document.body.appendChild(styleTrack);

    setTimeout(() => {
        window.print();
        document.body.removeChild(printArea);
        document.body.removeChild(styleTrack);
    }, 50);
};
onMounted(() => loadRequests());
</script>

<template>
    <div class="card p-4">
        <div class="flex flex-col md:flex-row justify-between items-center mb-6 border-b pb-4">
            <h2 class="text-xl font-bold text-surface-900 mb-4 md:mb-0">Xét Duyệt Thủ Tục Hành Chính</h2>
            <div class="flex flex-wrap gap-2">
                <div v-for="tab in statusFilters" :key="tab.value" class="relative inline-flex">
                    <Button :severity="activeTab === tab.value ? 'info' : 'secondary'" 
                            :outlined="activeTab !== tab.value" 
                            :label="tab.label" 
                            size="small"
                            @click="switchTab(tab.value)" />
                    <span v-if="tab.value === 'PENDING' && pendingCount > 0" 
                        class="absolute -top-2 -right-1 bg-red-500 text-white text-[10px] font-bold rounded-full h-5 w-5 flex items-center justify-center animate-pulse border-2 border-white shadow-sm pointer-events-none">
                        {{ pendingCount }}
                    </span>
                </div>
            </div>  
        </div>
        <div v-if="selectedIds.length > 0" class="bg-blue-50 border border-blue-200 p-3 rounded-lg mb-4 flex items-center justify-between shadow-sm">
            <div class="text-sm font-semibold text-blue-900 flex items-center gap-2">
                <i class="pi pi-check-square text-blue-600 text-lg"></i>
                <span>Đã chọn <b class="text-blue-700 font-bold">{{ selectedIds.length }}</b> hồ sơ</span>
            </div>
            <div class="flex gap-2">
                <!-- NÚT BƯỚC 1: Hiện khi ở Tab "Tất cả" hoặc Tab "Chờ tiếp nhận" -->
                <Button v-if="activeTab === 'PENDING' || activeTab === 'ALL'" 
                        label="Tiếp nhận & Hẹn ngày trả" 
                        icon="pi pi-calendar-plus" 
                        severity="info" 
                        size="small" 
                        @click="openBatchModal('PROCESSING')" />

                <!-- NÚT BƯỚC 2: Hiện khi ở Tab "Đang xử lý" hoặc Tab "Tất cả" -->
                <Button v-if="activeTab === 'PROCESSING' || activeTab === 'ALL'" 
                        label="Phê duyệt ký duyệt" 
                        icon="pi pi-check-circle" 
                        severity="success" 
                        size="small" 
                        @click="openBatchModal('APPROVED')" />

                <Button v-if="activeTab === 'PROCESSING' || activeTab === 'ALL'" 
                        label="Từ chối hàng loạt" 
                        icon="pi pi-times-circle" 
                        severity="danger" 
                        size="small" 
                        @click="openBatchModal('REJECTED')" />
            </div>
        </div>

        <DataTable :value="requests" lazy paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" responsiveLayout="scroll" class="p-datatable-sm">
            <Column class="w-[50px] text-center">
                <template #header>
                    <input type="checkbox" @change="toggleSelectAll" :checked="isAllSelected" title="Chọn tất cả" />
                </template>
                <template #body="s">
                    <!-- Tích chọn linh hoạt theo từng trạng thái -->
                    <input type="checkbox" 
                        v-if="(activeTab === 'PENDING' && s.data.status === 'PENDING') || 
                                (activeTab === 'PROCESSING' && s.data.status === 'PROCESSING') || 
                                (activeTab === 'ALL' && (s.data.status === 'PENDING' || s.data.status === 'PROCESSING'))" 
                        :value="s.data.id" 
                        v-model="selectedIds" />
                </template>
            </Column>
            <Column header="Thông tin Sinh viên" style="min-width: 14rem">
                <template #body="s">
                    <div class="font-bold text-surface-900 dark:text-surface-0">{{ s.data.studentName }}</div>
                    <div class="text-xs text-surface-500 mt-0.5">
                        MSSV: <b>{{ s.data.studentCode }}</b> | Lớp: {{ s.data.classCode }}
                    </div>
                </template>
            </Column>
            <Column header="Loại biểu mẫu" style="min-width: 12rem">
                <template #body="s">
                    <span class="text-xs font-semibold bg-blue-50 text-blue-700 px-2 py-1 rounded">
                        {{ s.data.typeCode }}
                    </span>
                </template>
            </Column>
            <Column field="title" header="Tiêu đề yêu cầu"></Column>
            <Column header="Trạng thái" class="text-center">
                <template #body="s">
                    <span :class="['px-2 py-1 rounded text-[10px] font-bold uppercase', getStatusBadge(s.data.status).class]">
                        {{ getStatusBadge(s.data.status).label }}
                    </span>
                </template>
            </Column>
            <Column header="Hạn trả kết quả">
                <template #body="s">
                    <div v-if="s.data.dueDate" class="text-xs">
                        <i class="pi pi-calendar text-green-600 mr-1"></i>{{ new Date(s.data.dueDate).toLocaleString('vi-VN') }}
                    </div>
                    <span v-else class="text-xs text-surface-400 italic">Chưa xác định</span>
                </template>
            </Column>
            <Column header="Thao tác" class="text-center w-[130px]">
                <template #body="s">
                    <div class="flex gap-2 justify-center">
                        <Button icon="pi pi-eye" severity="success" size="small" outlined @click="openViewModal(s.data)" title="Xem chi tiết văn bản đơn" />
                        <Button v-if="s.data.status === 'APPROVED'" icon="pi pi-print" severity="help" size="small" outlined 
                        @click="triggerPrintRequest(s.data)" title="In văn bản đơn này" />
                        <Button v-if="s.data.status === 'PENDING'" icon="pi pi-shield" severity="primary" size="small" outlined @click="openProcessModal(s.data, false)" title="Thụ lý xử lý" />
                        <Button v-else icon="pi pi-pencil" severity="secondary" size="small" outlined @click="openProcessModal(s.data, true)" title="Cập nhật chỉnh sửa" />
                        <Button icon="pi pi-trash" severity="danger" size="small" outlined @click="deleteRequest(s.data.id)" />
                    </div>
                </template>
            </Column>
        </DataTable>
        <Dialog v-model:visible="displayProcessModal" :header="isEditingProcess ? 'Cập nhật tiến độ hồ sơ hành chính' : 'Tiếp nhận xử lý đơn trực tuyến'" modal class="w-full sm:w-[85vw] md:w-[60vw] lg:w-[40vw]">
            <div class="flex flex-col gap-4 mt-2 text-left">
                <div class="p-3 bg-surface-50 border rounded text-sm">
                    <div class="mb-1"><b>Lý do sinh viên:</b> {{ selectedRequest?.reason }}</div>
                    <div v-if="selectedRequest?.fileUrl || selectedRequest?.file_url" class="mt-2">
                        <i class="pi pi-paperclip mr-1 text-blue-500"></i>
                        <a :href="selectedRequest.fileUrl || selectedRequest.file_url" target="_blank" class="text-blue-600 font-medium hover:underline">Xem file đính kèm minh chứng</a>
                    </div>
                </div>
                <div class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Quyết định trạng thái hồ sơ <span class="text-red-500">*</span></label>
                    <select v-model="processForm.status" class="w-full p-2 border border-surface rounded bg-transparent">
                        <option value="PROCESSING">Tiếp nhận & xử lý</option>
                        <option value="APPROVED">Phê duyệt kết quả</option>
                        <option value="REJECTED">Từ chối (Yêu cầu làm lại)</option>
                    </select>
                </div>
                <div class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Ngày & giờ hẹn trả kết quả trực tuyến <span class="text-red-500">*</span></label>
                    <input type="datetime-local" v-model="processForm.dueDate" class="w-full p-2 border border-surface rounded bg-transparent" />
                </div>
                <div v-if="processForm.status === 'APPROVED'" class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Cấp thẩm quyền ký duyệt</label>
                    <select v-model="processForm.signedBy" class="w-full p-2 border border-surface rounded bg-transparent">
                        <option value="Hiệu trưởng">Hiệu trưởng</option>
                        <option value="Phó Hiệu trưởng">Phó Hiệu trưởng</option>
                    </select>
                </div>
                <div class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Ý kiến phản hồi / Phản hồi lý do (Nếu từ chối)</label>
                    <Textarea v-model="processForm.adminNote" rows="3" placeholder="Nhập hướng dẫn nhận giấy hoặc lý do chi tiết từ chối đơn..." class="w-full p-2 border border-surface rounded" />
                </div>
            </div>
            <template #footer>
                <div class="flex justify-end gap-2 mt-4 pt-2 border-t">
                    <Button label="Hủy bỏ" icon="pi pi-times" text severity="secondary" @click="displayProcessModal = false" :disabled="loading" />
                    <Button label="Lưu quyết định" icon="pi pi-check" class="bg-blue-600 text-white border-none" @click="handleSaveProcess" :loading="loading" />
                </div>
            </template>
        </Dialog>
        <Dialog v-model:visible="displayViewModal" header="Chi tiết nội dung văn bản đơn trực tuyến gửi từ Sinh viên" modal class="w-full sm:w-[95vw] md:w-[80vw] lg:w-[60vw]" appendTo="body">
            <div class="border border-gray-300 p-8 bg-white mx-auto text-gray-900 shadow-sm max-w-[800px] text-left" style="font-family: 'Times New Roman', Times, serif; font-size: 14px; line-height: 1.6;">
                
                <div class="text-center mb-4">
                    <h5 class="font-bold uppercase tracking-wider text-[13px] mb-0.5">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                    <div class="font-bold text-[11px]">Độc lập – Tự do – Hạnh phúc</div>
                    <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
                </div>

                <div v-if="viewData.typeCode.toLowerCase().includes('nghĩa vụ quân sự')">
                    <div class="text-center mb-6">
                        <h4 class="font-bold text-base uppercase">ĐƠN XIN XÁC NHẬN TẠM HOẠN NGHĨA VỤ QUÂN SỰ</h4>
                    </div>
                    <div class="mb-4"><b>Kính gửi:</b> Ban Giám Hiệu Trường Đại học Công nghệ Sài Gòn</div>

                    <table class="w-full border-collapse mb-4">
                        <tr class="h-8"><td class="w-1/2">Họ và tên: <span class="uppercase font-bold">{{ viewData.fullName }}</span></td><td class="w-1/2">Sinh ngày: {{ viewData.birthDateStr }} &nbsp;&nbsp;&nbsp; Giới tính: {{ viewData.genderStr }}</td></tr>
                        <tr class="h-8"><td>Số điện thoại: {{ viewData.phoneStr }}</td><td>Hiện đang học lớp: <span class="font-bold">{{ viewData.classCode }}</span></td></tr>
                        <tr class="h-8"><td>Mã số sinh viên: <span class="font-bold">{{ viewData.studentCode }}</span></td><td>Hệ đào tạo: {{ viewData.degreeType }}</td></tr>
                        <tr class="h-8"><td>Khóa học: {{ viewData.academicYearStr }}</td><td>Loại hình đào tạo: Chính quy</td></tr>
                        <tr class="h-8"><td colspan="2">Hộ khẩu thường trú: {{ viewData.addressStr }}</td></tr>
                        <tr class="h-8"><td colspan="2">Khoa: <span class="font-bold">{{ viewData.faculty }}</span></td></tr>
                    </table>

                    <div class="text-justify mb-6">
                        Nay tôi làm đơn này gửi tới Ban Giám Hiệu Trường Đại học Công nghệ Sài Gòn xin xác nhận tôi hiện là sinh viên của Trường, năm học: {{ viewData.schoolYearStr }}.
                        <br><b>Lý do xác nhận:</b> <span class="font-bold text-blue-800">{{ viewData.pureReason }}</span>.
                        <br>Rất mong được sự chấp thuận của Ban Giám Hiệu.
                    </div>
                </div>

                <div v-else-if="viewData.typeCode.toLowerCase().includes('vay vốn')">
                    <div class="text-center mb-6">
                        <h4 class="font-bold text-base uppercase">GIẤY XÁC NHẬN VAY VỐN TÍN DỤNG SINH VIÊN</h4>
                    </div>
                    <table class="w-full border-collapse mb-4">
                        <tr class="h-8"><td class="w-1/2">Họ và tên: <span class="uppercase font-bold">{{ viewData.fullName }}</span></td><td class="w-1/2">Sinh ngày: {{ viewData.birthDateStr }} &nbsp;&nbsp;&nbsp; Giới tính: {{ viewData.genderStr }}</td></tr>
                        <tr class="h-8"><td colspan="2">CMND/CCCD số: <span class="font-bold">{{ viewData.idCardStr }}</span> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Ngày cấp: {{ viewData.idCardDateStr }} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Nơi cấp: {{ viewData.idCardPlaceStr }}</td></tr>
                        <tr class="h-8"><td colspan="2">Mã trường theo học: <b>DSG</b> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Tên trường: Trường Đại học Công nghệ Sài Gòn</td></tr>
                        <tr class="h-8"><td colspan="2">Ngành học: <span class="font-bold">{{ viewData.majorName }}</span></td></tr>
                        <tr class="h-8"><td>Hệ đào tạo: {{ viewData.degreeType }}</td><td>Khóa: {{ viewData.academicYearStr }}</td></tr>
                        <tr class="h-8"><td>Loại hình đào tạo: Chính quy</td><td>Lớp: <span class="font-bold">{{ viewData.classCode }}</span></td></tr>
                        <tr class="h-8"><td>Mã SV: <span class="font-bold">{{ viewData.studentCode }}</span></td><td>Khoa: <span class="font-bold">{{ viewData.faculty }}</span></td></tr>
                        <tr class="h-8"><td colspan="2">Ngày nhập học: 25/08/{{ viewData.academicYearStr.split('-')[0] }} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Thời gian ra trường dự kiến: Tháng 06 Năm {{ viewData.academicYearStr.split('-')[1] }}</td></tr>
                        <tr class="h-8"><td colspan="2">- Số tiền học phí học kỳ: <span class="font-bold text-red-600">{{ viewData.tuitionFeeStr }}đ</span> / học kỳ.</td></tr>
                        <tr class="h-8"><td colspan="2">- Diện chính sách: {{ viewData.policyStr }} &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; Đối tượng: {{ viewData.orphanStr }}</td></tr>
                    </table>

                    <div class="text-justify mb-6">
                        - Trong thời gian theo học tại trường, anh (chị) <b>{{ viewData.fullName }}</b> không bị xử phạt hành chính trở lên về các hành vi: cờ bạc, nghiện hút, trộm cắp, buôn lậu.
                    </div>
                </div>

                <div v-else>
                    <div class="text-center mb-6">
                        <h4 class="font-bold text-base uppercase">ĐƠN XIN XÁC NHẬN SINH VIÊN</h4>
                    </div>
                    <div class="mb-4"><b>Kính gửi:</b> Phòng Công tác Sinh viên Trường ĐH Công nghệ Sài Gòn</div>

                    <table class="w-full border-collapse mb-4">
                        <tr class="h-8"><td class="w-1/2">Tôi tên: <span class="uppercase font-bold">{{ viewData.fullName }}</span></td><td class="w-1/2">Sinh ngày: {{ viewData.birthDateStr }} &nbsp;&nbsp;&nbsp; Giới tính: {{ viewData.genderStr }}</td></tr>
                        <tr class="h-8"><td>Mã số sinh viên: <span class="font-bold">{{ viewData.studentCode }}</span></td><td>Học lớp: <span class="font-bold">{{ viewData.classCode }}</span></td></tr>
                        <tr class="h-8"><td>Bậc đào tạo: {{ viewData.degreeType }}</td><td>Hệ đào tạo: Chính quy</td></tr>
                        <tr class="h-8"><td>Số điện thoại liên lạc: {{ viewData.phoneStr }}</td><td>Khoa: <span class="font-bold">{{ viewData.faculty }}</span></td></tr>
                        <tr class="h-8"><td colspan="2">Hộ khẩu thường trú: {{ viewData.addressStr }}</td></tr>
                    </table>

                    <div class="text-justify mb-6">
                        Nay tôi làm đơn này xin nhà trường cấp giấy chứng nhận tôi là Sinh viên đang theo học tại trường để bổ túc hồ sơ xin: 
                        <b class="text-blue-800 font-semibold">{{ viewData.pureReason }}</b>
                    </div>
                </div>

                <table class="w-full text-sm mt-6">
                    <tr>
                        <td style="width: 45%; text-align: center; vertical-align: top;">
                            <div v-if="!viewData.typeCode.toLowerCase().includes('vay vốn')" class="pt-6">
                                <div class="text-gray-500 font-normal">Hiện là sinh viên năm thứ: <b>{{ viewData.currentYearStr }}</b></div>
                                <div class="text-gray-500 font-normal">Học kỳ: <b>{{ viewData.currentSemesterStr }}</b> | Năm học: <b>{{ viewData.schoolYearStr }}</b></div>
                            </div>
                            <div v-else>
                                <div class="font-bold uppercase tracking-wide text-gray-700">KÝ NHẬN CỦA SINH VIÊN</div>
                                <div class="text-[11px] italic text-gray-500 font-normal">(ký, ghi rõ họ tên trên hệ thống)</div>
                                <div class="h-12"></div>
                                <div class="italic text-gray-600 font-medium">{{ viewData.fullName }}</div>
                            </div>
                        </td>
                        <td style="width: 55%; text-align: center; vertical-align: top;">
                            <div class="italic text-gray-700">Tp.Hồ Chí Minh, ngày {{ viewData.createdAt.split('/')[0] }} tháng {{ viewData.createdAt.split('/')[1] }} năm {{ viewData.createdAt.split('/')[2] }}</div>
                           <div class="font-bold uppercase mt-1 text-gray-900">
                                {{ viewData.typeCode.toLowerCase().includes('vay vốn') ? 'THỪA LỆNH HIỆU TRƯỞNG' : (selectedRequest?.signedBy ? selectedRequest.signedBy.toUpperCase() : 'HIỆU TRƯỞNG') }}
                            </div>
                            <div v-if="viewData.typeCode.toLowerCase().includes('vay vốn')" class="font-bold text-xs uppercase text-gray-700">
                                [ {{ selectedRequest?.signedBy || 'HIỆU TRƯỞNG' }} ]
                            </div>
                            <div class="text-[11px] italic text-gray-500 font-normal" v-if="!viewData.typeCode.toLowerCase().includes('vay vốn')">
                                (Hoặc người thừa lệnh ký duyệt văn bản)
                            </div>
                            <div class="h-12"></div>
                            <div class="font-bold text-gray-900">PGS. TS. Cao Hào Thi</div>
                        </td>
                    </tr>
                </table>

                <div v-if="selectedRequest?.adminNote || selectedRequest?.dueDate" class="border-t border-gray-300 pt-3 mt-6 bg-yellow-50 p-4 rounded border border-dashed border-yellow-400">
                    <div class="font-bold text-yellow-800 mb-1 text-xs"><i class="pi pi-info-circle mr-1"></i>Thông tin tiến độ xử lý nội bộ của văn phòng:</div>
                    <div class="text-xs text-gray-700"><b>Hạn hẹn trả kết quả chính thức:</b> {{ selectedRequest.dueDate ? new Date(selectedRequest.dueDate).toLocaleString('vi-VN') : 'Chưa thiết lập' }}</div>
                    <div v-if="selectedRequest?.adminNote" class="text-xs text-gray-700 mt-1"><b>Ý kiến phản hồi từ cán bộ CTSV:</b> <span class="text-red-600 font-semibold">{{ selectedRequest.adminNote }}</span></div>
                </div>
            </div>
            <template #footer>
                <div class="flex justify-end gap-2 pt-2 border-t">
                    <Button v-if="selectedRequest?.status === 'PENDING'" label="Tiếp nhận thụ lý đơn này" icon="pi pi-shield" class="bg-blue-600 text-white border-none text-xs px-3 py-1.5" @click="displayViewModal = false; openProcessModal(selectedRequest, false)" />
                    <Button label="Đóng cửa sổ" icon="pi pi-times" severity="secondary" outlined class="text-xs px-3 py-1.5" @click="displayViewModal = false" />
                </div>
            </template>
        </Dialog>
        <!-- 🌟 DIALOG XỬ LÝ THEO BƯỚC -->
        <Dialog v-model:visible="displayBatchModal" 
                :header="batchStepAction === 'PROCESSING' ? 'Tiếp nhận & Hẹn ngày trả kết quả hàng loạt' : (batchStepAction === 'APPROVED' ? 'Phê duyệt & Ký duyệt hàng loạt' : 'Từ chối hàng loạt')" 
                modal class="w-full sm:w-[85vw] md:w-[50vw] lg:w-[35vw]">
            <div class="flex flex-col gap-4 mt-2 text-left">
                <div class="p-3 bg-blue-50 border border-blue-200 rounded text-sm text-blue-800">
                    Bạn đang chuẩn bị xử lý <b>{{ selectedIds.length }}</b> hồ sơ ➔ Chuyển trạng thái sang: 
                    <b class="uppercase">{{ batchStepAction === 'PROCESSING' ? 'Đang xử lý' : (batchStepAction === 'APPROVED' ? 'Đã phê duyệt' : 'Bị từ chối') }}</b>
                </div>

                <!-- BẮT BUỘC NHẬP HẠN TRẢ Ở BƯỚC 1 (PROCESSING) -->
                <div v-if="batchStepAction === 'PROCESSING'" class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Thiết lập Ngày & Giờ hẹn trả kết quả <span class="text-red-500">*</span></label>
                    <input type="datetime-local" v-model="batchForm.dueDate" class="w-full p-2 border border-surface rounded bg-transparent" />
                </div>

                <!-- BƯỚC 2 (APPROVED) CHO CHỌN NGƯỜI KÝ -->
                <div v-if="batchStepAction === 'APPROVED'" class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Cấp thẩm quyền ký duyệt</label>
                    <select v-model="batchForm.signedBy" class="w-full p-2 border border-surface rounded bg-transparent">
                        <option value="Hiệu trưởng">Hiệu trưởng</option>
                        <option value="Phó Hiệu trưởng">Phó Hiệu trưởng</option>
                    </select>
                </div>

                <div class="flex flex-col gap-1">
                    <label class="text-sm font-semibold">Ý kiến / Ghi chú phản hồi chung</label>
                    <Textarea v-model="batchForm.adminNote" rows="3" class="w-full p-2 border border-surface rounded" />
                </div>
            </div>

            <template #footer>
                <div class="flex justify-end gap-2 mt-4 pt-2 border-t">
                    <Button label="Hủy bỏ" icon="pi pi-times" text severity="secondary" @click="displayBatchModal = false" :disabled="loading" />
                    <Button :label="batchStepAction === 'PROCESSING' ? 'Xác nhận tiếp nhận' : 'Xác nhận quyết định'" 
                            icon="pi pi-check" 
                            class="bg-blue-600 hover:bg-blue-700 text-white border-none" 
                            @click="handleSaveBatchProcess" 
                            :loading="loading" />
                </div>
            </template>
        </Dialog>
    </div>
</template>