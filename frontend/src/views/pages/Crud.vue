<script setup>
import { ProductService } from '@/service/ProductService';
import { FilterMatchMode } from '@primevue/core/api';
import { useToast } from 'primevue/usetoast';
import { onMounted, ref } from 'vue';

onMounted(() => {
    ProductService.getProducts().then((data) => (products.value = data));
});

const toast = useToast();
const dt = ref();
const products = ref();
const productDialog = ref(false);
const deleteProductDialog = ref(false);
const deleteProductsDialog = ref(false);
const Student = ref({});
const selectedProducts = ref();
const filters = ref({
    global: { value: null, matchMode: FilterMatchMode.CONTAINS }
});
const submitted = ref(false);
const statuses = ref([
    { label: 'INSTOCK', value: 'instock' },
    { label: 'LOWSTOCK', value: 'lowstock' },
    { label: 'OUTOFSTOCK', value: 'outofstock' }
]);

function formatCurrency(value) {
    if (value) return value.toLocaleString('en-US', { style: 'currency', currency: 'USD' });
    return;
}

function openNew() {
    Student.value = {};
    submitted.value = false;
    productDialog.value = true;
}

function hideDialog() {
    productDialog.value = false;
    submitted.value = false;
}

function saveProduct() {
    submitted.value = true;

    if (Student?.value.name?.trim()) {
        if (Student.value.id) {
            Student.value.inventoryStatus = Student.value.inventoryStatus.value ? Student.value.inventoryStatus.value : Student.value.inventoryStatus;
            products.value[findIndexById(Student.value.id)] = Student.value;
            toast.add({ severity: 'success', summary: 'Successful', detail: 'Student Updated', life: 3000 });
        } else {
            Student.value.id = createId();
            Student.value.code = createId();
            Student.value.image = 'product-placeholder.svg';
            Student.value.inventoryStatus = Student.value.inventoryStatus ? Student.value.inventoryStatus.value : 'INSTOCK';
            products.value.push(Student.value);
            toast.add({ severity: 'success', summary: 'Successful', detail: 'Student Created', life: 3000 });
        }

        productDialog.value = false;
        Student.value = {};
    }
}

function editProduct(prod) {
    Student.value = { ...prod };
    productDialog.value = true;
}

function confirmDeleteProduct(prod) {
    Student.value = prod;
    deleteProductDialog.value = true;
}

function deleteProduct() {
    products.value = products.value.filter((val) => val.id !== Student.value.id);
    deleteProductDialog.value = false;
    Student.value = {};
    toast.add({ severity: 'success', summary: 'Successful', detail: 'Student Deleted', life: 3000 });
}

function findIndexById(id) {
    let index = -1;
    for (let i = 0; i < products.value.length; i++) {
        if (products.value[i].id === id) {
            index = i;
            break;
        }
    }

    return index;
}

