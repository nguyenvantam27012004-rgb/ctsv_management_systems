<script setup>
import { FilterMatchMode } from '@primevue/core/api';
import { useConfirm } from 'primevue/useconfirm';
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

const toast = useToast();
const confirm = useConfirm();

const userList = ref([]);
const formData = ref({});
const showDialog = ref(false);
const selectedUsers = ref([]);
const isSubmit = ref(false);
const totalRecords = ref(0);
const lazyParams = ref({ page: 0, rows: 10 });
const loadLazyData = async () => {
    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`http://localhost:8080/admin/staff/all_staff?page=${lazyParams.value.page}&size=${lazyParams.value.rows}`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });

        if (response.status === 401) {
            toast.add({ severity: 'error', summary: 'Hết phiên đăng nhập', detail: 'Vui lòng đăng nhập lại' });
            return;
        }
        const data = await response.json();
        userList.value = data.content;
        totalRecords.value = data.totalElements;
    } catch (error) {
        console.error(error);
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Không thể tải danh sách' });
    }
};

const onPage = (event) => {
    lazyParams.value = event;
    loadLazyData();
};

const filters = ref({
    global: { value: null, matchMode: FilterMatchMode.CONTAINS }
});

const genders = ref([
    { label: 'Nam', value: 'MALE' },
    { label: 'Nữ', value: 'FEMALE' },
    { label: 'Khác', value: 'OTHER' }
]);

onMounted(() => loadLazyData());
const getGenderLabel = (val) => genders.value.find((g) => g.value === val)?.label || val;

const formatToISO = (dateObj) => {
    if (!dateObj) return null;
    const d = new Date(dateObj.getTime() - dateObj.getTimezoneOffset() * 60000);
    return d.toISOString().split('T')[0];
};

function openNew() {
    formData.value = { gender: 'MALE' };
    isSubmit.value = false;
    showDialog.value = true;
}

function hideDialog() {
    showDialog.value = false;
    isSubmit.value = false;
}

async function saveUser() {
    isSubmit.value = true;

    if (!formData.value.username?.trim() || !formData.value.fullName?.trim() || !formData.value.email?.trim()) {
        return;
    }
    const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailPattern.test(formData.value.email.trim())) {
        toast.add({ severity: 'error', summary: 'Lỗi nhập liệu', detail: 'Định dạng Email không hợp lệ!', life: 4000 });
        return;
    }
    const payload = { ...formData.value };
    payload.birthDate = formatToISO(payload.birthDate);
    payload.studentId = formData.value.username;
     payload.username = formData.value.username;
 
    try {
        const token = localStorage.getItem('token');

        if (payload.id) {
            toast.add({ severity: 'info', summary: 'Thông báo', detail: 'Chức năng cập nhật đang được phát triển', life: 3000 });
            showDialog.value = false;
            return;
        }
        const response = await fetch('http://localhost:8080/admin/staff', {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });
        const data = await response.json();

        if (response.ok && data.status === 'success') {
            toast.add({ severity: 'success', summary: 'Thành công', detail: data.message || 'Tạo mới Tình nguyện viên thành công', life: 3000 });
            showDialog.value = false;

            lazyParams.value.page = 0;
            loadLazyData();
        } else {
            toast.add({ severity: 'error', summary: 'Lỗi', detail: data.message || 'Thêm mới thất bại', life: 4000 });
        }
    } catch (error) {
        console.error(error);
        toast.add({ severity: 'error', summary: 'Lỗi kết nối', detail: 'Không thể kết nối đến máy chủ', life: 3000 });
    }
}

