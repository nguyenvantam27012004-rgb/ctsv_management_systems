<script setup>
import { ref } from 'vue';
import AppMenuItem from './AppMenuItem.vue';

const model = ref([
    {
        label: 'Nhà',
        items: [
            {
                label: 'Tổng hợp danh sách sinh viên',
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
        items: [
            {
                label: 'Students',
                icon: 'pi pi-fw pi-pencil',
                to: '/admin/crud'
            },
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
            },
            {
                label: 'Form Layout',
                icon: 'pi pi-fw pi-id-card',
                to: '/admin/formlayout'
            },
            {
                label: 'Button',
                icon: 'pi pi-fw pi-mobile',
                to: '/admin/button',
                class: 'rotated-icon'
            },
            {
                label: 'Table',
                icon: 'pi pi-fw pi-table',
                to: '/admin/table'
            },
            {
                label: 'List',
                icon: 'pi pi-fw pi-list',
                to: '/admin/list'
            },
            {
                label: 'Tree',
                icon: 'pi pi-fw pi-share-alt',
                to: '/admin/tree'
            },
            {
                label: 'Panel',
                icon: 'pi pi-fw pi-tablet',
                to: '/admin/panel'
            },
            {
                label: 'Overlay',
                icon: 'pi pi-fw pi-clone',
                to: '/admin/overlay'
            },
            {
                label: 'Media',
                icon: 'pi pi-fw pi-image',
                to: '/admin/media'
            },
            {
                label: 'Menu',
                icon: 'pi pi-fw pi-bars',
                to: '/admin/menu'
            },
            {
                label: 'Message',
                icon: 'pi pi-fw pi-comment',
                to: '/admin/message'
            },
            {
                label: 'File',
                icon: 'pi pi-fw pi-file',
                to: '/admin/file'
            },
            {
                label: 'Chart',
                icon: 'pi pi-fw pi-chart-bar',
                to: '/admin/charts'
            },
            {
                label: 'Timeline',
                icon: 'pi pi-fw pi-calendar',
                to: '/admin/timeline'
            },
            {
                label: 'Misc',
                icon: 'pi pi-fw pi-circle',
                to: '/admin/misc'
            }
        ]
    },
    {
        label: 'Quản lý sự kiện',
        path: '/admin',
        items: [
            {
                label: 'Sự kiện',
                icon: 'pi pi-fw pi-pencil',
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
                icon: 'pi pi-fw pi-pencil',
                to: '/admin/topics'
            },
            {
                label: 'Ngân hàng câu hỏi',
                icon: 'pi pi-fw pi-pencil',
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
        label: 'Notification',
        path: '/admin',
        items: [
            {
                label: 'Notification and news',
                label: 'Thông báo và Tin tức',
                icon: 'pi pi-fw pi-list',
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
                icon: 'pi pi-fw pi-list',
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
    },
    {
        label: 'Pages',
        icon: 'pi pi-fw pi-briefcase',
        path: '/pages',
        items: [
            {
                label: 'Landing',
                icon: 'pi pi-fw pi-globe',
                to: '/landing'
            },
            {
                label: 'Auth',
                icon: 'pi pi-fw pi-user',
                path: '/auth',
                items: [
                    {
                        label: 'Login',
                        icon: 'pi pi-fw pi-sign-in',
                        to: '/auth/login'
                    },
                    {
                        label: 'Error',
                        icon: 'pi pi-fw pi-times-circle',
                        to: '/auth/error'
                    },
                    {
                        label: 'Access Denied',
                        icon: 'pi pi-fw pi-lock',
                        to: '/auth/access'
                    }
                ]
            },

            {
                label: 'Not Found',
                icon: 'pi pi-fw pi-exclamation-circle',
                to: '/pages/notfound'
            },
            {
                label: 'Empty',
                icon: 'pi pi-fw pi-circle-off',
                to: '/pages/empty'
            }
        ]
    },
    {
        label: 'Hierarchy',
        icon: 'pi pi-fw pi-align-left',
        path: '/hierarchy',
        items: [
            {
                label: 'Submenu 1',
                icon: 'pi pi-fw pi-align-left',
                path: '/submenu_1',
                items: [
                    {
                        label: 'Submenu 1.1',
                        icon: 'pi pi-fw pi-align-left',
                        path: '/submenu_1_1',
                        items: [
                            {
                                label: 'Submenu 1.1.1',
                                icon: 'pi pi-fw pi-align-left'
                            },
                            {
                                label: 'Submenu 1.1.2',
                                icon: 'pi pi-fw pi-align-left'
                            },
                            {
                                label: 'Submenu 1.1.3',
                                icon: 'pi pi-fw pi-align-left'
                            }
                        ]
                    },
                    {
                        label: 'Submenu 1.2',
                        icon: 'pi pi-fw pi-align-left',
                        path: '/submenu_1_2',
                        items: [
                            {
                                label: 'Submenu 1.2.1',
                                icon: 'pi pi-fw pi-align-left'
                            }
                        ]
                    }
                ]
            },
            {
                label: 'Submenu 2',
                icon: 'pi pi-fw pi-align-left',
                path: '/submenu_2',
                items: [
                    {
                        label: 'Submenu 2.1',
                        icon: 'pi pi-fw pi-align-left',
                        path: '/submenu_2_1',
                        items: [
                            {
                                label: 'Submenu 2.1.1',
                                icon: 'pi pi-fw pi-align-left'
                            },
                            {
                                label: 'Submenu 2.1.2',
                                icon: 'pi pi-fw pi-align-left'
                            }
                        ]
                    },
                    {
                        label: 'Submenu 2.2',
                        icon: 'pi pi-fw pi-align-left',
                        path: '/submenu_2_2',
                        items: [
                            {
                                label: 'Submenu 2.2.1',
                                icon: 'pi pi-fw pi-align-left'
                            }
                        ]
                    }
                ]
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
