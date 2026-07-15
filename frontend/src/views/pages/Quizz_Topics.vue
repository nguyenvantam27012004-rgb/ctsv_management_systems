<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

onMounted(() => {
    fetchTopicsFromBackend();
});

const totalRecords = ref(0);
const loading = ref(false);
const lazyParams = ref({ page: 0, rows: 10 });

const toast = useToast();
const dt = ref();
const topics = ref([]);
const topicDialog = ref(false);
const deleteTopicDialog = ref(false);
const Topic = ref({});
const submitted = ref(false);

// Chuyển trang (Pagination)
const onPage = (event) => {
    lazyParams.value = event;
    fetchTopicsFromBackend();
};

// Gọi API GET /list[cite: 1]
const fetchTopicsFromBackend = async () => {
    const token = localStorage.getItem('token');

    if (!token) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Phiên làm việc hết hạn. Vui lòng đăng nhập lại!', life: 4000 });
        return;
    }
    loading.value = true;

    try {
        const page = lazyParams.value.page;
        const size = lazyParams.value.rows;

        // Trỏ đến endpoint lấy danh sách có phân trang[cite: 1]
        const url = `http://localhost:8080/admin/topics/list?page=${page}&size=${size}`;

        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.status === 200) {
            const data = await response.json();
            // Lấy danh sách từ data.content của đối tượng Page<QuizTopic>
            topics.value = data.content || data.data || data;
            totalRecords.value = data.totalElements || topics.value.length;
        } else if (response.status === 403) {
            toast.add({ severity: 'error', summary: 'Từ chối', detail: 'Bạn không có quyền truy cập chức năng Admin này.', life: 4000 });
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể lấy dữ liệu chuyên đề.', life: 3000 });
        }
    } catch (error) {
        console.error('Lỗi kết nối API:', error);
        toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể kết nối đến máy chủ Back-end.', life: 3000 });
    } finally {
        loading.value = false;
    }
};

function openNew() {
    Topic.value = {};
    submitted.value = false;
    topicDialog.value = true;
}

function hideDialog() {
    topicDialog.value = false;
    submitted.value = false;
}

// Xử lý Thêm mới (POST) và Cập nhật (PUT)[cite: 1]
async function saveTopic() {
    submitted.value = true;
    const isUpdate = !!Topic.value.id;

    // Validate bắt buộc
    if (!Topic.value.topicName || Topic.value.topicName.trim() === '') {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Vui lòng nhập tên chuyên đề.', life: 3000 });
        return;
    }

    const token = localStorage.getItem('token');

    // Payload khớp với TopicRequest (dùng cho Create) và Map<String, String> (dùng cho Update)[cite: 1, 2]
    const topicPayload = {
        topicName: Topic.value.topicName
    };

    try {
        // Cấu hình URL tùy thuộc vào hành động (Thêm hoặc Sửa)[cite: 1]
        const url = isUpdate ? `http://localhost:8080/admin/topics/update/${Topic.value.id}` : 'http://localhost:8080/admin/topics/create';
        const method = isUpdate ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(topicPayload)
        });

        if (response.ok) {
            toast.add({
                severity: 'success',
                summary: 'Thành công',
                detail: isUpdate ? 'Cập nhật chuyên đề thành công!' : 'Thêm mới chuyên đề thành công!',
                life: 3000
            });

            // Tải lại bảng sau khi lưu thành công
            fetchTopicsFromBackend();

            topicDialog.value = false;
            Topic.value = {};
            submitted.value = false;
        } else {
            toast.add({
                severity: 'error',
                summary: 'Thất bại',
                detail: 'Không thể lưu thông tin chuyên đề.',
                life: 4000
            });
        }
    } catch (error) {
        console.error('Lỗi lưu thông tin chuyên đề:', error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ hệ thống.', life: 3000 });
    }
}

// Mở form chỉnh sửa
function editTopic(topicData) {
    // Clone object để không ảnh hưởng dữ liệu thật trên bảng khi chưa nhấn lưu
    Topic.value = { ...topicData };
    topicDialog.value = true;
}

// Mở popup xác nhận xóa
function confirmDeleteTopic(topicData) {
    Topic.value = topicData;
    deleteTopicDialog.value = true;
}

