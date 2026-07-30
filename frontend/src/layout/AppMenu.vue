<script setup>
import { ref } from 'vue';
import AppMenuItem from './AppMenuItem.vue';

const model = ref([
    {
        label: 'Quản lý danh sách sinh viên',
        items: [
            {
                label: 'Tổng hợp danh sách ',
                icon: 'pi pi-fw pi-home',
                to: '/admin'
            }
        ]
    },
    {
        label: 'Quản lý sinh viên',
        path: '/admin',
        items:
        [
            {
                label: 'Sinh viên',
                icon: 'pi pi-fw pi-user',
                to: '/admin/crud'
            },
        ]
    },
    {
        label: 'Quản lý danh mục đào tạo',
        path: '/admin',
        items:
        [
            {
                label: 'Khoa',
                icon: 'pi pi-fw pi-building',
                to: '/admin/faculty'
            },
            {
                label: 'Lớp học',
                icon: 'pi pi-fw pi-users',
                to: '/admin/classes'
            },
            {
                label: 'Niên khóa',
                icon: 'pi pi-fw pi-graduation-cap',
                to: '/admin/academicyears'
            }

        ]
    },
    {
        label: 'Quản lý sự kiện',
        path: '/admin',
        items: [
            {
                label: 'Sự kiện',
                icon: 'pi pi-fw pi-twitch',
                to: '/admin/activities'
            }
        ]
    },
    {
        label: 'QUẢN LÝ BÀI THU HOẠCH',
        path: '/admin',
        items: [
            {
                label: 'Chủ đề',
                icon: 'pi pi-fw pi-book',
                to: '/admin/topics'
            },
            {
                label: 'Ngân hàng câu hỏi',
                icon: 'pi pi-fw pi-warehouse',
                to: '/admin/questions'
            },
            {
                label: 'Bài thu hoạch',
                icon: 'pi pi-fw pi-pencil',
                to: '/admin/quizzes'
            }
        ]
    },
    {
        label: 'Thông báo và Tin tức',
        path: '/admin',
        items: [
            {
                label: 'Thông báo và Tin tức',
                icon: 'pi pi-fw pi-comments',
                to: '/admin/notifications'
            }
        ]
    },
    {
        label: 'Quản lý Thủ tục Hành Chính',
        path: '/admin',
        items: [
            {
                label: 'Đơn yêu cầu xác nhận',
                icon: 'pi pi-fw pi-envelope',
                to: '/admin/administrative_Requestt'
            }
        ]
    },
    {
        label: 'Quản lý Nội Ngoại Trú',
        path: '/admin',
        items: [
            {
                label: 'Nơi ở Sinh Viên',
                icon: 'pi pi-fw pi-home',
                to: '/admin/accommodation_list'
            }
        ]
    }

]);


</script>

<template>
    <ul class="layout-menu">
        <template v-for="(item, i) in model" :key="item">
            <app-menu-item v-if="!item.separator" :item="item" :index="i"></app-menu-item>
            <li v-if="item.separator" class="menu-separator"></li>
        </template>
    </ul>
</template>

<style lang="scss" scoped></style>
