<script setup>
import { onMounted, ref } from 'vue';

const notifications = ref([]);
const layout = ref('grid');
const options = ref(['list', 'grid']); 
const loading = ref(false);
const totalRecords = ref(0);  
const rowsPerPage = ref(6);   
const currentPage = ref(0);   

const displayDetailModal = ref(false);
const selectedNotification = ref(null);

const loadNotifications = async (page = 0, size = 6) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        if (!token) {
            console.error("Không tìm thấy mã Token đăng nhập hệ thống.");
            return;
        }
        const response = await fetch(`http://localhost:8080/student/notifications?page=${page}&size=${size}`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });
        if (response.ok) {
            const pageData = await response.json();
            notifications.value = pageData.content || [];
            totalRecords.value = pageData.totalElements || 0;
        } else {
            console.error("Backend phản hồi mã lỗi:", response.status);
        }
    } catch (error) {
        console.error('Lỗi kết nối API mạng:', error);
    } finally {
        loading.value = false;
    }
};
const onPageChange = (event) => {
    currentPage.value = event.page;
    rowsPerPage.value = event.rows;
    loadNotifications(event.page, event.rows);
};

onMounted(() => {
    loadNotifications(currentPage.value, rowsPerPage.value);
});

const openDetail = (notification) => {
    selectedNotification.value = notification;
    displayDetailModal.value = true;
};

function formatDate(dateStr) {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleString('vi-VN');
}
</script>

