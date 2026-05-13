<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>房型管理</span>
          <el-button type="primary" @click="showAddDialog">添加房型</el-button>
        </div>
      </template>
      
      <el-table :data="roomTypes" stripe style="width: 100%">
        <el-table-column prop="name" label="房型名称" width="120" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="basePrice" label="基础价格" width="120">
          <template #default="scope">
            ¥{{ scope.row.basePrice }}
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="可住人数" width="100" />
        <el-table-column prop="bedCount" label="床数" width="80" />
        <el-table-column prop="bedType" label="床型" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteType(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑房型' : '添加房型'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="房型名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="基础价格">
          <el-input-number v-model="form.basePrice" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="可住人数">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="床数">
          <el-input-number v-model="form.bedCount" :min="1" />
        </el-form-item>
        <el-form-item label="床型">
          <el-input v-model="form.bedType" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveType">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { roomTypeApi } from '../api'

export default {
  name: 'RoomTypes',
  data() {
    return {
      roomTypes: [],
      dialogVisible: false,
      isEdit: false,
      form: {
        name: '',
        description: '',
        basePrice: 0,
        capacity: 2,
        bedCount: 1,
        bedType: ''
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const res = await roomTypeApi.getAll()
      this.roomTypes = res.data
    },
    showAddDialog() {
      this.isEdit = false
      this.form = { name: '', description: '', basePrice: 0, capacity: 2, bedCount: 1, bedType: '' }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true
      this.form = { ...row, id: row.id }
      this.dialogVisible = true
    },
    async saveType() {
      if (this.isEdit) {
        await roomTypeApi.update(this.form.id, this.form)
        this.$message.success('更新成功')
      } else {
        await roomTypeApi.create(this.form)
        this.$message.success('添加成功')
      }
      this.dialogVisible = false
      this.loadData()
    },
    async deleteType(id) {
      await this.$confirm('确定删除此房型吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
      await roomTypeApi.delete(id)
      this.loadData()
      this.$message.success('删除成功')
    }
  }
}
</script>