function confirmDelete(data) {
    confirm.require({
        message: `Chắc chắn muốn xóa tài khoản [${data.user.username}] chứ?`,
        header: 'Xóa dữ liệu',
        icon: 'pi pi-info-circle',
        rejectLabel: 'Hủy',
        acceptLabel: 'Xóa luôn',
        acceptClass: 'p-button-danger',
        accept: async () => {
            const token = localStorage.getItem('token');
            try {
                const response = await fetch(`http://localhost:8080/admin/staff/delete/${data.user.id}`, {
                    method: 'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                });

                if (response.ok) {
                    toast.add({
                        severity: 'success',
                        summary: 'Đã xóa',
                        detail: 'Nhân viên đã được chuyển sang trạng thái ngưng hoạt động',
                        life: 3000
                    });
                    loadLazyData();
                } else {
                    const errorData = await response.json();
                    toast.add({
                        severity: 'error',
                        summary: 'Lỗi',
                        detail: errorData.message || 'Xóa thất bại',
                        life: 4000
                    });
                }
            } catch (error) {
                console.error('Lỗi khi xóa nhân viên:', error);
                toast.add({
                    severity: 'error',
                    summary: 'Lỗi kết nối',
                    detail: 'Không thể kết nối đến máy chủ',
                    life: 3000
                });
            }
        }
    });
}
</script>

<template>
    <div class="card p-6">
        <Toast />
        <ConfirmDialog />

        <div class="font-bold text-2xl mb-6 text-surface-900 dark:text-surface-0">Danh Sách Tình nguyện viên</div>

        <Toolbar class="mb-6 bg-surface-50 dark:bg-surface-900 p-4 rounded-xl border border-surface-200 dark:border-surface-700">
            <template #start>
                <div class="flex gap-2">
                    <Button label="Thêm mới" icon="pi pi-user-plus" severity="primary" @click="openNew" />
                    <Button v-if="selectedUsers.length" label="Xóa đã chọn" icon="pi pi-trash" severity="danger" outlined />
                </div>
            </template>
            <template #end>
                <IconField>
                    <InputIcon class="pi pi-search" />
                    <InputText v-model="filters['global'].value" placeholder="Gõ để tìm kiếm..." class="w-64" />
                </IconField>
            </template>
        </Toolbar>

        <DataTable :value="userList" :lazy="true" :paginator="true" :rows="lazyParams.rows" :totalRecords="totalRecords" :first="lazyParams.first" @page="onPage" dataKey="id" class="p-datatable-sm">
            <Column selectionMode="multiple" style="width: 3rem"></Column>
            <Column field="user.fullName" header="Họ và tên" sortable style="min-width: 16rem">
                <template #body="{ data }">
                    <div class="flex items-center gap-3">
                        <div class="flex flex-col">
                            <span class="font-semibold text-surface-900 dark:text-surface-0">{{ data.user.fullName }}</span>
                            <span class="text-sm text-surface-500">@{{ data.user.username }}</span>
                        </div>
                    </div>
                </template>
            </Column>
            <Column field="staffCode" header="Mã Staff" style="min-width: 10rem"></Column>
            <Column field="user.email" header="Email" style="min-width: 14rem">
                <template #body="{ data }">{{ data.user.email }}</template>
            </Column>
            <Column field="user.phone" header="SĐT" style="min-width: 10rem">
                <template #body="{ data }">{{ data.user.phone }}</template>
            </Column>
            <Column field="user.gender" header="Giới tính" style="min-width: 8rem">
                <template #body="{ data }">
                    <Tag :value="getGenderLabel(data.user.gender)" :severity="data.user.gender === 'MALE' ? 'info' : data.user.gender === 'FEMALE' ? 'danger' : 'secondary'" />
                </template>
            </Column>
            <Column field="user.birthDate" header="Ngày sinh" style="min-width: 10rem">
                <template #body="{ data }">
                    {{ data.user.birthDate ? data.user.birthDate.split('-').reverse().join('/') : '---' }}
                </template>
            </Column>
            <Column header="Thao tác" alignFrozen="right" frozen style="min-width: 8rem">
                <template #body="{ data }">
                    <div class="flex gap-2">
                        <Button icon="pi pi-trash" text rounded severity="danger" @click="confirmDelete(data)" />
                    </div>
                </template>
            </Column>
        </DataTable>

        <Dialog v-model:visible="showDialog" :style="{ width: '600px' }" :header="formData.id ? 'Sửa hồ sơ' : 'Tạo hồ sơ mới'" :modal="true" class="p-fluid">
            <Fluid class="grid grid-cols-12 gap-4 mt-2">
                <div class="col-span-12 md:col-span-6 flex flex-col gap-2">
                    <label for="username" class="font-medium">Mã sinh viên tình nguyện <span class="text-red-500">*</span></label>
                    <InputText id="username" v-model.trim="formData.username" :disabled="!!formData.id" :invalid="isSubmit && !formData.username" />
                </div>

                <div class="col-span-12 md:col-span-6 flex flex-col gap-2">
                    <label for="fullName" class="font-medium">Họ và tên <span class="text-red-500">*</span></label>
                    <InputText id="fullName" v-model.trim="formData.fullName" :invalid="isSubmit && !formData.fullName" />
                </div>

                <div class="col-span-12 flex flex-col gap-2">
                    <label for="email" class="font-medium">Email <span class="text-red-500">*</span></label>
                    <InputText id="email" type="email" v-model.trim="formData.email" :invalid="isSubmit && !formData.email" />
                </div>

                <div class="col-span-12 md:col-span-4 flex flex-col gap-2">
                    <label for="phone" class="font-medium">Số điện thoại</label>
                    <InputText id="phone" v-model.trim="formData.phone" />
                </div>

                <div class="col-span-12 md:col-span-4 flex flex-col gap-2">
                    <label for="gender" class="font-medium">Giới tính</label>
                    <Select id="gender" v-model="formData.gender" :options="genders" optionLabel="label" optionValue="value" />
                </div>

                <div class="col-span-12 md:col-span-4 flex flex-col gap-2">
                    <label for="birthDate" class="font-medium">Ngày sinh</label>
                    <DatePicker id="birthDate" v-model="formData.birthDate" dateFormat="dd/mm/yy" :showIcon="true" />
                </div>
            </Fluid>

            <template #footer>
                <div class="flex gap-2 justify-end mt-4">
                    <Button label="Hủy bỏ" icon="pi pi-times" severity="secondary" text @click="hideDialog" />
                    <Button label="Lưu" icon="pi pi-check" @click="saveUser" />
                </div>
            </template>
        </Dialog>
    </div>
</template>
