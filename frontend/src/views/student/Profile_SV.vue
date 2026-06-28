<script setup>
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';
const toast = useToast();
const qrImageUrl = ref(null);
const isEditing = ref(false);

const editForm = ref({
    fullName: '',
    phone: '',
    gender: '',
    birthDate: ''
});

const startEdit = () => {
    editForm.value = { ...profileData.value };
    isEditing.value = true;
};

const cancelEdit = () => {
    isEditing.value = false;
};
const profileData = ref({});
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
            console.log('Dữ liệu Profile:', data);
            data.academicStatus = data.academicStatus === 'STUDYING' ? 'Đang học' : data.academicStatus;
            data.gender = data.gender === 'MALE' ? 'Nam' : data.gender === 'FEMALE' ? 'Nữ' : data.gender === 'OTHER' ? 'Khác' : data.gender;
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
            // Chuyển dữ liệu binary (ảnh) thành Blob
            const blob = await response.blob();
            // Tạo một đường dẫn URL tạm thời từ Blob để gán vào thẻ <img>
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
  console.log("Token đang gửi:", token);

  if (!token) {
    toast.add({ severity: 'error', summary: 'Lỗi', detail: 'Bạn chưa đăng nhập!', life: 3000 });
    return;
  }

  try {
    const payload = {
        fullName: editForm.value.fullName,
        phone: editForm.value.phone,
        gender: editForm.value.gender,
        birthDate: editForm.value.birthDate
    };

    const response = await fetch('http://localhost:8080/api/students', {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    });

    if (response.status === 403) {
      throw new Error("Bạn không có quyền thực hiện hành động này (403 Forbidden).");
    }

    if (!response.ok) throw new Error("Lỗi máy chủ: " + response.status);

    isEditing.value = false;
    Object.assign(profile.value, payload);
    toast.add({ severity: 'success', summary: 'Thành công', detail: 'Đã cập nhật', life: 3000 });

  } catch (error) {
    toast.add({ severity: 'error', summary: 'Lỗi', detail: error.message, life: 4000 });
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
                    <div class="font-semibold text-xl text-center">Personal Information</div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="studentcode">Student Code</label>
                            <InputText id="studentcode" :value="profileData.studentCode" type="text" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="classcode">Class Code</label>
                            <InputText id="classcode" :value="profileData.classCode" type="text" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="fullname">Full Name</label>
                            <InputText id="fullname" v-model="profileData.fullname" :disabled="!isEditing" />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="email">Email Address</label>
                            <InputText id="email" :value="profileData.email" type="text" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="phone">Phone Number</label>
                            <InputText id="phone" v-model="profileData.phone" :disabled="!isEditing" />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="birthDate">Birth Date</label>
                            <InputText id="birthDate" v-model="profileData.birthDate" :disabled="!isEditing" />
                        </div>

                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="gender">Gender</label>
                            <InputText id="gender" v-model="profileData.gender" :disabled="!isEditing" />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="academicStatus">Academic Status</label>
                            <InputText id="academicStatus" :value="profileData.academicStatus" type="text" disabled  />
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
