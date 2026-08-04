<script setup>
import { onMounted, ref } from 'vue';
import { useToast } from 'primevue/usetoast';

const toast = useToast();

const notifications = ref([]);
const layout = ref('list');
const options = ref(['list', 'grid']); 
const displayModal = ref(false);
const loading = ref(false);
const totalRecords = ref(0);
const rowsPerPage = ref(6);
const currentPage = ref(0);

const newNotification = ref({
    title: '',
    summary: '',
    content: '',
    thumbnailUrl: '' 
});

const errors = ref({
    title: '',
    content: ''
});

const serverError = ref(''); 
const deleteError = ref(''); 
const loadNotifications = async (page = 0, size = 6) => {
    try {
        deleteError.value = ''; 
        const token = localStorage.getItem('token'); 

        const response = await fetch(`http://localhost:8080/admin/notifications?page=${page}&size=${size}`, {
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
            console.error('Không thể tải danh sách thông báo, Status:', response.status);
        }
    } catch (error) {
        console.error('Lỗi kết nối API lấy danh sách:', error);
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
const uploadLoading = ref(false);

const handleThumbnailUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    uploadLoading.value = true;
    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/api/files/upload', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` },
            body: formData
        });
        const result = await response.json();
        if (response.ok && result.status === 'success') {
            newNotification.value.thumbnailUrl = result.fileUrl;
            toast.add({ severity: 'success', summary: 'Thành công', detail: 'Tải Thumbnail thành công!', life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: result.message || 'Lỗi tải ảnh', life: 3000 });
        }
    } catch (e) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Lỗi kết nối máy chủ', life: 3000 });
    } finally {
        uploadLoading.value = false;
    }
};

const openCreateModal = () => {
    newNotification.value = { title: '', summary: '', content: '', thumbnailUrl: '' };
    errors.value = { title: '', content: '' };
    serverError.value = '';
    displayModal.value = true;
};

const validateForm = () => {
    let isValid = true;
    if (!newNotification.value.title.trim()) {
        errors.value.title = 'Tiêu đề thông báo không được để trống!';
        isValid = false;
    } else {
        errors.value.title = '';
    }

    if (!newNotification.value.content.trim()) {
        errors.value.content = 'Nội dung chi tiết văn bản không được để trống!';
        isValid = false;
    } else {
        errors.value.content = '';
    }
    return isValid;
};

const handlePublish = async () => {
    if (!validateForm()) return;
    
    loading.value = true;
    serverError.value = '';

    try {
        const token = localStorage.getItem('token');
        const response = await fetch('http://localhost:8080/admin/notifications', {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(newNotification.value)
        });

        if (response.ok) {
            displayModal.value = false;
            currentPage.value = 0;
            await loadNotifications(0, rowsPerPage.value);
        } else {
            const errorText = await response.text();
            serverError.value = errorText || 'Đăng tải thông báo thất bại. Vui lòng kiểm tra lại.';
        }
    } catch (err) {
        serverError.value = 'Lỗi kết nối máy chủ. Vui lòng thử lại sau.';
        console.error(err);
    } finally {
        loading.value = false;
    }
};

const handleDelete = async (id) => {
    if (!confirm("Bạn có chắc chắn muốn xóa văn bản thông báo này khỏi hệ thống không?")) {
        return;
    }

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/notifications/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });

        if (response.ok) {
            await loadNotifications(currentPage.value, rowsPerPage.value);
        } else {
            const errorText = await response.text();
            deleteError.value = errorText || 'Xóa thông báo thất bại.';
        }
    } catch (error) {
        deleteError.value = 'Lỗi hệ thống khi gửi yêu cầu xóa.';
        console.error(error);
    }
};

function formatDate(dateStr) {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleString('vi-VN');
}
</script>

