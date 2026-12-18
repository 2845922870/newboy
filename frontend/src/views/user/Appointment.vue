<template>
  <div class="user-container">
    <div class="section-title">
      <div class="cn">预约服务</div>
      <div class="en">BOOK APPOINTMENT</div>
    </div>

    <div class="card form-card" v-loading="loadingOpts">
      <div class="field">
        <label class="field-label">选择服务</label>
        <el-select v-model="form.serviceId" placeholder="请选择服务" style="width: 100%">
          <el-option
            v-for="s in services"
            :key="s.id"
            :label="(s.serviceName || s.name) + (s.price != null ? ` ¥${s.price}` : '')"
            :value="s.id"
          />
        </el-select>
      </div>

      <div class="field">
        <label class="field-label">选择宠物</label>
        <el-select v-model="form.petId" placeholder="请选择宠物" style="width: 100%">
          <el-option v-for="p in pets" :key="p.id" :label="p.petName" :value="p.id" />
        </el-select>
      </div>

      <div class="field-row">
        <div class="field">
          <label class="field-label">预约日期</label>
          <el-date-picker
            v-model="form.appointmentDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 100%"
          />
        </div>
        <div class="field">
          <label class="field-label">预约时间</label>
          <el-time-picker
            v-model="form.appointmentTime"
            value-format="HH:mm"
            format="HH:mm"
            placeholder="选择时间"
            style="width: 100%"
          />
        </div>
      </div>

      <div class="field">
        <label class="field-label">服务地址</label>
        <input class="field-input" v-model="form.address" placeholder="请输入服务地址" />
      </div>

      <div class="field-row">
        <div class="field">
          <label class="field-label">联系人</label>
          <input class="field-input" v-model="form.contactName" placeholder="联系人姓名" />
        </div>
        <div class="field">
          <label class="field-label">联系电话</label>
          <input class="field-input" v-model="form.contactPhone" placeholder="联系电话" />
        </div>
      </div>

      <div class="field">
        <label class="field-label">备注</label>
        <textarea class="field-input textarea" v-model="form.remark" rows="3" placeholder="如有特殊需求请说明"></textarea>
      </div>

      <button class="btn-primary submit-btn" :disabled="submitting" @click="handleSubmit">提交预约</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { serviceList } from '@/api/service'
import { myPets } from '@/api/pet'
import { createAppointment } from '@/api/appointment'

const router = useRouter()
const loadingOpts = ref(false)
const submitting = ref(false)
const services = ref([])
const pets = ref([])
const form = ref({
  serviceId: null,
  petId: null,
  appointmentDate: '',
  appointmentTime: '',
  address: '',
  contactName: '',
  contactPhone: '',
  remark: ''
})

async function loadOptions() {
  loadingOpts.value = true
  try {
    const [s, p] = await Promise.all([serviceList(), myPets()])
    services.value = s.data || []
    pets.value = p.data || []
  } finally {
    loadingOpts.value = false
  }
}

async function handleSubmit() {
  if (!form.value.serviceId) return ElMessage.warning('请选择服务')
  if (!form.value.petId) return ElMessage.warning('请选择宠物')
  if (!form.value.appointmentDate || !form.value.appointmentTime) {
    return ElMessage.warning('请选择预约日期和时间')
  }
  if (!form.value.address) return ElMessage.warning('请填写服务地址')
  if (!form.value.contactName) return ElMessage.warning('请填写联系人姓名')
  if (!form.value.contactPhone) return ElMessage.warning('请填写联系电话')

  submitting.value = true
  try {
    await createAppointment(form.value)
    ElMessage.success('预约成功')
    router.push('/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(loadOptions)
</script>

<style scoped>
.form-card {
  padding: 20px 18px;
}
.field {
  margin-bottom: 16px;
}
.field-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #233047;
  margin-bottom: 8px;
}
.field-row {
  display: flex;
  gap: 12px;
}
.field-row .field {
  flex: 1;
}
.textarea {
  resize: none;
  font-family: inherit;
}
.submit-btn {
  margin-top: 8px;
}
:deep(.el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  border-radius: 14px;
}
</style>
