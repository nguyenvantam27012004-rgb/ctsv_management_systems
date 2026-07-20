<script setup>
import { ref } from 'vue';
import AppMenuItem from '../AppMenuItem.vue';

const model = ref([
    {
        label: 'Thông báo và truyền thông ',
        path: '/student',
        items: [
            {
                label: 'Thông báo',
                icon: 'pi pi-fw pi-bell',
                to: '/student'
            }
        ]
    },
    {
        label: 'Cá nhân',
        icon: 'pi pi-fw pi-user',
        path: '/student',
        items: [
             {
                label: 'Thông tin cá nhân',
                icon: 'pi pi-fw pi-id-card',
                to: '/student/profile'
            },
            {
                label: 'Số ngày công tác xã hội',
                icon: 'pi pi-fw pi-star',
                to: '/student/affairs_Points'
            }
        ]
    },
    {
        label: 'Sự kiện',
        icon: 'pi pi-fw pi-calendar',
        path: '/student',
        items: [
             {
                label: 'Đăng kí sự kiện',
            {
                label: 'Register Activity',
                icon: 'pi pi-fw pi-calendar-plus',
                to: '/student/register_Activity'
            }
        ]
    },
     {
        label: 'Thông tin xử lý thủ tục hành chính',
    {
        label: 'Administrative Request',
        icon: 'pi pi-fw pi-user',
        path: '/student',
        items: [
             {
                label: 'Đơn thủ tục hành chính',
            {
                label: 'Administrative Request',
                icon: 'pi pi-fw pi-id-card',
                to: '/student/administrative_Request'
            }
        ]
    },
    {
        label:'Khai báo thông tin cư trú',
        path:'/student',
        items:[
        label: 'Accommodation Declare',
        path: '/student',
        items: [
            {
                label: 'Thông tin khai báo',
                icon: 'pi pi-fw pi-home',

                to: '/student/accommodation'
            }
        ]
    },
    {
        label: 'Bài thi',
        icon: 'pi pi-fw pi-book',
        path: '/student',
        items: [
            {
                label: 'Thi',
                icon: 'pi pi-fw pi-book',
                to: '/student/quiz'
            },
            {
                label: 'Kết quả thi',
                icon: 'pi pi-fw pi-flag-fill',
                to: '/student/quizzes/quiz_History'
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
