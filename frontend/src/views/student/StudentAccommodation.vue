<script setup>
import { onMounted, ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const toast = useToast();
const loading = ref(false);
const typeOptions = ref([
    { label: 'Nội trú (Ký túc xá)', value: 'INTERNAL' },
    { label: 'Ngoại trú (Trọ tự do / Ở cùng gia đình)', value: 'EXTERNAL' }
]);

const formData = ref({
    academicYearId: null, 
    type: 'INTERNAL',
    cityProvince: '',
    district: '',
    addressDetail: '',
    hostName: '',
    hostPhone: ''
});
const activeYearInfo = ref({
    id: null,
    name: '',
    startYear: 2026,
    status: 'UPCOMING'
});
const systemPeriod = ref({
    startDate: null,
    endDate: null,
    updatedAt:null
});
const fetchSystemPeriod = async () => {
    try {
        const token = localStorage.getItem('token');
        const res = await fetch('http://localhost:8080/student/accommodation/period', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (res.ok) {
            const data = await res.json();
            if (data.startDate && data.endDate) {
                systemPeriod.value.startDate = new Date(data.startDate);
                systemPeriod.value.endDate = new Date(data.endDate);
                systemPeriod.value.updatedAt = data.updatedAt ? new Date(data.updatedAt) : null;
                checkAndShowPeriodNotification();
            }
        }
    } catch (e) {
        console.error("Lỗi đồng bộ lịch cấu hình từ máy chủ:", e);
    }
};
const isCangDeclare = () => {
    if (!activeYearInfo.value || activeYearInfo.value.status !== 'ACTIVE') {
        return false; 
    }
    if (!systemPeriod.value.startDate || !systemPeriod.value.endDate) {
        return false;
    }
    const now = new Date();
    return now >= systemPeriod.value.startDate && now <= systemPeriod.value.endDate;
};
const fetchCurrentDeclaration = async (academicYearId) => {
    if (!academicYearId) return;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/accommodation/current?academicYearId=${academicYearId}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const savedData = await response.json();
            if (savedData) {
                formData.value.type = savedData.type || 'INTERNAL';
                formData.value.cityProvince = savedData.cityProvince || '';
                formData.value.district = savedData.district || '';
                formData.value.addressDetail = savedData.addressDetail || '';
                formData.value.hostName = savedData.hostName || '';
                formData.value.hostPhone = savedData.hostPhone || '';
                console.log("Đã nạp lại dữ liệu đã khai báo lịch sử:", savedData);
            }
        }
    } catch (e) {
        console.error("Không thể tải lại dữ liệu lịch sử cư trú:", e);
    }
};

const fetchActiveAcademicYear = async () => {
   try {
        const token = localStorage.getItem('token');
        const headers = { 'Authorization': `Bearer ${token}` };
        const resProfile = await fetch('http://localhost:8080/student/profile', { headers });
        
        if (resProfile.ok) {
            const profileData = await resProfile.json();
            console.log("Dữ liệu hồ sơ sinh viên gốc:", profileData);
            
            let startYear = 2027; 
            
            if (profileData.classCode) {
                const upperClass = profileData.classCode.toUpperCase().trim();
                const match = upperClass.match(/[A-Z]+(\d{2})/);
                if (match && match[1]) {
                    startYear = 2000 + parseInt(match[1]); 
                }
            }
            const currentYear = new Date().getFullYear();
            let calculatedStatus = 'CONCLUDED'; 
            if (currentYear >= startYear && currentYear <= (startYear + 4)) {
                calculatedStatus = 'ACTIVE';
            } else if (startYear > currentYear) {
                calculatedStatus = 'UPCOMING';
            }
            activeYearInfo.value = {
                id: profileData.academicYearId || 2, 
                name: `${startYear} - ${startYear + 4}`,
                startYear: startYear,
                status: calculatedStatus
            };
            formData.value.academicYearId = profileData.academicYearId || 2;
            await fetchCurrentDeclaration(formData.value.academicYearId);
            console.log("Đã xử lý đồng bộ niên khóa cục bộ thành công:", activeYearInfo.value);
        }
    } catch (e) {
        console.error('Lỗi đồng bộ dữ liệu học vụ cá nhân:', e);
        activeYearInfo.value = { id: null, name: 'Khóa cũ', startYear: 2021, status: 'CONCLUDED' };
    }
};
const validateForm = () => {
    if (!formData.value.cityProvince.trim() || !formData.value.district.trim() || !formData.value.addressDetail.trim()) {
        toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng điền đầy đủ thông tin địa chỉ cư trú cụ thể!',life: 3000  });
        return false;
    }
    if (formData.value.type === 'EXTERNAL') {
        if (!formData.value.hostName.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Sinh viên ở ngoại trú bắt buộc phải điền Họ tên chủ trọ hoặc Người bảo lãnh!',life: 3000  });
            return false;
        }
        if (!formData.value.hostPhone.trim()) {
            toast.add({ severity: 'warn', summary: 'Thiếu thông tin', detail: 'Vui lòng nhập Số điện thoại liên lạc của chủ trọ!',life: 3000  });
            return false;
        }
        const regexOnlyNumbers = /^\d+$/;
        if (!regexOnlyNumbers.test(formData.value.hostPhone.trim())) {
            toast.add({ severity: 'warn', summary: 'Sai định dạng', detail: 'Số điện thoại chủ trọ bắt buộc phải là ký tự số!',life: 3000  });
            return false;
        }
    }
    return true;
};

