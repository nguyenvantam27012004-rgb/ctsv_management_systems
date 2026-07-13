<script setup>
import { onMounted, ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const activities = ref([]);
const myActivities = ref([]);
const layout = ref('list');
const activeTab = ref('all');
const totalRecords = ref(0);
const loading = ref(false);
const toast = useToast();

const loadActivities = async (page = 0, size = 6) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/activities?page=${page}&size=${size}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const data = await response.json();
        const allActivities = data.content || [];
        activities.value = allActivities.filter(a => a.status !== 'CANCELLED');
        totalRecords.value = data.totalElements || 0;
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải sự kiện' });
    } finally {
        loading.value = false;
    }
};
const handleRegister = async (activityId) => {
    if (!confirm("Bạn có chắc chắn muốn đăng ký tham gia sự kiện này?")) return;
    
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/student/activities/${activityId}/register`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` }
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
        const response = await fetch(`http://localhost:8080/student/activities/my-registrations`, {
            headers: { 'Authorization': `Bearer ${token}` }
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
onMounted(() => loadActivities());
</script>

<template>
    <div class="card p-4">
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
                        <span class="text-green-600 font-bold text-sm">SV: {{ item.isUnlimited ? 'Tự do' : (item.currentParticipants + '/' + item.maxParticipants) }}</span>
                    </div>
                    <div class="flex items-center">
                        <span v-if="item.isUnlimited" class="text-xs font-bold text-purple-600 bg-purple-100 px-2 py-1 rounded-full border border-purple-300">
                            <i class="pi pi-qrcode mr-1"></i> Quét mã ngay tại sự kiện không cần đăng kí 
                        </span>
                        <template v-else>
                            <Button v-if="canRegister(item)" label="Đăng ký" icon="pi pi-check" @click="handleRegister(item.id)" />
                            <span v-else class="text-xs font-bold text-red-400 italic">
                                {{ new Date() > new Date(item.registrationDeadline) ? 'Đã quá hạn đăng ký' : 'Sự kiện đã bắt đầu/kết thúc' }}
                            </span>
                        </template>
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
            </DataTable>
        </div>
    </div>
</template>