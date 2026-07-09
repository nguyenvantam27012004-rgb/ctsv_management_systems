<script setup>
import { onMounted, ref } from 'vue';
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
    signedBy: 'Trưởng phòng CTSV'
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
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách hồ sơ hành chính' });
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
    reasonText: '',
    typeCode: ''
});
const openViewModal = (request) => {
    selectedRequest.value = request;
    viewData.value.fullName = request.studentName;
    viewData.value.studentCode = request.studentCode;
    viewData.value.classCode = request.classCode;
    viewData.value.typeCode = request.typeCode;
    viewData.value.createdAt = request.createdAt ? new Date(request.createdAt).toLocaleDateString('vi-VN') : '---';
    const upperClass = request.classCode ? request.classCode.toUpperCase() : '';
    if (upperClass.includes('TH')) viewData.value.faculty = 'Công nghệ Thông tin';
    else if (upperClass.includes('VT')) viewData.value.faculty = 'Điện tử - Viễn thông';
    else if (upperClass.includes('QT')) viewData.value.faculty = 'Quản trị Kinh doanh';
    else if (upperClass.includes('KT')) viewData.value.faculty = 'Kế toán';
    else if (upperClass.includes('DS')) viewData.value.faculty = 'Thiết kế Đồ họa';
    else viewData.value.faculty = 'Khoa chuyên ngành';
    let pureReason = request.reason || '';
    if (pureReason.includes(' - ')) {
        const parts = pureReason.split(' - ');
        viewData.value.reasonText = parts.slice(1).join(' - '); 
    } else {
        viewData.value.reasonText = pureReason;
    }
    displayViewModal.value = true;
};

