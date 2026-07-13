<script setup>
import { ref } from 'vue';
import AppMenuItem from '../AppMenuItem.vue';

const model = ref([
    {
        label: 'Announcement',
        path: '/student',
        items: [
            {
                label: 'News',
                icon: 'pi pi-fw pi-bell',
                to: '/student'
            }
        ]
    },
    {
        label: 'Personal',
        icon: 'pi pi-fw pi-user',
        path: '/student',
        items: [
             {
                label: 'Information',
                icon: 'pi pi-fw pi-id-card',
                to: '/student/profile'
            },
            {
                label: 'Affairs Points ',
                icon: 'pi pi-fw pi-star',
                to: '/student/affairs_Points'
            }
        ]
    },
    {
        label: 'Event',
        icon: 'pi pi-fw pi-calendar',
        path: '/student',
        items: [
             {
                label: 'Register Activity',
                icon: 'pi pi-fw pi-calendar-plus',
                to: '/student/register_Activity'
            },
        ]
    },
     {
        label: 'Administrative Request',
        icon: 'pi pi-fw pi-user',
        path: '/student',
        items: [
             {
                label: 'Administrative Request',
                icon: 'pi pi-fw pi-id-card',
                to: '/student/administrative_Request'
            },
        ]
    },
    {
        label:'Accommodation Declare',
        path:'/student',
        items:[
            {
                label: 'Accommodation Declare',
                icon: 'pi pi-fw pi-home', 
                to: '/student/accommodation'
            },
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
