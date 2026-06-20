<template>
    <div id="features" class="py-12 px-6 lg:px-20 mt-8">
        <div class="text-center mb-12">
            <h2 class="text-4xl font-bold text-surface-900 dark:text-surface-0 mb-4">Dịch vụ Sinh viên STU</h2>
        </div>
        <div class="grid grid-cols-12 gap-6">
            <div 
                v-for="(feature, i) in features" 
                :key="i"
                v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }"
                class="col-span-12 md:col-span-6 lg:col-span-4 p-2"
            >
                <div class="p-8 bg-surface-0 dark:bg-surface-900 border border-surface-200 dark:border-surface-700 rounded-2xl h-full transition-all hover:shadow-xl">
                    <div class="flex items-center justify-center bg-blue-50 dark:bg-blue-900/30 mb-6" style="width: 4rem; height: 4rem; border-radius: 12px">
                        <i :class="['pi text-3xl text-blue-700 dark:text-blue-300', feature.icon]"></i>
                    </div>
                    <h5 class="mb-3 text-2xl font-bold text-surface-900 dark:text-surface-0">{{ feature.title }}</h5>
                    <p class="text-surface-600 dark:text-surface-200 leading-relaxed">{{ feature.desc }}</p>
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