const handleSaveProcess = async () => {
    const currentStatus = processForm.value.status;
    if ((currentStatus === 'PROCESSING' || currentStatus === 'APPROVED') && !processForm.value.dueDate) {
        toast.add({ 
            severity: 'warn', 
            summary: 'Cảnh báo', 
            detail: 'Bắt buộc phải thiết lập ngày hẹn trả kết quả khi tiếp nhận hoặc phê duyệt hồ sơ!' 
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
            toast.add({ severity: 'error', summary: 'Thất bại', detail: result.message || 'Lỗi xử lý đơn' });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ' });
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
            toast.add({ severity: 'success', summary: 'Thành công', detail: result.message });
            loadRequests(currentPage.value, rowsPerPage.value);
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể xóa hồ sơ' });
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

    // ----------------- PHẦN GÁN TRƯỜNG HTML Ở DƯỚI GIỮ NGUYÊN HOÀN TOÀN -----------------
    if (typeCodeStr.includes('nghĩa vụ quân sự')) {
        htmlContent = `
            <div class="print-container">
                <div class="text-center">
                    <div class="font-bold text-13">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</div>
                    <div class="font-bold text-11">Độc lập – Tự do – Hạnh phúc</div>
                    <div class="print-line"></div>
                </div>
                <div class="text-center" style="margin-top: 15px; margin-bottom: 15px;">
                    <h4 class="font-bold text-14 uppercase">ĐƠN XIN XÁC NHẬN</h4>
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
                        <td>Hệ đào tạo: Đại học</td>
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

                <div class="text-right italic" style="margin-top: 15px;">Tp.Hồ Chí Minh, ngày ${currentDay} tháng ${currentMonth} năm ${currentYear}</div>
                
                <table class="table-layout" style="margin-top: 5px;">
                    <tr>
                        <td style="width: 50%;"></td>
                        <td style="width: 50%; text-align: center;">
                            <b>Người làm đơn</b><br><br><br><br>
                            <span class="italic font-normal">${request.studentName || '---'}</span>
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

                <div class="text-right italic" style="margin-top: 10px;">Tp.Hồ Chí Minh, ngày ..... tháng ..... năm 2026</div>
                
                <table class="table-layout" style="margin-top: 5px;">
                    <tr>
                        <td style="width: 50%;"></td>
                        <td style="width: 50%; text-align: center; vertical-align: top;">
                            <b class="uppercase">HIỆU TRƯỞNG</b><br>
                            <span class="text-11 italic">(Hoặc người thừa lệnh ký duyệt)</span>
                            <div style="height: 45px;"></div>
                            <span class="font-bold">PGS. TS. Cao Hào Thi</span>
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
                    <div class="font-bold text-16 uppercase" style="margin: 0; letter-spacing: 0.5px;">GIẤY XÁC NHẬN VAY VỐN TÍN DỤNG</div>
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
                        <td>Hệ đào tạo: Đại học</td>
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

                <div class="text-right italic" style="margin-top: 30px;">Tp.Hồ Chí Minh, ngày ${currentDay} tháng ${currentMonth} năm ${currentYear}</div>
                
                <table class="table-layout" style="margin-top: 15px;">
                    <tr>
                        <td style="width: 50%; text-align: center; vertical-align: top;">
                            <b>KÝ NHẬN CỦA SINH VIÊN</b><br><span class="text-11 italic">(ký và ghi rõ họ tên)</span>
                            <div style="height: 65px;"></div>
                            <span class="font-bold">${request.studentName || '---'}</span>
                        </td>
                        <td style="width: 50%; text-align: center; vertical-align: top;">
                            <b>THỪA LỆNH HIỆU TRƯỞNG</b><br><b class="uppercase">${request.signedBy || 'TRƯỞNG PHÒNG CTSV'}</b>
                            <div style="height: 65px;"></div>
                            <b class="font-bold">PGS. TS. Cao Hào Thi</b>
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
                        <td>Bậc đào tạo: Đại học</td>
                        <td>Hệ đào tạo: Chính quy của Trường Đại học Công nghệ Sài Gòn.</td>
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

                <div class="text-right italic" style="margin-top: 25px;">Tp.Hồ Chí Minh, ngày ${currentDay} tháng ${currentMonth} năm ${currentYear}</div>
                
                <table class="table-layout" style="margin-top: 20px; border-top: 1px dashed #ccc;">
                    <tr>
                        <td style="width: 50%; text-align: center; padding-top: 15px; vertical-align: top;">
                            Hiện là sinh viên năm thứ <span class="font-bold">${currentYearStr}</span> Học kỳ: <span class="font-bold">${currentSemesterStr}</span><br>
                            Năm học: <span class="font-bold">${schoolYearStr}</span> Khóa học: <span class="font-bold">${academicYearStr}</span>
                        </td>
                        <td style="width: 50%; text-align: center; padding-top: 15px; vertical-align: top;">
                            <b class="uppercase">HIỆU TRƯỞNG</b>
                            <div style="height: 60px;"></div>
                            <span class="font-bold">PGS. TS. Cao Hào Thi</span>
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
            
            .border-box { display: inline-block !important; border: 1px solid #000 !important; padding: 1px 8px !important; text-align: center !important; margin: 0 4px !important; font-weight: bold !important; background: #fff !important; }
            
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
                <Button v-for="tab in statusFilters" :key="tab.value" :severity="activeTab === tab.value ? 'info' : 'secondary'" :outlined="activeTab !== tab.value" :label="tab.label"size="small"
                        @click="switchTab(tab.value)" />
            </div>
        </div>

        <DataTable :value="requests" lazy paginator :rows="rowsPerPage" :totalRecords="totalRecords" @page="onPageChange" responsiveLayout="scroll" class="p-datatable-sm">
            <Column field="id" header="Mã đơn" class="font-bold w-[90px]"></Column>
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
                    <div v-if="selectedRequest?.fileUrl" class="mt-2">
                        <i class="pi pi-paperclip mr-1 text-blue-500"></i>
                        <a :href="selectedRequest.fileUrl" target="_blank" class="text-blue-600 font-medium hover:underline">Xem file đính kèm minh chứng</a>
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
                        <option value="Trưởng phòng CTSV">Trưởng phòng CTSV</option>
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
        <Dialog v-model:visible="displayViewModal" header="Nội dung văn bản đơn sinh viên gửi trực tuyến" modal class="w-full sm:w-[90vw] md:w-[75vw] lg:w-[55vw]" appendTo="body">
            <div class="border border-gray-300 p-6 bg-white mx-auto text-gray-800 leading-relaxed max-w-[750px] text-left" style="font-family: 'Times New Roman', Times, serif;">
                <div class="text-center mb-4">
                    <h5 class="font-bold uppercase tracking-wider text-xs mb-0.5" style="font-family: 'Times New Roman', Times, serif;">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                    <div class="font-bold text-[11px]" style="font-family: 'Times New Roman', Times, serif;">Độc lập – Tự do – Hạnh phúc</div>
                    <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
                </div>
                <div class="text-center mb-4">
                    <h4 class="font-bold text-sm uppercase" style="font-family: 'Times New Roman', Times, serif;">
                        {{ viewData.typeCode.includes('NVQS') ? 'ĐƠN XIN XÁC NHẬN HOÃN NGHĨA VỤ QUÂN SỰ' : viewData.typeCode.includes('VV_SV') ? 'GIẤY XÁC NHẬN VAY VỐN TÍN DỤNG' : 'ĐƠN XIN XÁC NHẬN HÀNH CHÍNH' }}
                    </h4>
                </div>
                <div class="mb-4 text-xs"><b>Kính gửi:</b> Phòng Công tác Sinh viên - Trường Đại học Công nghệ Sài Gòn</div>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-y-2 text-xs">
                    <div><b>Họ và tên sinh viên:</b> <span class="uppercase font-semibold text-gray-900">{{ viewData.fullName }}</span></div>
                    <div><b>Mã số sinh viên (MSSV):</b> <span class="font-semibold">{{ viewData.studentCode }}</span></div>
                    <div><b>Hiện đang học lớp:</b> {{ viewData.classCode }}</div>
                    <div><b>Khoa chuyên ngành:</b> {{ viewData.faculty }}</div>
                    <div><b>Hệ đào tạo:</b> Đại học Chính quy</div>
                    <div><b>Ngày gửi yêu cầu:</b> {{ viewData.createdAt }}</div>
                </div>
                <div class="w-full h-[1px] bg-gray-200 my-4"></div>
                <div class="text-xs text-justify leading-6">
                    <div class="font-bold mb-1 text-blue-800">Chi tiết nội dung / Lý do xác nhận yêu cầu gửi từ sinh viên:</div>
                    <div class="p-3 bg-gray-50 border border-dashed border-gray-400 rounded text-gray-900 font-medium italic whitespace-pre-wrap">
                        {{ viewData.reasonText }}
                    </div>
                    <p class="mt-3">Sinh viên cam đoan toàn bộ thông tin kê khai trên bản điện tử này hoàn toàn đúng sự thật và chịu mọi trách nhiệm trước nhà trường.</p>
                </div>
                <div class="text-right text-xs italic mt-4">Tp.Hồ Chí Minh, ngày làm đơn hệ thống</div>
                <div class="text-right text-xs font-bold mr-12 mb-12 mt-1">Người làm đơn điện tử<br><br><br><span class="font-normal italic text-gray-700">{{ viewData.fullName }}</span></div>
                <div v-if="selectedRequest?.adminNote || selectedRequest?.dueDate" class="border-t border-gray-300 pt-3 mt-4 text-xs bg-yellow-50 p-3 rounded border">
                    <div class="font-bold text-yellow-800 mb-1"><i class="pi pi-info-circle mr-1"></i>Thông tin tiến độ xử lý nội bộ:</div>
                    <div v-if="selectedRequest?.dueDate"><b>Hạn trả kết quả:</b> {{ new Date(selectedRequest.dueDate).toLocaleString('vi-VN') }}</div>
                    <div v-if="selectedRequest?.adminNote"><b>Ý kiến cán bộ / Lý do từ chối:</b> <span class="text-red-600 font-medium">{{ selectedRequest.adminNote }}</span></div>
                </div>
            </div>
            <template #footer>
                <div class="flex justify-end gap-2 pt-2 border-t">
                    <Button v-if="selectedRequest?.status === 'PENDING'" label="Tiếp nhận xử lý ngay" icon="pi pi-shield" class="bg-blue-600 text-white border-none text-xs" 
                        @click="displayViewModal = false; openProcessModal(selectedRequest, false)" />
                </div>
            </template>
        </Dialog>
    </div>
</template>