<template>
    <div class="card bg-white dark:bg-surface-900 p-6 rounded-xl border border-surface shadow-sm w-full">
        
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 border-b border-surface pb-4">
            <div>
                <div class="font-bold text-xl text-surface-900 dark:text-surface-0 flex items-center">
                    <i class="pi pi-folder-open mr-3 text-blue-600 text-2xl"></i>
                    QUẢN LÝ THÔNG BÁO VÀ TIN TỨC
                </div>
                <p class="text-xs text-surface-500 mt-1 dark:text-surface-400">Xem danh sách, cập nhật tin tức hoặc tạo văn bản thông báo mới gửi tới toàn bộ sinh viên.</p>
            </div>
            
            <div class="flex gap-3 justify-end w-full sm:w-auto">
                <Button label="Tạo thông báo mới" icon="pi pi-plus" class="bg-blue-600 text-white border-none text-sm px-4 py-2 hover:bg-blue-700" @click="openCreateModal" />
                <SelectButton v-model="layout" :options="options" :allowEmpty="false">
                    <template #option="{ option }">
                        <i :class="[option === 'list' ? 'pi pi-bars' : 'pi pi-table']" />
                    </template>
                </SelectButton>
            </div>
        </div>

        <Message v-if="deleteError" severity="error" class="mb-4" closure>{{ deleteError }}</Message>

        <DataView 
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
                        <div class="flex flex-col md:flex-row p-4 gap-6 items-start" :class="{ 'border-t border-surface': index !== 0 }">
                            
                            <div class="w-full md:w-40 h-24 bg-surface-100 dark:bg-surface-800 rounded-lg flex items-center justify-center shrink-0 overflow-hidden border border-surface">
                                <img v-if="item.thumbnailUrl || item.thumbnail_url" :src="item.thumbnailUrl || item.thumbnail_url" class="object-cover w-full h-full" alt="thumbnail" />
                                <i v-else class="pi pi-image text-surface-400 text-2xl"></i>
                            </div>
                            
                            <div class="flex flex-col justify-between flex-1 gap-2">
                                <div>
                                    <div class="text-base font-bold text-surface-900 dark:text-surface-0">{{ item.title }}</div>
                                    <div class="text-xs text-surface-600 dark:text-surface-400 mt-1 line-clamp-2 leading-relaxed">{{ item.summary }}</div>
                                </div>
                                
                                <div class="flex flex-wrap items-center gap-4 text-xs text-surface-400 mt-1">
                                    <span><i class="pi pi-calendar mr-1"></i> Ngày tạo: {{ formatDate(item.created_at) }}</span>
                                    <span><i class="pi pi-user mr-1"></i> Người đăng: <b class="text-surface-700 dark:text-surface-200">{{ item.createdByFullname || 'Hệ thống' }}</b></span>
                                </div>
                            </div>

                            <div class="flex md:flex-col gap-2 w-full md:w-auto shrink-0 mt-3 md:mt-0 justify-end">
                                <Button icon="pi pi-trash" severity="danger" text class="hover:bg-red-50 dark:hover:bg-red-950/30 p-2" @click="handleDelete(item.id)" />
                            </div>
                        </div>
                    </div>
                </div>
            </template>

            <template #grid="slotProps">
                <div class="grid grid-cols-12 gap-4 p-2">
                    <div v-for="(item, index) in slotProps.items" :key="index" class="col-span-12 sm:col-span-6 lg:col-span-4">
                        <div class="p-4 border border-surface-200 dark:border-surface-700 bg-surface-0 dark:bg-surface-900 rounded-xl h-full flex flex-col justify-between gap-4 shadow-sm">
                            <div>
                                <div class="w-full h-36 bg-surface-100 dark:bg-surface-800 rounded-lg flex items-center justify-center overflow-hidden border border-surface mb-3">
                                    <img v-if="item.thumbnailUrl || item.thumbnail_url" :src="item.thumbnailUrl || item.thumbnail_url" class="object-cover w-full h-full" alt="thumbnail" />
                                    <i v-else class="pi pi-image text-surface-400 text-3xl"></i>
                                </div>
                                <div class="font-bold text-sm text-surface-900 dark:text-surface-0 line-clamp-2 mb-1">{{ item.title }}</div>
                                <div class="text-xs text-surface-500 line-clamp-3 leading-relaxed">{{ item.summary }}</div>
                            </div>
                            
                            <div class="border-t border-surface pt-3 flex items-center justify-between">
                                <div class="flex flex-col gap-0.5 text-[11px] text-surface-400">
                                    <span><i class="pi pi-calendar mr-0.5"></i> {{ formatDate(item.created_at) }}</span>
                                    <span><i class="pi pi-user mr-0.5"></i> {{ item.createdByFullname || 'Hệ thống' }}</span>
                                </div>
                                <Button icon="pi pi-trash" severity="danger" text class="hover:bg-red-50 dark:hover:bg-red-950/20" @click="handleDelete(item.id)" />
                            </div>
                        </div>
                    </div>
                </div>
            </template>
        </DataView>

        <Dialog v-model:visible="displayModal" :modal="true" header="Biểu Mẫu Phát Hành Thông Báo Mới" style="width: 650px" :breakpoints="{ '960px': '80vw', '641px': '95vw' }">
            <Message v-if="serverError" severity="error" class="mb-3">{{ serverError }}</Message>

            <div class="flex flex-col gap-4 mt-2">
                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Tiêu đề thông báo <span class="text-red-500">*</span></label>
                    <InputText v-model="newNotification.title" placeholder="Nhập tiêu đề tóm lược của văn bản..." class="w-full p-2" :class="{'border-red-400': errors.title}" />
                    <small v-if="errors.title" class="text-red-500 font-medium text-xs mt-0.5 ml-1 flex items-center">
                        <i class="pi pi-times-circle text-xs mr-1"></i> {{ errors.title }}
                    </small>
                </div>

                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Hình ảnh Banner </label>
                    <div class="flex gap-2 items-center">
                        <input type="file" accept="image/png, image/jpeg" @change="handleThumbnailUpload" class="w-full text-xs text-gray-600 file:cursor-pointer file:mr-3 file:py-1.5 file:px-4 file:rounded-md file:border-0 file:font-bold file:bg-blue-100 file:text-blue-700 hover:file:bg-blue-200 transition-colors border border-gray-300 rounded p-1" :disabled="uploadLoading" />
                    </div>
                    <small v-if="uploadLoading" class="text-blue-500"><i class="pi pi-spin pi-spinner mr-1"></i>Đang xử lý ảnh...</small>
                </div>

                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Tóm tắt ngắn</label>
                    <InputText v-model="newNotification.summary" placeholder="Nhập mô tả ngắn gọn (Nếu bỏ trống hệ thống sẽ tự cắt 150 ký tự đầu nội dung)..." class="w-full p-2" />
                </div>

                <div class="flex flex-col gap-1 w-full">
                    <label class="text-sm font-semibold text-surface-700 dark:text-surface-300">Nội dung chi tiết văn bản <span class="text-red-500">*</span></label>
                    <Textarea v-model="newNotification.content" placeholder="Nhập toàn bộ nội dung văn bản thông báo tại đây..." rows="5" class="w-full p-2 resize-none" :class="{'border-red-400': errors.content}" />
                    <small v-if="errors.content" class="text-red-500 font-medium text-xs mt-0.5 ml-1 flex items-center">
                        <i class="pi pi-times-circle text-xs mr-1"></i> {{ errors.content }}
                    </small>
                </div>
            </div>

            <template #footer>
                <div class="flex justify-end gap-2 mt-4 pt-2 border-t border-surface">
                    <Button label="Hủy" icon="pi pi-times" text severity="secondary" @click="displayModal = false" :disabled="loading" />
                    <Button label="Đăng tải lên hệ thống" icon="pi pi-cloud-upload" class="bg-blue-600 text-white border-none hover:bg-blue-700" @click="handlePublish" :loading="loading" />
                </div>
            </template>
        </Dialog>
    </div>
</template>

<style scoped>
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