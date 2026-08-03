<template>
    <div id="highlights" v-animateonscroll="{ enterClass: 'animate-fadein animate-duration-1000' }"class="py-16 w-full px-4 lg:px-10">
        <div id="highlights" class="py-16 w-full px-4 lg:px-10">
            <!-- Đề mục bọc khung -->
            <div class="text-center mb-12 max-w-2xl mx-auto p-6 rounded-2xl bg-slate-900/60 backdrop-blur-md border border-white/10">
                <h2 class="text-3xl md:text-4xl font-black text-white tracking-wide mb-2 drop-shadow-md" style="color: #ffffff !important;">
                    Quy trình xử lý hồ sơ
                </h2>
                <p class="text-slate-300 text-base">Các bước đơn giản để giải quyết thủ tục hành chính tại STU</p>
            </div>

            <div class="grid grid-cols-12 gap-8">
                <div class="col-span-12 lg:col-span-4 text-center">
                    <div class="p-8 rounded-2xl bg-white/90 backdrop-blur-lg border border-white/60 h-full shadow-lg flex flex-col items-center">
                        <div class="flex items-center justify-center bg-blue-600 text-white w-16 h-16 rounded-full mb-6 text-2xl font-black shadow-md">01</div>
                        <h3 class="text-xl font-bold mb-3 text-slate-900">Đăng ký trực tuyến</h3>
                        <p class="text-slate-600 text-sm leading-relaxed">Sinh viên truy cập hệ thống, chọn thủ tục và điền đầy đủ thông tin cần thiết.</p>
                    </div>
                </div>

                <div class="col-span-12 lg:col-span-4 text-center">
                    <div class="p-8 rounded-2xl bg-white/90 backdrop-blur-lg border border-white/60 h-full shadow-lg flex flex-col items-center">
                        <div class="flex items-center justify-center bg-blue-600 text-white w-16 h-16 rounded-full mb-6 text-2xl font-black shadow-md">02</div>
                        <h3 class="text-xl font-bold mb-3 text-slate-900">Phòng CTSV tiếp nhận</h3>
                        <p class="text-slate-600 text-sm leading-relaxed">Bộ phận chuyên môn tiếp nhận hồ sơ, kiểm tra tính hợp lệ của thông tin.</p>
                    </div>
                </div>

                <div class="col-span-12 lg:col-span-4 text-center">
                    <div class="p-8 rounded-2xl bg-white/90 backdrop-blur-lg border border-white/60 h-full shadow-lg flex flex-col items-center">
                        <div class="flex items-center justify-center bg-blue-600 text-white w-16 h-16 rounded-full mb-6 text-2xl font-black shadow-md">03</div>
                        <h3 class="text-xl font-bold mb-3 text-slate-900">Phản hồi & Kết quả</h3>
                        <p class="text-slate-600 text-sm leading-relaxed">Hệ thống thông báo kết quả xử lý qua email hoặc trực tiếp tại Dashboard sinh viên.</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>