function createId() {
    let id = '';
    var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    for (var i = 0; i < 5; i++) {
        id += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return id;
}

function exportCSV() {
    dt.value.exportCSV();
}

function confirmDeleteSelected() {
    deleteProductsDialog.value = true;
}

function deleteSelectedProducts() {
    products.value = products.value.filter((val) => !selectedProducts.value.includes(val));
    deleteProductsDialog.value = false;
    selectedProducts.value = null;
    toast.add({ severity: 'success', summary: 'Successful', detail: 'Products Deleted', life: 3000 });
}

function getStatusLabel(status) {
    switch (status) {
        case 'INSTOCK':
            return 'success';

        case 'LOWSTOCK':
            return 'warn';

        case 'OUTOFSTOCK':
            return 'danger';

        default:
            return null;
    }
}
</script>

<template>
    <div>
        <div class="card">
            <Toolbar class="mb-6">
                <template #start>
                    <Button label="New" icon="pi pi-plus" severity="secondary" class="mr-2" @click="openNew" />
                    <Button label="Delete" icon="pi pi-trash" severity="secondary" @click="confirmDeleteSelected" :disabled="!selectedProducts || !selectedProducts.length" />
                </template>

                <template #end>
                    <Button label="Export" icon="pi pi-upload" severity="secondary" @click="exportCSV($event)" />
                </template>
            </Toolbar>

            <DataTable
                ref="dt"
                v-model:selection="selectedProducts"
                :value="products"
                dataKey="id"
                :paginator="true"
                :rows="10"
                :filters="filters"
                paginatorTemplate="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink CurrentPageReport RowsPerPageDropdown"
                :rowsPerPageOptions="[5, 10, 25]"
                currentPageReportTemplate="Showing {first} to {last} of {totalRecords} products"
            >
                <template #header>
                    <div class="flex flex-wrap gap-2 items-center justify-between">
                        <h4 class="m-0">List of students</h4>
                        <IconField>
                            <InputIcon>
                                <i class="pi pi-search" />
                            </InputIcon>
                            <InputText v-model="filters['global'].value" placeholder="Search..." />
                        </IconField>
                    </div>
                </template>

                <Column selectionMode="multiple" style="width: 3rem" :exportable="false"></Column>
                <Column field="code" header="Code" sortable style="min-width: 12rem"></Column>
                <Column field="name" header="Name" sortable style="min-width: 16rem"></Column>
                <Column header="Image">
                    <template #body="slotProps">
                        <img :src="`https://primefaces.org/cdn/primevue/images/product/${slotProps.data.image}`" :alt="slotProps.data.image" class="rounded" style="width: 64px" />
                    </template>
                </Column>
                <Column field="price" header="Price" sortable style="min-width: 8rem">
                    <template #body="slotProps">
                        {{ formatCurrency(slotProps.data.price) }}
                    </template>
                </Column>
                <Column field="category" header="Category" sortable style="min-width: 10rem"></Column>
                <Column field="rating" header="Reviews" sortable style="min-width: 12rem">
                    <template #body="slotProps">
                        <Rating :modelValue="slotProps.data.rating" :readonly="true" />
                    </template>
                </Column>
                <Column field="inventoryStatus" header="Status" sortable style="min-width: 12rem">
                    <template #body="slotProps">
                        <Tag :value="slotProps.data.inventoryStatus" :severity="getStatusLabel(slotProps.data.inventoryStatus)" />
                    </template>
                </Column>
                <Column :exportable="false" style="min-width: 12rem">
                    <template #body="slotProps">
                        <Button icon="pi pi-pencil" outlined rounded class="mr-2" @click="editProduct(slotProps.data)" />
                        <Button icon="pi pi-trash" outlined rounded severity="danger" @click="confirmDeleteProduct(slotProps.data)" />
                    </template>
                </Column>
            </DataTable>
        </div>

        <Dialog v-model:visible="productDialog" :style="{ width: '700px' }" header="Student Details" :modal="true">
            <div class="flex flex-col gap-6">
                <img v-if="Student.image" :src="`https://primefaces.org/cdn/primevue/images/product/${Student.image}`" :alt="Student.image" class="block m-auto pb-4" />
                <div>
                    <label for="code" class="block font-bold mb-3">Student Code</label>
                    <InputText id="code" v-model.trim="Student.code" required="true" autofocus :invalid="submitted && !Student.code" fluid />
                    <small v-if="submitted && !Student.code" class="text-red-500">Student Code is required.</small>
                </div>
                <div>
                    <label for="name" class="block font-bold mb-3">Full Name</label>
                    <InputText id="name" v-model.trim="Student.name" required="true" autofocus :invalid="submitted && !Student.name" fluid />
                    <small v-if="submitted && !Student.name" class="text-red-500">Full Name is required.</small>
                </div>
                <div>
                    <label for="category" class="block font-bold mb-3">Class</label>
                    <InputText id="category" v-model.trim="Student.category" required="true" autofocus :invalid="submitted && !Student.category" fluid />
                    <small v-if="submitted && !Student.category" class="text-red-500">Class is required.</small>
                </div>
                   <div>
                    <label for="phone" class="block font-bold mb-3">Number phone</label>
                    <InputText id="phone" v-model.trim="Student.phone" />
                </div>
                <div>
                    <label for="quantity" class="block font-bold mb-3">Gender</label>
                    <div class="grid grid-cols-12 gap-4">
                        <div class="flex items-center gap-2 col-span-6">
                            <RadioButton id="gender1" v-model="Student.gender" name="gender" value="Male" />
                            <label for="gender1">Male</label>
                        </div>
                        <div class="flex items-center gap-2 col-span-6">
                            <RadioButton id="gender2" v-model="Student.gender" name="gender" value="Female" />
                            <label for="gender2">Female</label>
                        </div>
                    </div>
                </div>
                <div>
                    <label for="quantity" class="block font-bold mb-3">Date of Birth</label>
                    <DatePicker id="quantity" v-model="Student.dob"/>
                </div>

                <div>
                    <label for="inventoryStatus" class="block font-bold mb-3">Inventory Status</label>
                    <Select id="inventoryStatus" v-model="Student.inventoryStatus" :options="statuses" optionLabel="label" placeholder="Select a Status" fluid></Select>
                </div>

            </div>

            <template #footer>
                <Button label="Cancel" icon="pi pi-times" text @click="hideDialog" />
                <Button label="Save" icon="pi pi-check" @click="saveProduct" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteProductDialog" :style="{ width: '450px' }" header="Confirm" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl!" />
                <span v-if="Student"
                    >Are you sure you want to delete <b>{{ Student.name }}</b
                    >?</span
                >
            </div>
            <template #footer>
                <Button label="No" icon="pi pi-times" text @click="deleteProductDialog = false" />
                <Button label="Yes" icon="pi pi-check" @click="deleteProduct" />
            </template>
        </Dialog>

        <Dialog v-model:visible="deleteProductsDialog" :style="{ width: '450px' }" header="Confirm" :modal="true">
            <div class="flex items-center gap-4">
                <i class="pi pi-exclamation-triangle text-3xl!" />
                <span v-if="Student">Are you sure you want to delete the selected students?</span>
            </div>
            <template #footer>
                <Button label="No" icon="pi pi-times" text @click="deleteProductsDialog = false" />
                <Button label="Yes" icon="pi pi-check" text @click="deleteSelectedProducts" />
            </template>
        </Dialog>
    </div>
</template>
