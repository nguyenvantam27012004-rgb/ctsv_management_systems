<template>
    <div id="features" v-animateonscroll="{ enterClass: 'animate-fadein animate-duration-1000' }"class="py-16 w-full px-4 lg:px-10"
    >
        <div id="features" class="py-16 w-full px-4 lg:px-10">
            <!-- Đề mục bọc khung Kính mờ rõ chữ -->
            <div class="text-center mb-12 max-w-2xl mx-auto p-6 rounded-2xl bg-slate-900/60 backdrop-blur-md border border-white/10">
                <h2 class="text-3xl md:text-4xl font-black text-white tracking-wide mb-2 drop-shadow-md" style="color: #ffffff !important;">
                    Dịch vụ Sinh viên STU
                </h2>
                <p class="text-slate-300 text-base">Các tiện ích trực tuyến dành cho sinh viên</p>
            </div>

            <div class="grid grid-cols-12 gap-6">
                <div 
                    v-for="(feature, i) in features" 
                    :key="i"
                    class="col-span-12 md:col-span-6 lg:col-span-4"
                >
                    <!-- Thẻ kính sáng đồng bộ -->
                    <div class="p-8 bg-white/90 backdrop-blur-lg border border-white/60 rounded-2xl h-full shadow-lg hover:shadow-2xl hover:-translate-y-1 transition-all duration-300 flex flex-col justify-start">
                        <div class="flex items-center justify-center bg-blue-600/10 mb-6 w-14 h-14 rounded-xl">
                            <i :class="['pi text-2xl text-blue-700', feature.icon]"></i>
                        </div>
                        <h3 class="mb-3 text-xl font-bold text-slate-900">{{ feature.title }}</h3>
                        <p class="text-slate-600 leading-relaxed text-sm">{{ feature.desc }}</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
const features = [
    { icon: 'pi-file-edit', title: 'Thủ tục hành chính', desc: 'Đăng ký và theo dõi các loại đơn từ, hồ sơ trực tuyến.' },
    { icon: 'pi-home', title: 'Nội trú & Ngoại trú', desc: 'Khai báo thông tin lưu trú và quản lý hồ sơ nội trú.' },
    { icon: 'pi-calendar', title: 'Hoạt động sự kiện', desc: 'Đăng ký tham gia hoạt động và quét mã QR điểm danh.' },
    { icon: 'pi-book', title: 'Học tập', desc: 'Xem ngân hàng đề thi và nộp bài thu hoạch trực tuyến.' },
    { icon: 'pi-id-card', title: 'Hồ sơ cá nhân', desc: 'Cập nhật thông tin sinh viên và quản lý tài khoản.' },
    { icon: 'pi-megaphone', title: 'Thông báo', desc: 'Cập nhật tin tức quan trọng từ nhà trường.' }
];
</script>