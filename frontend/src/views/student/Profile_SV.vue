<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

const toast = useToast();
const qrImageUrl = ref(null);
const isEditing = ref(false);

const profileData = ref({});

const editForm = ref({
    fullName: '',
    phone: '',
    gender: '',
    birthDate: null
});

const genders = ref([
    { label: 'Nam', value: 'MALE' },
    { label: 'Nữ', value: 'FEMALE' },
    { label: 'Khác', value: 'OTHER' }
]);

const startEdit = () => {
    editForm.value = {
        fullName: profileData.value.fullname || profileData.value.fullName,
        phone: profileData.value.phone,
        gender: profileData.value.gender,
        birthDate: profileData.value.birthDate ? new Date(profileData.value.birthDate) : null
    };
    isEditing.value = true;
};

const cancelEdit = () => {
    isEditing.value = false;
};

const fetchStudentProfile = async () => {
    const token = localStorage.getItem('token');
    if (!token) {
        alert('Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại!');
        return;
    }

    try {
        const response = await fetch('http://localhost:8080/student/profile', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            }
        });

        if (response.status === 200) {
            const data = await response.json();

            data.genderText = data.gender === 'MALE' ? 'Nam' : data.gender === 'FEMALE' ? 'Nữ' : data.gender === 'OTHER' ? 'Khác' : 'Chưa cập nhật';

            profileData.value = data;

            if (data.id) {
                await fetchQRCode(data.id, token);
            }
        } else if (response.status === 401) {
            alert('Tài khoản không hợp lệ hoặc chưa đăng nhập.');
        } else if (response.status === 404) {
            alert('Không tìm thấy dữ liệu hồ sơ sinh viên.');
        }
    } catch (error) {
        console.error('Lỗi trong quá trình kết nối đến máy chủ:', error);
    }
};

const fetchQRCode = async (studentId, token) => {
    try {
        const response = await fetch(`http://localhost:8080/student/${studentId}/qrcode`, {
            method: 'GET',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        if (response.ok) {
            const blob = await response.blob();
            qrImageUrl.value = URL.createObjectURL(blob);
        } else {
            console.error('Không thể tải mã QR');
        }
    } catch (error) {
        console.error('Lỗi khi tải mã QR:', error);
    }
};

const saveProfile = async () => {
    const token = localStorage.getItem('token');

    if (!token) {
        toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Bạn chưa đăng nhập!', life: 3000 });
        return;
    }

    try {
        // Chuẩn hóa format ngày sinh về yyyy-mm-dd
        let formattedDate = null;
        if (editForm.value.birthDate) {
            const d = new Date(editForm.value.birthDate);
            formattedDate = d.toLocaleDateString('en-CA');
        }

        const payload = {
            fullName: editForm.value.fullName,
            phone: editForm.value.phone,
            gender: editForm.value.gender,
            birthDate: formattedDate
        };

        const response = await fetch('http://localhost:8080/student/profile', {
            method: 'PUT',
            headers: {
                Authorization: `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (response.status === 403) {
            throw new Error('Bạn không có quyền thực hiện hành động này (403 Forbidden).');
        }

        // Bắt lỗi Validation từ backend
        if (!response.ok) {
            const err = await response.json().catch(() => ({}));
            throw new Error(err.message || 'Lỗi máy chủ: ' + response.status);
        }

        isEditing.value = false;
        toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã cập nhật thông tin cá nhân', life: 3000 });

        // Cập nhật lại dữ liệu đang hiển thị ngay lập tức
        fetchStudentProfile();
    } catch (error) {
        toast.add({ severity: 'error', summary: 'Thất bại', detail: error.message, life: 4000 });
    }
};

onMounted(() => {
    fetchStudentProfile();
});
</script>

<template>
    <Fluid>
        <div class="flex flex-col md:flex-row gap-8">
            <div class="md:w-1/4">
                <div class="card flex flex-col gap-4 items-center justify-center min-h-[200px]">
                    <div class="font-semibold text-xl">Mã QR Sinh Viên</div>

                    <div class="w-40 h-40 bg-white border border-gray-200 rounded-lg shadow-sm flex items-center justify-center text-gray-500 p-2">
                        <img v-if="qrImageUrl" :src="qrImageUrl" alt="QR Code" class="w-full h-full object-contain" />
                        <span v-else class="text-sm animate-pulse">Đang tải QR...</span>
                    </div>
                </div>
            </div>

            <div class="md:w-3/4">
                <div class="card flex flex-col gap-4">
                    <div class="font-semibold text-xl text-center">Thông tin cá nhân</div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="studentcode">Mã Sinh Viên</label>
                            <InputText id="studentcode" :value="profileData.studentCode" type="text" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="classcode">Mã Lớp</label>
                            <InputText id="classcode" :value="profileData.classCode" type="text" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="fullname">Họ và Tên</label>
                            <!-- Chế độ sửa -->
                            <InputText id="fullname" v-if="isEditing" v-model="editForm.fullName" />
                            <!-- Chế độ xem -->
                            <InputText id="fullname" v-else :value="profileData.fullname" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="email"> Email</label>
                            <InputText id="email" :value="profileData.email" type="text" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="phone">Số Điện Thoại</label>
                            <InputText id="phone" v-if="isEditing" v-model="editForm.phone" />
                            <InputText id="phone" v-else :value="profileData.phone" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 gap-2 w-full">
                            <label for="birthDate">Ngày Sinh</label>
                            <DatePicker id="birthDate" v-if="isEditing" v-model="editForm.birthDate" dateFormat="dd/mm/yy" showIcon fluid class="w-full" />
                            <InputText id="birthDate" v-else :value="profileData.birthDate" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full md:w-1/2">
                            <label for="gender">Giới Tính</label>
                            <Dropdown v-if="isEditing" v-model="editForm.gender" :options="genders" optionLabel="label" optionValue="value" class="w-full" placeholder="Chọn giới tính" />
                            <InputText id="gender" v-else :value="profileData.genderText" disabled />
                        </div>
                    </div>
                </div>

                <div class="flex justify-end gap-3 mt-5">
                    <Button v-if="!isEditing" label="Chỉnh sửa thông tin" icon="pi pi-user-edit" @click="startEdit" />
                    <template v-else>
                        <Button label="Hủy bỏ" icon="pi pi-times" severity="secondary" text @click="cancelEdit" />
                        <Button label="Lưu thay đổi" icon="pi pi-check" severity="success" @click="saveProfile" />
                    </template>
                </div>
            </div>
        </div>
    </Fluid>
</template>
