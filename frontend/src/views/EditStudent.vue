<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api/axios'

//lấy thông tin url
const route = useRoute()
const router = useRouter()

const student = ref({ name: '', email: '', phone: '' })

const fetchStudent = async () => {
  try {
    const res = await api.get(`/students_demo/${route.params.id}`)
    student.value = res.data
  } catch (error) {
    console.log(error)
  }
}

const updateStudent = async () => {
  try {
    await api.patch(`/students_demo/${route.params.id}`, student.value)
    alert('Cập nhật thành công')
    router.push('/')
  } catch (error) {
    console.log(error)
    alert('cập nhật thất bại')
  }
}
onMounted(() => {
  fetchStudent()
})
</script>
<template>
  <div>
    <h1>Sửa sinh viên</h1>

    <input v-model="student.name" placeholder="Tên" />

    <input v-model="student.email" placeholder="Email" />

    <input v-model="student.phone" placeholder="Điện thoại" />

    <button @click="updateStudent">Cập nhật</button>
  </div>
</template>
