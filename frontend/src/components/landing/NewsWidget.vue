<template>
    <div id="news" class="py-12 px-6 lg:px-20 mt-12 bg-surface-50 dark:bg-surface-900">
        <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }" class="text-center mb-12">
            <h2 class="text-4xl font-bold text-surface-900 dark:text-surface-0 mb-4">Thông báo & Sự kiện</h2>
            <p class="text-surface-600 dark:text-surface-200 text-xl">Cập nhật tin tức mới nhất từ Phòng Công tác Sinh viên</p>
        </div>

        <div class="grid grid-cols-12 gap-6">
            <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }" class="col-span-12 lg:col-span-4">
                <div class="h-full p-6 bg-white dark:bg-surface-800 rounded-2xl shadow-sm border border-surface-200 flex flex-col">
                    <i class="pi pi-bell text-blue-600 text-4xl mb-4"></i>
                    <h4 class="text-2xl font-bold mb-3">Thông báo quan trọng</h4>
                    <p class="text-surface-600 mb-6 flex-grow">Các quy định mới về đăng ký học phần và hồ sơ hành chính dành cho sinh viên khóa mới.</p>
                    <Button label="Xem chi tiết" outlined />
                </div>
            </div>

            <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }" class="col-span-12 lg:col-span-4">
                <div class="h-full p-6 bg-white dark:bg-surface-800 rounded-2xl shadow-sm border border-surface-200 flex flex-col">
                    <i class="pi pi-calendar text-orange-500 text-4xl mb-4"></i>
                    <h4 class="text-2xl font-bold mb-3">Sự kiện Sắp tới</h4>
                    <p class="text-surface-600 mb-6 flex-grow">Ngày hội việc làm STU Job Fair 2026 với sự tham gia của hơn 50 doanh nghiệp hàng đầu.</p>
                    <Button label="Đăng ký tham gia" outlined />
                </div>
            </div>

            <div v-animateonscroll="{ enterClass: 'animate-fadeinup animate-duration-1000' }" class="col-span-12 lg:col-span-4">
                <div class="h-full p-6 bg-white dark:bg-surface-800 rounded-2xl shadow-sm border border-surface-200 flex flex-col">
                    <i class="pi pi-headphones text-green-600 text-4xl mb-4"></i>
                    <h4 class="text-2xl font-bold mb-3">Kênh Hỗ trợ</h4>
                    <p class="text-surface-600 mb-6 flex-grow">Sinh viên cần hỗ trợ có thể liên hệ qua Fanpage chính thức hoặc số điện thoại trực ban 24/7.</p>
                    <Button label="Liên hệ ngay" outlined />
                </div>
            </div>
        </div>
    </div>
</template>