const handleSaveAccommodation = async () => {
    if (!validateForm()) return;
    
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        if (formData.value.type === 'INTERNAL') {
            formData.value.hostName = null;
            formData.value.hostPhone = null;
        }
        const url = `http://localhost:8080/student/accommodation/update`;
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(formData.value)
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Cập nhật thông tin nơi ở hiện tại thành công!',life: 3000  });
        } else {
            toast.add({ severity: 'error', summary: 'Bị từ chối', detail: result.message || 'Lưu thất bại.',life: 3000  });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ, không thể gửi dữ liệu.',life: 3000  });
    } finally {
        loading.value = false;
    }
};
const hasShownNotification = ref(false);
const checkAndShowPeriodNotification = () => {
    if (!systemPeriod.value.updatedAt || hasShownNotification.value) return;
    const lastSeenKey = 'accommodation_period_last_seen';
    const lastSeenTime = localStorage.getItem(lastSeenKey);
    const configUpdateTime = systemPeriod.value.updatedAt.getTime();
    if (!lastSeenTime || configUpdateTime > parseInt(lastSeenTime)) {
        
        const dtf = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short' });
        const startStr = dtf.format(systemPeriod.value.startDate);
        const endStr = dtf.format(systemPeriod.value.endDate);
        toast.add({
            severity: 'info',
            summary: 'Thông báo thời hạn mới',
            detail: `Nhà trường đã cập nhật thời hạn khai báo thông tin nơi ở: Từ ${startStr} đến ${endStr}. Vui lòng kiểm tra và hoàn thành bản khai đúng hạn!`,
            life: 10000 
        });
        hasShownNotification.value = true;
        localStorage.setItem(lastSeenKey, configUpdateTime.toString());
    }
};
onMounted(() => {
    fetchActiveAcademicYear();
    fetchSystemPeriod();
});
</script>