// Gọi API DELETE /delete/{id}[cite: 1]
async function deleteTopic() {
    const token = localStorage.getItem('token');
    const targetId = Topic.value.id;

    try {
        const response = await fetch(`http://localhost:8080/admin/topics/delete/${targetId}`, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const message = await response.text();

            topics.value = topics.value.filter((item) => item.id !== Topic.value.id);
            deleteTopicDialog.value = false;
            Topic.value = {};

            fetchTopicsFromBackend();
            toast.add({ severity: 'success', summary: 'Thành công', detail: message, life: 3000 });
        } else {
            toast.add({ severity: 'error', summary: 'Thất bại', detail: 'Không thể thực hiện xóa chuyên đề này.', life: 3000 });
        }
    } catch (error) {
        console.error('Lỗi xóa chuyên đề:', error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Mất kết nối máy chủ hệ thống.', life: 3000 });
    }
}
</script>

<template>
    <div>
        <Toast />
        <div class="card">
            <Toolbar class="mb-6">
                <template #start>
                    <Button label="Thêm mới" icon="pi pi-plus" severity="secondary" class="mr-2" @click="openNew" />
                </template>
            </Toolbar>

            <!-- Bảng dữ liệu chuyên đề -->
            <DataTable
                ref="dt"
                :value="topics"
                dataKey="id"
                :paginator="true"
                :rows="10"
                :lazy="true"
                :totalRecords="totalRecords"
                :loading="loading"
                @page="onPage"
                paginatorTemplate="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink CurrentPageReport RowsPerPageDropdown"
                :rowsPerPageOptions="[5, 10, 25]"
                currentPageReportTemplate="Hiển thị từ {first} đến {last} trên tổng số {totalRecords} chuyên đề"
            >
                <template #header>
                    <div class="flex flex-wrap gap-2 items-center justify-between">
                        <h4 class="m-0">Danh sách Chuyên Đề</h4>
                    </div>
                </template>

                <Column field="id" header="ID Chuyên Đề" sortable style="min-width: 8rem"></Column>
                <Column field="topicName" header="Tên Chuyên Đề" sortable style="min-width: 14rem"></Column>

                <!-- Cột Hành Động -->
                <Column :exportable="false" header="Thao Tác" style="min-width: 10rem">
                    <template #body="slotProps">
                        <div class="flex items-center gap-2">
                            <Button icon="pi pi-pencil" outlined rounded severity="success" class="!m-0" @click="editTopic(slotProps.data)" v-tooltip.top="'Chỉnh sửa'" />
                            <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteTopic(slotProps.data)" v-tooltip.top="'Xóa'" />
                        </div>
                    </template>
                </Column>
            </DataTable>
        </div>

        <!-- Popup Thêm/Sửa Chuyên Đề -->
        <Dialog v-model:visible="topicDialog" :style="{ width: '500px' }" :header="Topic.id ? 'Sửa Chuyên Đề' : 'Thêm Chuyên Đề Mới'" :modal="true">
            <div class="flex flex-col gap-4 mt-2">
                <div class="flex flex-col gap-2">
                    <label for="topicName" class="font-bold">Tên Chuyên Đề <span class="text-red-500">*</span></label>
                    <InputText id="topicName" v-model.trim="Topic.topicName" required="true" autofocus :invalid="submitted && !Topic.topicName" placeholder="Nhập tên chuyên đề..." />
                    <small v-if="submitted && !Topic.topicName" class="text-red-500">Vui lòng nhập tên chuyên đề.</small>
                </div>
            </div>

            <template #footer>
                <Button label="Hủy" icon="pi pi-times" text @click="hideDialog" severity="secondary" />
                <Button label="Lưu" icon="pi pi-check" @click="saveTopic" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteTopicDialog" :style="{ width: '450px' }" header="Xác nhận" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-red-500 text-3xl!" />
                <span v-if="Topic"
                    >Bạn có chắc chắn muốn xóa chuyên đề <b>{{ Topic.topicName }}</b> không?</span
                >
            </div>
            <template #footer>
                <Button label="Không" icon="pi pi-times" text @click="deleteTopicDialog = false" severity="secondary" />
                <Button label="Có" icon="pi pi-check" @click="deleteTopic" severity="danger" />
            </template>
        </Dialog>
    </div>
</template>
