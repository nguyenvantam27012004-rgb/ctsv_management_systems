<script setup>
import { ref } from 'vue';

const dropdownItems = ref([
    { name: 'Option 1', code: 'Option 1' },
    { name: 'Option 2', code: 'Option 2' },
    { name: 'Option 3', code: 'Option 3' }
]);

const dropdownItem = ref(null);
const phone = ref(null);
</script>

<template>
    <Fluid>
        <div class="flex flex-col md:flex-row gap-8">
            <div class="md:w-1/4">
                <div class="card flex flex-col gap-4">
                    <div class="font-semibold text-xl">Avatar</div>
                </div>
            </div>
            <div class="md:w-3/4">
                <div class="card flex flex-col gap-4">
                    <div class="font-semibold text-xl text-align=center">Personal Information</div>
                    <div class="flex flex-wrap gap-2 w-100">
                        <label for="studentcode">Student Code</label>
                        <InputText id="studentcode" type="text" placeholder="DH20190001" />
                    </div>
                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-100">
                            <label for="email2">Email</label>
                            <InputText id="email2" type="email" placeholder="Email" />
                        </div>
                    </div>
                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-100">
                            <label for="fullname2">Full Name</label>
                            <InputText id="fullname2" type="text" placeholder="Full Name" />
                        </div>
                    </div>
                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-100">
                            <label for="fullname2">Phone number</label>
                           <InputMask id="phone" v-model="phone" mask="99-99999999" placeholder="+84-99999999" />

                        </div>
                    </div>
                    <div class="flex flex-col md:flex-row gap-4">
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="state">State</label>
                            <Select id="state" v-model="dropdownItem" :options="dropdownItems" optionLabel="name" placeholder="Select One" class="w-full"></Select>
                        </div>
                        <div class="flex flex-wrap gap-2 w-full">
                            <label for="zip">Zip</label>
                        <InputText id="zip" type="text" />
                        </div>
                    </div>
                     <Button label="Save" :fluid="false" width="20%" ></Button>
                </div>
            </div>
        </div>
    </Fluid>
</template>