<template>
    <div class="card p-4 bg-gray-100 min-h-screen">
        <div class="border border-gray-300 p-6 bg-white mx-auto font-times text-gray-800 text-[13px] leading-relaxed max-w-[700px] shadow-sm">
            
            <div class="text-center mb-4">
                <h5 class="font-bold uppercase tracking-wider text-xs mb-0.5">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</h5>
                <div class="font-bold text-[11px]">Độc lập – Tự do – Hạnh phúc</div>
                <div class="w-32 h-[1px] bg-black mx-auto mt-1"></div>
            </div>

            <div class="text-center mb-5">
                <h4 class="font-bold text-sm uppercase">BẢN KHAI BÁO THÔNG TIN CƯ TRÚ SINH VIÊN</h4>
                <div class="text-xs text-amber-600 italic mt-1">
                    (Áp dụng cập nhật bắt buộc cho Niên khóa: {{ activeYearInfo.name || 'Hệ thống đang quét...' }})
                </div>
            </div>

            <div class="p-3 bg-amber-50 border border-amber-200 rounded text-xs text-amber-800 mb-4">
                <i class="pi pi-info-circle mr-1"></i>
                <b>Quy định khai báo:</b> 
                <template v-if="activeYearInfo && activeYearInfo.id">
                    <template v-if="activeYearInfo.status === 'ACTIVE'">
                        <span v-if="isCangDeclare()" class="text-green-700 font-bold">
                            Hệ thống đang trong đợt thu thập dữ liệu Đầu năm học mới. Sinh viên khóa {{ activeYearInfo.name }} bắt buộc phải kiểm tra và hoàn thành khai báo nơi ở hiện tại trước thời hạn quy định.
                        </span>
                        <span v-else-if="systemPeriod.startDate && systemPeriod.endDate" class="text-red-600 font-bold">
                            Cổng khai báo hiện đang khóa. Hệ thống đang ở chế độ Chỉ xem. (Thời hạn quy định: từ {{ systemPeriod.startDate.toLocaleString('vi-VN') }} đến {{ systemPeriod.endDate.toLocaleString('vi-VN') }}).
                        </span>
                        <span v-else class="text-red-600 font-bold">
                            Cổng khai báo hiện đang đóng do Nhà trường chưa thiết lập thời hạn cụ thể cho niên khóa này. Hệ thống đang ở chế độ Chỉ xem.
                        </span>
                    </template>
                    <template v-else>
                        <span class="text-red-600 font-bold">Niên khóa học này ({{ activeYearInfo.name }}) chưa được mở cổng hoặc đã kết thúc chu kỳ quản lý!</span>
                    </template>
                </template>
                <template v-else>
                    <span class="text-surface-500 italic"><i class="pi pi-spin pi-spinner mr-1"></i> Đang đồng bộ niên khóa học từ máy chủ...</span>
                </template>
            </div>
            <div class="flex flex-col gap-4 text-left">
                <div class="flex flex-col gap-1 w-full">
                    <label class="font-bold">1. Hình thức cư trú hiện tại <span class="text-red-500">*</span></label>
                    <select v-model="formData.type" class="w-full p-2 border border-gray-300 rounded focus:outline-none font-times text-xs bg-white">
                        <option v-for="opt in typeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
                    </select>
                </div>

                <div class="font-bold border-b pb-1 mt-2 text-blue-700"><i class="pi pi-map-marker mr-1"></i>2. Địa chỉ chi tiết nơi đang ở</div>
                
               <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div class="flex flex-col gap-1">
                        <label>Thành phố <span class="text-red-500">*</span></label>
                        <InputText v-model="formData.cityProvince" placeholder="VD: TP. Hồ Chí Minh" class="w-full p-2 border rounded font-times text-xs" />
                    </div>
                    
                    <div class="flex flex-col gap-1">
                        <label>Quận/Phường <span class="text-red-500">*</span></label>
                        <InputText v-model="formData.district" placeholder="VD: Phường Tân Đông Hiệp, Quận 3" class="w-full p-2 border rounded font-times text-xs" />
                    </div>
                </div>

                <div class="flex flex-col gap-1 w-full mt-2">
                    <label>Địa chỉ số nhà, Tên đường, Khu phố / Ấp (Hoặc Tòa nhà/Số phòng KTX) <span class="text-red-500">*</span></label>
                    <InputText v-model="formData.addressDetail" placeholder="VD: Tổ 7, Khu phố Tân Mỹ / Phòng 302 Tòa nhà B KTX" class="w-full p-2 border rounded font-times text-xs" />
                </div>
                <div v-if="formData.type === 'EXTERNAL'" class="bg-gray-50 p-3 rounded-md border border-gray-200 mt-2 flex flex-col gap-3 animation-fade">
                    <div class="font-bold text-gray-700 border-b pb-1 text-[12px]">
                        <i class="pi pi-user mr-1"></i>THÔNG TIN CHỦ TRỌ / NGƯỜI BẢO LÃNH (Bắt buộc với Ngoại trú)
                    </div>
                    
                    <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                        <div class="flex flex-col gap-1">
                            <label>Họ và tên chủ hộ/Chủ trọ <span class="text-red-500">*</span></label>
                            <InputText v-model="formData.hostName" placeholder="Nhập tên chủ trọ..." class="w-full p-2 border rounded font-times text-xs bg-white" />
                        </div>
                        <div class="flex flex-col gap-1">
                            <label>Số điện thoại liên lạc <span class="text-red-500">*</span></label>
                            <InputText v-model="formData.hostPhone" placeholder="VD: 0903xxxxxx" class="w-full p-2 border rounded font-times text-xs bg-white" />
                        </div>
                    </div>
                </div>

                <div class="flex justify-end gap-2 mt-4 pt-3 border-t border-gray-200">
                    <Button label="Xác nhận Lưu khai báo" icon="pi pi-cloud-upload" 
                        class="text-white border-none px-4 py-2 text-xs rounded shadow font-bold transition-all duration-200"
                        :class="isCangDeclare() ? 'bg-blue-600 hover:bg-blue-700 cursor-pointer' : 'bg-gray-400 cursor-not-allowed opacity-60'" 
                        @click="handleSaveAccommodation" 
                        :loading="loading"
                        :disabled="!isCangDeclare()" />
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
.font-times,
.font-times :deep(input),
.font-times :deep(button),
.font-times :deep(select),
.font-times :deep(.p-inputtext),
.font-times :deep(.p-button-label),
.font-times select,
.font-times option,
.font-times label {
    font-family: "Times New Roman", Times, serif !important;
}

.animation-fade {
    animation: fadeIn 0.4s ease-in-out;
}
@keyframes fadeIn {
    from { opacity: 0; transform: translateY(-5px); }
    to { opacity: 1; transform: translateY(0); }
}
</style>