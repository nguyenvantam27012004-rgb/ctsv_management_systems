<script setup>
import { ref, onMounted } from 'vue';
import { useToast } from 'primevue/usetoast';
import { useConfirm } from 'primevue/useconfirm';
import { FilterMatchMode } from '@primevue/core/api';

const toast = useToast();
const confirm = useConfirm();

const userList = ref([]);
const formData = ref({});
const showDialog = ref(false);
const selectedUsers = ref([]);
const isSubmit = ref(false);

const filters = ref({
    global: { value: null, matchMode: FilterMatchMode.CONTAINS }
});

const genders = ref([
    { label: 'Nam', value: 'MALE' },
    { label: 'Nữ', value: 'FEMALE' },
    { label: 'Khác', value: 'OTHER' }
]);

// Data fake mô phỏng JSON từ API trả về
onMounted(() => {
    userList.value = [
        { id: 1, username: 'tuan.dinh',msvtn:'Dh52201784' ,email: 'tuandh@gmail.com', fullName: 'Đinh Hoàng Tuấn', phone: '0987123456', gender: 'MALE', birthDate: '1998-05-12' },
        { id: 2, username: 'ngoc_tran22', msvtn:'Dh52201785', email: 'ngoctran.dev@yahoo.com', fullName: 'Trần Bích Ngọc', phone: '0909998877', gender: 'FEMALE', birthDate: '2000-11-25' },
        { id: 3, username: 'haile_99', msvtn:'Dh52201786', email: 'hai.le@company.vn', fullName: 'Lê Thanh Hải', phone: '0933445566', gender: 'OTHER', birthDate: '1995-02-08' }
    ];
});


const getGenderLabel = (val) => genders.value.find(g => g.value === val)?.label || val;


const parseToDateObj = (dateStr) => dateStr ? new Date(dateStr) : null;
const formatToISO = (dateObj) => {
    if (!dateObj) return null;
    const d = new Date(dateObj.getTime() - (dateObj.getTimezoneOffset() * 60000));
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

function editUser(data) {
    formData.value = { ...data };
    formData.value.birthDate = parseToDateObj(data.birthDate);
    showDialog.value = true;
}

function saveUser() {
    isSubmit.value = true;
    if (!formData.value.username?.trim() || !formData.value.fullName?.trim() || !formData.value.email?.trim()) {
        return;
    }

    const payload = { ...formData.value };
    payload.birthDate = formatToISO(payload.birthDate);

    if (payload.id) {
        const idx = userList.value.findIndex(u => u.id === payload.id);
        userList.value[idx] = payload;
        toast.add({ severity: 'success', summary: 'Ngon lành', detail: 'Đã cập nhật thông tin', life: 3000 });
    } else {
        payload.id = Date.now();
        userList.value.unshift(payload);
        toast.add({ severity: 'success', summary: 'Ngon lành', detail: 'Tạo user mới thành công', life: 3000 });
    }

    showDialog.value = false;
}

function confirmDelete(data) {
    confirm.require({
        message: `Chắc chắn muốn xóa tài khoản [${data.username}] chứ?`,
        header: 'Xóa dữ liệu',
        icon: 'pi pi-info-circle',
        rejectLabel: 'Hủy',
        acceptLabel: 'Xóa luôn',
        acceptClass: 'p-button-danger',
        accept: () => {
            userList.value = userList.value.filter(u => u.id !== data.id);
            toast.add({ severity: 'success', summary: 'Đã xóa', detail: 'Dữ liệu đã bốc hơi', life: 3000 });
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

        <DataTable :value="userList" v-model:selection="selectedUsers" dataKey="id" :paginator="true" :rows="10" :filters="filters" class="p-datatable-sm">
            <Column selectionMode="multiple" style="width: 3rem"></Column>

            <Column field="fullName" header="Họ và tên" sortable style="min-width: 16rem">
                <template #body="{ data }">
                    <div class="flex items-center gap-3">
                        <div class="flex flex-col">
                            <span class="font-semibold text-surface-900 dark:text-surface-0">{{ data.fullName }}</span>
                            <span class="text-sm text-surface-500">@{{ data.username }}</span>
                        </div>
                    </div>
                </template>
            </Column>
            <Column field="msvtn" header="Mã sinh viên" style="min-width: 14rem"></Column>
            <Column field="email" header="Email" style="min-width: 14rem"></Column>
            <Column field="phone" header="SĐT" style="min-width: 10rem"></Column>

            <Column field="gender" header="Giới tính" style="min-width: 8rem">
                <template #body="{ data }">
                    <Tag :value="getGenderLabel(data.gender)" :severity="data.gender === 'MALE' ? 'info' : data.gender === 'FEMALE' ? 'danger' : 'secondary'" />
                </template>
            </Column>

            <Column field="birthDate" header="Ngày sinh" style="min-width: 10rem">
                <template #body="{ data }">
                    {{ data.birthDate ? data.birthDate.split('-').reverse().join('/') : '---' }}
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
