<script setup>
import { onMounted, ref } from 'vue';
const notifications = ref([]);
const layout = ref('list');
const options = ref(['list', 'grid']); 
const displayModal = ref(false);
const loading = ref(false);
const newNotification = ref({
    title: '',
    summary: '',
    content: '',
    thumbnail_url: ''
});
const errors = ref({
    title: '',
    content: ''
});
const serverError = ref(''); 
const deleteError = ref(''); 
const loadNotifications = async () => {
    try {
        deleteError.value = ''; 
        const token = localStorage.getItem('token'); 

        const response = await fetch('http://localhost:8080/admin/notifications', {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`, 
                'Content-Type': 'application/json'
            }
        });

        if (response.ok) {
            notifications.value = await response.json();
        } else {
            console.error('Không thể tải danh sách thông báo, Status:', response.status);
        }
    } catch (error) {
        console.error('Lỗi kết nối API lấy danh sách:', error);
    }
};

onMounted(() => {
    loadNotifications();
});
const openCreateModal = () => {
    newNotification.value = { title: '', summary: '', content: '', thumbnail_url: '' };
    errors.value = { title: '', content: '' };
    serverError.value = '';
    displayModal.value = true;
};
const handlePublish = async () => {
    errors.value.title = '';
    errors.value.content = '';
    serverError.value = '';
    let hasError = false;
    if (!newNotification.value.title || !newNotification.value.title.trim()) {
        errors.value.title = 'Tiêu đề thông báo không được để trống!';
        hasError = true;
    }
    if (!newNotification.value.content || !newNotification.value.content.trim()) {
        errors.value.content = 'Nội dung chi tiết không được để trống!';
        hasError = true;
    }
    if (hasError) return; 
    loading.value = true;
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
            await loadNotifications();
        } else {
            const errorData = await response.json().catch(() => null);
            if (errorData && errorData.message) {
                serverError.value = errorData.message;
            } else {
                serverError.value = 'Đăng tải thất bại. Vui lòng kiểm tra lại thông tin!';
            }
        }
    } catch (error) {
        console.error(error);
        serverError.value = 'Không thể kết nối tới máy chủ. Vui lòng thử lại sau!';
    } finally {
        loading.value = false;
    }
};
const deleteNotification = async (id) => {
    deleteError.value = '';

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/notifications/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.ok) {
            await loadNotifications();
        } else {
            const errorText = await response.text();
            deleteError.value = errorText || 'Xóa thông báo thất bại!';
            setTimeout(() => { deleteError.value = ''; }, 5000);
        }
    } catch (error) {
        console.error(error);
        deleteError.value = 'Không thể kết nối đến máy chủ để thực hiện lệnh xóa!';
        setTimeout(() => { deleteError.value = ''; }, 5000);
    }
};
</script>

<template>
    <div class="card p-4">
        <div class="flex justify-between items-center mb-4">
            <Button label="Thêm thông báo mới" icon="pi pi-plus" class="p-button-success" @click="openCreateModal" />
            <SelectButton v-model="layout" :options="options" :allowEmpty="false">
                <template #option="slotProps">
                    <i :class="slotProps.option === 'list' ? 'pi pi-bars' : 'pi pi-th-large'"></i>
                </template>
            </SelectButton>
        </div>

        <div v-if="deleteError" class="p-3 mb-4 bg-red-50 text-red-600 border border-red-200 rounded-md text-sm font-medium flex justify-between items-center animate-fade-in">
            <div class="flex items-center">
                <i class="pi pi-exclamation-triangle mr-2"></i>
                <span>Thao tác thất bại: {{ deleteError }}</span>
            </div>
            <button @click="deleteError = ''" class="text-red-400 hover:text-red-600 focus:outline-none">
                <i class="pi pi-times"></i>
            </button>
        </div>

        <DataView :value="notifications" :layout="layout" paginator :rows="6">
            <template #list="slotProps">
                <div class="flex flex-col w-full divide-y divide-surface">
                    <div v-for="(item, index) in slotProps.items" :key="index" class="flex flex-col md:flex-row items-center p-4 gap-4 w-full">
                        <img v-if="item.thumbnail_url" :src="item.thumbnail_url" :alt="item.title" class="w-full md:w-40 h-24 object-cover rounded-md" />
                        <div class="flex-1 min-w-0">
                            <h3 class="text-lg font-bold truncate text-surface-900">{{ item.title }}</h3>
                            <p class="text-sm text-surface-600 line-clamp-2 my-1">{{ item.summary }}</p>
                            <div class="text-xs text-surface-400 flex items-center gap-2 mt-2">
                                <span><i class="pi pi-user mr-1"></i>{{ item.createdByFullname || 'Hệ thống' }}</span>
                                <span>•</span>
                                <span><i class="pi pi-calendar mr-1"></i>{{ new Date(item.created_at).toLocaleString('vi-VN') }}</span>
                            </div>
                        </div>
                        <div class="flex flex-row md:flex-col gap-2">
                            <Button icon="pi pi-trash" severity="danger" text rounded @click="deleteNotification(item.id)" />
                        </div>
                    </div>
                </div>
            </template>

            <template #grid="slotProps">
                <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 w-full p-2">
                    <div v-for="(item, index) in slotProps.items" :key="index" class="border border-surface rounded-md p-3 flex flex-col bg-surface-card justify-between">
                        <div>
                            <img v-if="item.thumbnail_url" :src="item.thumbnail_url" :alt="item.title" class="w-full h-40 object-cover rounded-md mb-3" />
                            <h3 class="font-bold text-base line-clamp-2 text-surface-900 mb-1" style="min-height: 3rem;">{{ item.title }}</h3>
                            <p class="text-sm text-surface-600 line-clamp-2 mb-3">{{ item.summary }}</p>
                        </div>
                        <div>
                            <div class="text-xs text-surface-400 flex justify-between items-center border-t border-surface pt-3 mt-2">
                                <span>{{ item.createdByFullname || 'Hệ thống' }}</span>
                                <Button icon="pi pi-trash" severity="danger" text rounded @click="deleteNotification(item.id)" />
                            </div>
                        </div>
                    </div>
                </div>
            </template>
        </DataView>

        <Dialog v-model:visible="displayModal" header="Tạo Thông Báo Mới" :modal="true" class="w-full max-w-2xl" :closable="!loading">
            
            <div v-if="serverError" class="p-3 mb-3 bg-red-50 text-red-600 border border-red-200 rounded-md text-sm font-medium">
                <i class="pi pi-exclamation-triangle mr-2"></i> {{ serverError }}
            </div>

            <div class="flex flex-col gap-4">
                <div class="flex flex-col gap-1">
                    <label class="font-semibold text-sm">Tiêu đề thông báo <span class="text-red-500">*</span></label>
                    <InputText v-model="newNotification.title" placeholder="Nhập tiêu đề chính thức..." class="w-full p-2" :class="{'border-red-400': errors.title}" />
                    
                    <small v-if="errors.title" class="text-red-500 font-medium text-xs mt-0.5 ml-1 flex items-center">
                        <i class="pi pi-times-circle text-xs mr-1"></i> {{ errors.title }}
                    </small>
                </div>

                <div class="flex flex-col gap-1">
                    <label class="font-semibold text-sm">Đường dẫn ảnh nền (Thumbnail URL)</label>
                    <InputText v-model="newNotification.thumbnail_url" placeholder="https://example.com/image.jpg" class="w-full p-2" />
                </div>

                <div class="flex flex-col gap-1">
                    <label class="font-semibold text-sm">Mô tả tóm tắt ngắn (Summary)</label>
                    <InputText v-model="newNotification.summary" placeholder="Viết một câu tóm tắt nhanh (Nếu bỏ trống hệ thống tự cắt từ nội dung chính)" class="w-full p-2" />
                </div>

                <div class="flex flex-col gap-1">
                    <label class="font-semibold text-sm">Nội dung chi tiết văn bản <span class="text-red-500">*</span></label>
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
.animate-fade-in {
    animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(-5px); }
    to { opacity: 1; transform: translateY(0); }
}
</style>