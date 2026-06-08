<script setup>
import { ref, onMounted } from 'vue';
const profileData = ref({
    studentCode: '',
    classCode: '',
    academicStatus: '',
    email: '',
    fullname: '',
    phone: '',
    gender: '',
    birthDate: ''
});
const fetchStudentProfile = async () => {
    const token = localStorage.getItem("token");
    if (!token) {
        alert("Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại!");
        return;
    }
    try {
        const response = await fetch("http://localhost:8080/api/student/profile", {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}` 
            }
        });

        if (response.status === 200) {
            const data = await response.json();
            data.academicStatus = data.academicStatus === "STUDYING" ? "Đang học" : data.academicStatus;
            data.gender = data.gender === "MALE" ? "Nam" : (data.gender === "FEMALE" ? "Nữ" : (data.gender === "OTHER" ? "Khác" : data.gender));
            profileData.value = data;
        } else if (response.status === 401) {
            alert("Tài khoản không hợp lệ hoặc chưa đăng nhập.");
        } else if (response.status === 404) {
            alert("Không tìm thấy dữ liệu hồ sơ sinh viên.");
        }
    } catch (error) {
        console.error("Lỗi trong quá trình kết nối đến máy chủ:", error);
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
                    <div class="font-semibold text-xl">Avatar</div>
                    <div class="w-32 h-32 bg-gray-200 rounded-full flex items-center justify-center text-gray-500">
                        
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
                            <InputText id="fullname" :value="profileData.fullname" type="text" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="email">Email Address</label>
                            <InputText id="email" :value="profileData.email" type="text" disabled />
                        </div>
                    </div>
                    
                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="phone">Phone Number</label>
                            <InputText id="phone" :value="profileData.phone" type="text" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="birthDate">Birth Date</label>
                            <InputText id="birthDate" :value="profileData.birthDate" type="text" disabled />
                        </div>
                    </div>

                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="gender">Gender</label>
                            <InputText id="gender" :value="profileData.gender" type="text" disabled />
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="academicStatus">Academic Status</label>
                            <InputText id="academicStatus" :value="profileData.academicStatus" type="text" disabled />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </Fluid>
</template>
