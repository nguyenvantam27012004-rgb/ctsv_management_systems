<script setup>
import { onMounted, ref } from 'vue';

const notifications = ref([]);
const layout = ref('grid');
const options = ref(['list', 'grid']); 
const loading = ref(false);
const totalRecords = ref(0);  
const rowsPerPage = ref(6);   
const currentPage = ref(0);   
const selectedNotification = ref(null);

const loadNotifications = async (page = 0, size = 6) => {
    loading.value = true;
    try {
        const token = localStorage.getItem('token');
        if (!token) {
            console.error("Không tìm thấy mã Token đăng nhập hệ thống.");
            return;
        }
        const response = await fetch(`http://localhost:8080/student?page=${page}&size=${size}`, {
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
const openDetail = (notification) => {
    selectedNotification.value = notification;
    window.scrollTo({ top: 0, behavior: 'smooth' });
};
const backToList = () => {
    selectedNotification.value = null;
};

onMounted(() => {
    loadNotifications(currentPage.value, rowsPerPage.value);
});

function formatDate(dateStr) {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleString('vi-VN');
}
</script>

<template>
    <div class="card bg-white dark:bg-surface-900 p-6 rounded-xl border border-surface shadow-sm w-full">
        
        <!-- ================= XEM CHI TIẾT THÔNG BÁO================= -->
        <div v-if="selectedNotification" class="flex flex-col gap-6 animate-fade-in">
            <div class="flex items-center justify-between border-b border-surface pb-4">
                <span class="text-xs text-surface-400 font-medium">Bảng Tin & Thông Báo / Chi Tiết</span>
            </div>
            <h1 class="text-2xl md:text-3xl font-extrabold text-surface-900 dark:text-surface-0 leading-snug">
                {{ selectedNotification.title }}
            </h1>

            <div class="flex flex-wrap items-center gap-6 py-3 px-5 bg-surface-50 dark:bg-surface-800/60 rounded-xl border border-surface text-xs md:text-sm text-surface-600 dark:text-surface-300">
                <div class="flex items-center gap-2">
                    <i class="pi pi-user text-blue-600"></i>
                    <span>Nơi ban hành: <strong class="text-surface-900 dark:text-surface-0">{{ selectedNotification.createdByFullname || 'Ban quản trị' }}</strong></span>
                </div>
                <div class="flex items-center gap-2">
                    <i class="pi pi-calendar text-blue-600"></i>
                    <span>Ngày đăng: <strong class="text-surface-900 dark:text-surface-0">{{ formatDate(selectedNotification.created_at || selectedNotification.createdAt) }}</strong></span>
                </div>
            </div>
            <div v-if="selectedNotification.summary" class="p-4 bg-blue-50/70 dark:bg-blue-950/30 border-l-4 border-blue-600 rounded-r-xl text-sm md:text-base text-surface-800 dark:text-surface-200 italic leading-relaxed font-medium">
                {{ selectedNotification.summary }}
            </div>
            <div v-if="selectedNotification.thumbnailUrl || selectedNotification.thumbnail_url" class="w-full flex justify-center my-2">
                <img 
                    :src="selectedNotification.thumbnailUrl || selectedNotification.thumbnail_url" 
                    class="max-h-[500px] w-auto object-contain rounded-xl border border-surface shadow-sm" 
                    alt="detail-img" 
                />
            </div>
            <div class="article-body text-surface-800 dark:text-surface-100 text-base md:text-lg leading-relaxed border-t border-surface pt-6 whitespace-pre-line">
                {{ selectedNotification?.content?.replaceAll('\\n', '\n') }}
            </div>
            <div class="flex flex-col sm:flex-row justify-between items-center gap-4 pt-6 border-t border-surface mt-6">
                <span class="text-xs text-surface-400">Trường Đại Học Công Nghệ STU - Phòng Công Tác Sinh Viên</span>
                <Button 
                    label="Quay lại danh sách thông báo" 
                    icon="pi pi-arrow-left" 
                    class="bg-blue-600 hover:bg-blue-700 text-white border-none text-sm px-5 py-2.5"
                    @click="backToList" 
                />
            </div>
        </div>


        <!-- =================DANH SÁCH THÔNG BÁO ================= -->
        <div v-else>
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
                                    <img v-if="item.thumbnailUrl || item.thumbnail_url" :src="item.thumbnailUrl || item.thumbnail_url" class="object-cover w-full h-full" alt="thumbnail" />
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
                                        <span><i class="pi pi-calendar mr-1"></i> {{ formatDate(item.created_at || item.createdAt) }}</span>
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
                                        <img v-if="item.thumbnailUrl || item.thumbnail_url" :src="item.thumbnailUrl || item.thumbnail_url" class="object-cover w-full h-full" alt="thumbnail" />
                                        <i v-else class="pi pi-image text-surface-400 text-4xl"></i>
                                    </div>
                                    <div class="font-bold text-base text-surface-900 dark:text-surface-0 line-clamp-2 mb-1 hover:text-blue-600">{{ item.title }}</div>
                                    <div class="text-xs text-surface-500 line-clamp-3 leading-relaxed">{{ item.summary }}</div>
                                </div>
                                
                                <div class="border-t border-surface pt-3 flex flex-col gap-1 text-xs text-surface-400">
                                    <span><i class="pi pi-calendar mr-1"></i> {{ formatDate(item.created_at || item.createdAt) }}</span>
                                    <span><i class="pi pi-user text-blue-400 mr-1"></i> Đăng bởi: <b class="text-surface-700 dark:text-surface-200">{{ item.createdByFullname || 'Ban quản trị' }}</b></span>
                                </div>
                            </div>
                        </div>
                    </div>
                </template>
            </DataView>
        </div>
    </div>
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
.article-body {
    word-break: break-word;
    text-align: justify;
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(6px); }
    to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in {
    animation: fadeIn 0.25s ease-in-out;
}
</style>