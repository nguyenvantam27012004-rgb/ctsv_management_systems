<template>
    <div id="news" v-animateonscroll="{ enterClass: 'animate-fadein animate-duration-1000' }"class="py-16 w-full px-4 lg:px-10">
        <div id="news" class="py-16 w-full px-4 lg:px-10">
            <!-- Đề mục bọc khung -->
            <div class="text-center mb-12 max-w-2xl mx-auto p-6 rounded-2xl bg-slate-900/60 backdrop-blur-md border border-white/10">
                <h2 class="text-3xl md:text-4xl font-black text-white tracking-wide mb-2 drop-shadow-md" style="color: #ffffff !important;">
                    Thông báo & Sự kiện
                </h2>
                <p class="text-slate-300 text-base">Cập nhật tin tức mới nhất từ Phòng Công tác Sinh viên</p>
            </div>

            <div class="grid grid-cols-12 gap-6">
                <div class="col-span-12 lg:col-span-4">
                    <div class="h-full p-8 bg-white/90 backdrop-blur-lg rounded-2xl shadow-lg border border-white/60 flex flex-col justify-between">
                        <div>
                            <i class="pi pi-bell text-blue-600 text-4xl mb-4 block"></i>
                            <h3 class="text-xl font-bold mb-3 text-slate-900">Thông báo quan trọng</h3>
                            <p class="text-slate-600 text-sm mb-6 leading-relaxed">Các quy định mới về đăng ký học phần và hồ sơ hành chính dành cho sinh viên khóa mới.</p>
                        </div>
                        <button class="w-full py-2.5 px-4 rounded-xl border-2 border-blue-600 text-blue-600 font-bold hover:bg-blue-600 hover:text-white transition-colors">Xem chi tiết</button>
                    </div>
                </div>

                <div class="col-span-12 lg:col-span-4">
                    <div class="h-full p-8 bg-white/90 backdrop-blur-lg rounded-2xl shadow-lg border border-white/60 flex flex-col justify-between">
                        <div>
                            <i class="pi pi-calendar text-orange-500 text-4xl mb-4 block"></i>
                            <h3 class="text-xl font-bold mb-3 text-slate-900">Sự kiện Sắp tới</h3>
                            <p class="text-slate-600 text-sm mb-6 leading-relaxed">Ngày hội việc làm STU Job Fair 2026 với sự tham gia của hơn 50 doanh nghiệp hàng đầu.</p>
                        </div>
                        <button class="w-full py-2.5 px-4 rounded-xl border-2 border-orange-500 text-orange-600 font-bold hover:bg-orange-500 hover:text-white transition-colors">Đăng ký tham gia</button>
                    </div>
                </div>

                <div class="col-span-12 lg:col-span-4">
                    <div class="h-full p-8 bg-white/90 backdrop-blur-lg rounded-2xl shadow-lg border border-white/60 flex flex-col justify-between">
                        <div>
                            <i class="pi pi-headphones text-green-600 text-4xl mb-4 block"></i>
                            <h3 class="text-xl font-bold mb-3 text-slate-900">Kênh Hỗ trợ</h3>
                            <p class="text-slate-600 text-sm mb-6 leading-relaxed">Sinh viên cần hỗ trợ có thể liên hệ qua Fanpage chính thức hoặc số điện thoại trực ban 24/7.</p>
                        </div>
                        <button class="w-full py-2.5 px-4 rounded-xl border-2 border-green-600 text-green-600 font-bold hover:bg-green-600 hover:text-white transition-colors">Liên hệ ngay</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>