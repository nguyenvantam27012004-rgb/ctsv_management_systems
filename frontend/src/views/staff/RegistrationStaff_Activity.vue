<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';
import { QrcodeStream } from 'vue-qrcode-reader';

const activities = ref([]);
const totalRecords = ref(0);
const loading = ref(false);
const toast = useToast();

const showManualDialog = ref(false);
const showQRDialog = ref(false);
const studentCodeInput = ref('');
const currentActivityId = ref(null);
const cameraError = ref('');
const supportedActivities = ref([]);

const loadMySupportActivities = async () => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/activities/my-support`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            supportedActivities.value = await response.json();
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải sự kiện hỗ trợ' });
    } finally {
        loading.value = false;
    }
};
const loadActivities = async (page = 0, size = 6) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/staff/my-assigned?page=${page}&size=${size}`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        const data = await response.json();
        activities.value = (data.content || []).map(a => ({
            ...a,
            activityId: a.id
            }));
        totalRecords.value = data.totalElements || 0;
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải sự kiện' });
    } finally {
        loading.value = false;
    }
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
                toast.add({ severity: 'success', summary: 'Thành công', detail: data.message, life: 3000 });
                loadMyActivities();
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
        <div class="flex flex-col md:flex-row justify-between items-center mb-6 border-b pb-4">
            <h2 class="text-xl font-bold text-surface-900 mb-4 md:mb-0">Hoạt Động - Sự Kiện</h2>
        </div>
        <DataTable :value="activities" paginator :rows="10" :totalRecords="totalRecords" lazy @page="(e) => loadActivities(e.page, e.rows)"class="p-datatable-sm shadow-sm border border-surface rounded-lg">
            <Column field="title" header="Tên sự kiện" class="font-bold"></Column>
            <Column header="Thời gian">
                <template #body="s">
                    <div class="text-xs">
                        <div>BĐ: {{ new Date(new Date(s.data.startTime).getTime() + 7 * 60 * 60 * 1000).toLocaleString('vi-VN') }}</div>
                        <div>KT: {{ new Date(new Date(s.data.endTime).getTime() + 7 * 60 * 60 * 1000).toLocaleString('vi-VN') }}</div>
                    </div>
                </template>
            </Column>

            <Column header="Thông tin">
                <template #body="s">
                    <div class="text-sm">
                        <div><i class="pi pi-map-marker"></i> {{ s.data.location }}</div>
                        <div class="text-green-600 font-bold">
                            SV: {{ s.data.isUnlimited ? 'Tự do' : (s.data.currentParticipants + '/' + s.data.maxParticipants) }}
                        </div>
                    </div>
                </template>
            </Column>

            <Column header="Điểm danh" align="center">
                <template #body="s">
                    <div class="flex gap-2 justify-center">
                        <Button icon="pi pi-qrcode" severity="help" size="small" v-tooltip.top="'Quét QR'" @click="openQRScanner(s.data.activityId)" />
                        <Button icon="pi pi-pencil" severity="secondary" size="small" v-tooltip.top="'Nhập MSSV'" @click="openManualCheckin(s.data.activityId)" />
                    </div>
                </template>
            </Column>
        </DataTable>
        <Dialog v-model:visible="showManualDialog" header="Điểm danh bằng MSSV" :modal="true" :style="{ width: '25rem' }">
            <span class="text-surface-500 dark:text-surface-400 block mb-4"> Sử dụng trong trường hợp mã QR bị hỏng hoặc lỗi thiết bị. </span>
            <div class="flex flex-col gap-2 mb-4">
                <label for="mssv" class="font-semibold text-surface-900">Mã số sinh viên (MSSV)</label>

                <InputText id="mssv" v-model="studentCodeInput" placeholder="Ví dụ: DH522017.." @keyup.enter="submitManualCheckin" />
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