<template>
    <div class="card bg-white dark:bg-surface-900 p-6 rounded-xl border border-surface shadow-sm w-full">
        
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 border-b border-surface pb-4">
            <div class="font-bold text-xl text-surface-900 dark:text-surface-0 flex items-center">
                <i class="pi pi-megaphone mr-3 text-blue-600 text-2xl"></i>
                Bảng Tin & Thông Báo Sinh Viên
            </div>
            
            <div class="flex justify-end w-full sm:w-auto">
                <SelectButton v-model="layout" :options="options" :allowEmpty="false">
                    <template #option="{ option }">
                        <i :class="[option === 'list' ? 'pi pi-bars' : 'pi pi-table']" />
                    </template>
                </SelectButton>
            </div>
        </div>

        <div v-if="loading" class="flex flex-col items-center justify-center py-12 gap-2">
            <i class="pi pi-spin pi-spinner text-3xl text-blue-600"></i>
            <span class="text-surface-500 text-sm">Đang tải bản tin mới nhất...</span>
        </div>

        <DataView 
            v-else 
            :value="notifications" 
            :layout="layout" 
            paginator 
            lazy 
            :rows="rowsPerPage" 
            :totalRecords="totalRecords" 
            :first="currentPage * rowsPerPage"
            @page="onPageChange"
        >
            <template #list="slotProps">
                <div class="flex flex-col">
                    <div v-for="(item, index) in slotProps.items" :key="index">
                        <div class="flex flex-col md:flex-row p-4 gap-6 hover:bg-surface-50 dark:hover:bg-surface-800/40 rounded-xl transition-colors duration-200 cursor-pointer" 
                             :class="{ 'border-t border-surface': index !== 0 }"
                             @click="openDetail(item)">
                            
                            <div class="w-full md:w-44 h-28 bg-surface-100 dark:bg-surface-800 rounded-lg flex items-center justify-center shrink-0 overflow-hidden border border-surface">
                                <img v-if="item.thumbnailUrl" :src="item.thumbnailUrl" class="object-cover w-full h-full" alt="thumbnail" />
                                <i v-else class="pi pi-image text-surface-400 text-3xl"></i>
                            </div>
                            
                            <div class="flex flex-col justify-between flex-1 gap-2">
                                <div>
                                    <div class="text-lg font-bold text-surface-900 dark:text-surface-0 hover:text-blue-600 line-clamp-1">
                                        {{ item.title }}
                                    </div>
                                    <div class="text-sm text-surface-600 dark:text-surface-400 mt-1 line-clamp-2 leading-relaxed">
                                        {{ item.summary }}
                                    </div>
                                </div>
                                
                                <div class="flex flex-wrap items-center gap-4 text-xs text-surface-400 mt-2">
                                    <span><i class="pi pi-calendar mr-1"></i> {{ formatDate(item.createdAt) }}</span>
                                    <span><i class="pi pi-user text-blue-500 mr-1"></i> Đăng bởi: <b class="text-surface-700 dark:text-surface-200">{{ item.createdByFullname || 'Ban quản trị' }}</b></span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </template>

            <template #grid="slotProps">
                <div class="grid grid-cols-12 gap-4 p-2">
                    <div v-for="(item, index) in slotProps.items" :key="index" class="col-span-12 sm:col-span-6 lg:col-span-4">
                        <div class="p-4 border border-surface-200 dark:border-surface-700 bg-surface-0 dark:bg-surface-900 rounded-xl h-full flex flex-col justify-between gap-4 shadow-sm hover:shadow-md transition-all duration-200 cursor-pointer"
                             @click="openDetail(item)">
                            <div>
                                <div class="w-full h-40 bg-surface-100 dark:bg-surface-800 rounded-lg flex items-center justify-center overflow-hidden border border-surface mb-3">
                                    <img v-if="item.thumbnailUrl" :src="item.thumbnailUrl" class="object-cover w-full h-full" alt="thumbnail" />
                                    <i v-else class="pi pi-image text-surface-400 text-4xl"></i>
                                </div>
                                <div class="font-bold text-base text-surface-900 dark:text-surface-0 line-clamp-2 mb-1 hover:text-blue-600">{{ item.title }}</div>
                                <div class="text-xs text-surface-500 line-clamp-3 leading-relaxed">{{ item.summary }}</div>
                            </div>
                            
                            <div class="border-t border-surface pt-3 flex flex-col gap-1 text-xs text-surface-400">
                                <span><i class="pi pi-calendar mr-1"></i> {{ formatDate(item.createdAt) }}</span>
                                <span><i class="pi pi-user text-blue-400 mr-1"></i> Đăng bởi: <b class="text-surface-700 dark:text-surface-200">{{ item.createdByFullname || 'Ban quản trị' }}</b></span>
                            </div>
                        </div>
                    </div>
                </div>
            </template>
        </DataView>
    </div>

    <Dialog v-model:visible="displayDetailModal" :modal="true" :header="selectedNotification?.title" style="width: 750px" :breakpoints="{ '960px': '75vw', '641px': '90vw' }">
        <div v-if="selectedNotification" class="flex flex-col gap-4 mt-2">
            <div class="flex flex-wrap gap-4 text-xs bg-surface-50 dark:bg-surface-800 p-3 rounded-lg border border-surface text-surface-500">
                <span><i class="pi pi-user text-blue-500 mr-1"></i> <b>Nơi ban hành:</b> {{ selectedNotification.createdByFullname || 'Ban quản trị' }}</span>
                <span><i class="pi pi-calendar text-blue-500 mr-1"></i> <b>Ngày đăng:</b> {{ formatDate(selectedNotification.createdAt) }}</span>
            </div>

            <div v-if="selectedNotification.summary" class="p-3 bg-blue-50 dark:bg-blue-950/40 border-l-4 border-blue-500 rounded-r-lg text-sm text-surface-700 dark:text-surface-300 italic font-medium">
                {{ selectedNotification.summary }}
            </div>

            <div v-if="selectedNotification.thumbnailUrl" class="w-full max-h-64 rounded-lg overflow-hidden border border-surface flex items-center justify-center bg-surface-100">
                <img :src="selectedNotification.thumbnailUrl" class="object-cover w-full h-full" alt="detail-img" />
            </div>

            <div class="text-surface-800 dark:text-surface-100 leading-relaxed text-base whitespace-pre-line border-t border-surface pt-4">
                {{ selectedNotification.content }}
            </div>
        </div>
        <template #footer>
            <div class="flex justify-end pt-2 border-t border-surface">
                <Button label="Đóng lại" icon="pi pi-check" class="bg-blue-600 border-none hover:bg-blue-700 text-white" @click="displayDetailModal = false" />
            </div>
        </template>
    </Dialog>
</template>

<style scoped>
.line-clamp-1 {
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
.line-clamp-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
.line-clamp-3 {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
</style>