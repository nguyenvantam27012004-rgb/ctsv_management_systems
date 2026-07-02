<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';
import { QrcodeStream } from 'vue-qrcode-reader';

const activities = ref([]);
const myActivities = ref([]);
const layout = ref('list');
const activeTab = ref('all');
const totalRecords = ref(0);
const loading = ref(false);
const toast = useToast();

const showManualDialog = ref(false);
const showQRDialog = ref(false);
const studentCodeInput = ref('');
const currentActivityId = ref(null);
const cameraError = ref('');

const loadActivities = async (page = 0, size = 6) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/staff/activities?page=${page}&size=${size}`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        const data = await response.json();
        const allActivities = data.content || [];
        activities.value = allActivities.filter((a) => a.status !== 'CANCELLED');
        totalRecords.value = data.totalElements || 0;
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải sự kiện' });
    } finally {
        loading.value = false;
    }
};
const handleRegister = async (activityId) => {
    if (!confirm('Bạn có chắc chắn muốn đăng ký tham gia sự kiện này?')) return;

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/staff/activities/${activityId}/register`, {
            method: 'POST',
            headers: { Authorization: `Bearer ${token}` }
        });

        const result = await response.json();
        if (response.ok) {
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đăng ký tham gia thành công!' });
            loadActivities();
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Đăng ký thất bại' });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Kết nối máy chủ thất bại' });
    }
};
const canRegister = (activity) => {
    const now = Date.now();
    const deadline = new Date(activity.registrationDeadline).getTime();
    const start = new Date(activity.startTime).getTime();
    return activity.status === 'UPCOMING' && now < deadline && now < start;
};
const loadMyActivities = async () => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/staff/my-registrations`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            myActivities.value = data || [];
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách cá nhân' });
    } finally {
        loading.value = false;
    }
};
const switchTab = (tab) => {
    activeTab.value = tab;
    if (tab === 'all') {
        loadActivities();
    } else {
        loadMyActivities();
    }
};
const getMyStatusBadge = (status) => {
    if (status === 'REGISTERED') return { label: 'Đã Đăng Ký', class: 'bg-blue-100 text-blue-700' };
    if (status === 'ATTENDED') return { label: 'Đã Tham Gia (Điểm Danh)', class: 'bg-green-100 text-green-700' };
    if (status === 'ABSENT') return { label: 'Vắng Mặt', class: 'bg-red-100 text-red-700' };
    if (status === 'CANCELLED') return { label: 'Đã Hủy', class: 'bg-gray-100 text-gray-700' };
    return { label: status, class: 'bg-surface-100' };
};
const openManualCheckin = (activityId) => {
    currentActivityId.value = activityId;
    studentCodeInput.value = '';
    showManualDialog.value = true;
};

const submitManualCheckin = async () => {
    if (!studentCodeInput.value.trim()) {
        toast.add({ severity: 'warn', summary: 'Cảnh báo', detail: 'Vui lòng nhập Mã số sinh viên' });
        return;
    }

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/staff/activities/${currentActivityId.value}/checkin/manual`, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ studentCode: studentCodeInput.value.trim() })
        });

        const data = await response.json();

        if (response.ok && data.status === 'success') {
            toast.add({ severity: 'success', summary: 'Thành công', detail: data.message, life: 3000 });
            showManualDialog.value = false;
            studentCodeInput.value = '';
            // Tùy chọn: Có thể gọi lại loadMyActivities() để cập nhật data nếu cần
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: data.message || 'Lỗi khi điểm danh', life: 3000 });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng', life: 3000 });
    }
};

const openQRScanner = (activityId) => {
    currentActivityId.value = activityId;
    cameraError.value = '';
    showQRDialog.value = true;
};

const onDetect = async (detectedCodes) => {
    if (detectedCodes && detectedCodes.length > 0) {
        const qrTokenStr = detectedCodes[0].rawValue;
        showQRDialog.value = false;

        try {
            const token = localStorage.getItem('token');
            const response = await fetch(`http://localhost:8080/staff/activities/${currentActivityId.value}/checkin`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ qrToken: qrTokenStr })
            });

            const data = await response.json();

            if (response.ok && data.status === 'success') {
                toast.add({ severity: 'success', summary: 'Thành công', detail: 'Quét QR và điểm danh thành công!', life: 3000 });
            } else {
                toast.add({ severity: 'error', summary: 'Thất bại', detail: data.message || 'QR không hợp lệ', life: 4000 });
            }
        } catch (e) {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối mạng khi gửi mã QR', life: 3000 });
        }
    }
};

const onCameraError = (error) => {
    if (error.name === 'NotAllowedError') {
        cameraError.value = 'Bạn cần cấp quyền truy cập Camera cho trình duyệt.';
    } else if (error.name === 'NotFoundError') {
        cameraError.value = 'Không tìm thấy Camera trên thiết bị này.';
    } else {
        cameraError.value = 'Lỗi Camera: ' + error.message;
    }
};
onMounted(() => loadActivities());
</script>

