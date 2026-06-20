<template>
    <div id="highlights" class="py-12 px-6 lg:px-20 mt-12">
        <div class="text-center mb-16">
            <h2 class="text-4xl font-bold text-surface-900 dark:text-surface-0 mb-4">Quy trình xử lý hồ sơ</h2>
            <p class="text-surface-600 dark:text-surface-200 text-xl">Các bước đơn giản để giải quyết thủ tục hành chính tại STU</p>
        </div>

        <div class="grid grid-cols-12 gap-8 items-center">
            <!-- Bước 1 -->
            <div class="col-span-12 lg:col-span-4 text-center">
                <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }">
                    <div class="flex items-center justify-center bg-blue-100 w-20 h-20 rounded-full mx-auto mb-6 text-3xl font-bold text-blue-700">01</div>
                    <h3 class="text-2xl font-bold mb-3">Đăng ký trực tuyến</h3>
                    <p class="text-surface-600">Sinh viên truy cập hệ thống, chọn thủ tục và điền đầy đủ thông tin cần thiết.</p>
                </div>
            </div>

            <!-- Bước 2 -->
            <div class="col-span-12 lg:col-span-4 text-center">
                <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }">
                    <div class="flex items-center justify-center bg-blue-100 w-20 h-20 rounded-full mx-auto mb-6 text-3xl font-bold text-blue-700">02</div>
                    <h3 class="text-2xl font-bold mb-3">Phòng CTSV tiếp nhận</h3>
                    <p class="text-surface-600">Bộ phận chuyên môn tiếp nhận hồ sơ, kiểm tra tính hợp lệ của thông tin.</p>
                </div>
            </div>

            <!-- Bước 3 -->
            <div class="col-span-12 lg:col-span-4 text-center">
                <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }">
                    <div class="flex items-center justify-center bg-blue-100 w-20 h-20 rounded-full mx-auto mb-6 text-3xl font-bold text-blue-700">03</div>
                    <h3 class="text-2xl font-bold mb-3">Phản hồi & Kết quả</h3>
                    <p class="text-surface-600">Hệ thống thông báo kết quả xử lý qua email hoặc trực tiếp tại Dashboard sinh viên.</p>
                </div>
            </div>
        </div>
    </div>
</template>