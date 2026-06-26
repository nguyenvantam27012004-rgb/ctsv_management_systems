<script setup>
import { onMounted, ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const activities = ref([]);
const layout = ref('list');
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
onMounted(() => loadActivities());
</script>

<template>
    <div class="card p-4">
        <Toast />
        <h2 class="text-xl font-bold mb-4">Danh sách sự kiện</h2>

        <DataView :value="activities" :layout="layout" paginator :rows="6" :totalRecords="totalRecords" lazy @page="(e) => loadActivities(e.page, e.rows)">
            <template #list="slotProps">
                <div v-for="item in slotProps.items" :key="item.id" class="flex flex-col md:flex-row gap-4 p-4 border-b border-surface">
                    <img :src="item.bannerImage" class="w-full md:w-40 h-24 object-cover rounded" />
                    <div class="flex-1">
                        <h3 class="font-bold text-lg">{{ item.title }}</h3>
                        <p class="text-sm text-surface-500">{{ item.location }} | Hạn ĐK: {{ new Date(item.registrationDeadline).toLocaleString() }}</p>
                        <span class="text-green-600 font-bold text-sm">SV: {{ item.currentParticipants }}/{{ item.maxParticipants }}</span>
                    </div>
                    <div class="flex items-center">
                        <Button v-if="canRegister(item)" label="Đăng ký" icon="pi pi-check" @click="handleRegister(item.id)" 
                        />
                        <span v-else class="text-xs font-bold text-red-400 italic">
                            {{ new Date() > new Date(item.registrationDeadline) ? 'Đã quá hạn đăng ký' : 'Sự kiện đã bắt đầu/kết thúc' }}
                        </span>
                    </div>
                </div>
            </template>
        </DataView>
    </div>
</template>