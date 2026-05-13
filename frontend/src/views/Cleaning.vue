<template>
  <div>
    <el-card>
      <template #header>
        <span>保洁管理</span>
      </template>
      
      <el-table :data="rooms" stripe style="width: 100%">
        <el-table-column prop="roomNumber" label="房间号" width="120" />
        <el-table-column prop="floor" label="楼层" width="100" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag type="info">待清洁</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="success" @click="markCleaned(scope.row)">
              清洁完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="rooms.length === 0" description="暂无待清洁房间" />
    </el-card>
  </div>
</template>

<script>
import { cleaningApi } from '../api'

export default {
  name: 'Cleaning',
  data() {
    return {
      rooms: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const res = await cleaningApi.getRooms()
      this.rooms = res.data
    },
    async markCleaned(room) {
      await cleaningApi.markCleaned(room.id)
      this.loadData()
      this.$message.success('房间已标记为清洁完成，恢复空闲状态')
    }
  }
}
</script>