<template>
    <div class="card p-4">
        <Toast />
        <div class="flex flex-col md:flex-row justify-between items-center mb-6 border-b pb-4">
            <h2 class="text-xl font-bold text-surface-900 mb-4 md:mb-0">Hoạt Động - Sự Kiện</h2>

            <div class="flex gap-2">
                <Button :severity="activeTab === 'all' ? 'info' : 'secondary'" :outlined="activeTab !== 'all'" label="Sự Kiện Đang Mở" icon="pi pi-globe" @click="switchTab('all')" />
                <Button :severity="activeTab === 'mine' ? 'success' : 'secondary'" :outlined="activeTab !== 'mine'" label="Sự Kiện Của Tôi" icon="pi pi-verified" @click="switchTab('mine')" />
            </div>
        </div>
        <DataView v-if="activeTab === 'all'" :value="activities" :layout="layout" paginator :rows="6" :totalRecords="totalRecords" lazy @page="(e) => loadActivities(e.page, e.rows)">
            <template #list="slotProps">
                <div v-for="item in slotProps.items" :key="item.id" class="flex flex-col md:flex-row gap-4 p-4 border-b border-surface">
                    <img :src="item.bannerImage" class="w-full md:w-40 h-24 object-cover rounded" />
                    <div class="flex-1">
                        <h3 class="font-bold text-lg">{{ item.title }}</h3>
                        <p class="text-sm text-surface-500">{{ item.location }} | Hạn ĐK: {{ new Date(item.registrationDeadline).toLocaleString() }}</p>
                        <span class="text-green-600 font-bold text-sm">SV: {{ item.currentParticipants }}/{{ item.maxParticipants }}</span>
                    </div>
                    <div class="flex items-center">
                        <Button v-if="canRegister(item)" label="Đăng ký" icon="pi pi-check" @click="handleRegister(item.id)" />
                        <span v-else class="text-xs font-bold text-red-400 italic">
                            {{ new Date() > new Date(item.registrationDeadline) ? 'Đã quá hạn đăng ký' : 'Sự kiện đã bắt đầu/kết thúc' }}
                        </span>
                    </div>
                </div>
            </template>
        </DataView>
        <div v-if="activeTab === 'mine'">
            <div v-if="loading" class="text-center py-8"><i class="pi pi-spin pi-spinner text-3xl text-blue-500"></i></div>
            <DataTable v-else :value="myActivities" paginator :rows="10" emptyMessage="Bạn chưa đăng ký tham gia sự kiện nào." class="p-datatable-sm shadow-sm border border-surface rounded-lg">
                <Column field="title" header="Tên sự kiện" class="font-semibold text-blue-700"></Column>
                <Column header="Thời gian diễn ra">
                    <template #body="s">
                        <div class="text-xs">
                            <div><i class="pi pi-calendar-plus text-green-500"></i> {{ new Date(s.data.startTime).toLocaleString('vi-VN') }}</div>
                            <div class="mt-1"><i class="pi pi-calendar-minus text-red-400"></i> {{ new Date(s.data.endTime).toLocaleString('vi-VN') }}</div>
                        </div>
                    </template>
                </Column>
                <Column field="location" header="Địa điểm">
                    <template #body="s">
                        <span class="text-sm"><i class="pi pi-map-marker text-surface-400"></i> {{ s.data.location }}</span>
                    </template>
                </Column>
                <Column header="Trạng thái tham gia" align="center">
                    <template #body="s">
                        <span :class="['px-3 py-1 rounded text-xs font-bold uppercase', getMyStatusBadge(s.data.attendanceStatus).class]">
                            {{ getMyStatusBadge(s.data.attendanceStatus).label }}
                        </span>
                    </template>
                </Column>
                <Column header="Hỗ trợ check-in" align="center">
                    <template #body="s">
                        <div class="flex gap-2 justify-center">
                            <Button icon="pi pi-qrcode" severity="help" size="small" v-tooltip.top="'Mở Camera Quét QR'" @click="openQRScanner(s.data.activityId)" />
                            <!-- Nút nhập MSSV thủ công -->
                            <Button icon="pi pi-pencil" severity="secondary" size="small" v-tooltip.top="'Nhập MSSV thủ công'" @click="openManualCheckin(s.data.activityId)" />
                        </div>
                    </template>
                </Column>
            </DataTable>
        </div>
        <Dialog v-model:visible="showManualDialog" header="Điểm danh bằng MSSV" :modal="true" :style="{ width: '25rem' }">
            <span class="text-surface-500 dark:text-surface-400 block mb-4"> Sử dụng trong trường hợp mã QR bị hỏng hoặc lỗi thiết bị. </span>
            <div class="flex flex-col gap-2 mb-4">
                <label for="mssv" class="font-semibold text-surface-900">Mã số sinh viên (MSSV)</label>
                <!-- Thêm autofocus để Tình nguyện viên mở lên là gõ được luôn -->
                <InputText id="mssv" v-model="studentCodeInput" placeholder="Ví dụ: 20110000" @keyup.enter="submitManualCheckin" autofocus />
            </div>
            <template #footer>
                <Button label="Hủy" icon="pi pi-times" text severity="secondary" @click="showManualDialog = false" />
                <Button label="Xác nhận Điểm danh" icon="pi pi-check" severity="success" @click="submitManualCheckin" />
            </template>
        </Dialog>

        <Dialog v-model:visible="showQRDialog" header="Quét mã QR Sinh viên" :modal="true" :style="{ width: '30rem' }" :closable="true">
            <div class="flex flex-col items-center justify-center p-2 rounded-xl bg-surface-50 dark:bg-surface-900">
                <QrcodeStream v-if="showQRDialog" @detect="onDetect" @error="onCameraError" class="w-full h-64 md:h-80 rounded-lg overflow-hidden border border-surface-300 bg-black"></QrcodeStream>

                <div v-if="cameraError" class="mt-4 p-3 bg-red-100 text-red-700 rounded-lg text-center w-full">
                    <i class="pi pi-exclamation-triangle text-2xl mb-2"></i>
                    <p class="font-bold">{{ cameraError }}</p>
                </div>

                <p v-else class="text-center text-sm text-surface-500 mt-4">Đưa mã QR của sinh viên vào khung hình. Hệ thống sẽ tự động quét.</p>
            </div>
            <template #footer>
                <Button label="Đóng Camera" icon="pi pi-times" text severity="danger" @click="showQRDialog = false" />
            </template>
        </Dialog>
    </div>
</template>
