<template>
  <div>
    <el-card>
      <template #header>
        <span>统计报表</span>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 40px; color: #67C23A">{{ stats.totalRooms || 0 }}</div>
              <div style="color: #909399; margin-top: 10px">总房间数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 40px; color: #409EFF">{{ stats.occupiedRooms || 0 }}</div>
              <div style="color: #909399; margin-top: 10px">已入住</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 40px; color: #67C23A">{{ stats.availableRooms || 0 }}</div>
              <div style="color: #909399; margin-top: 10px">可预订</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 40px; color: #E6A23C">{{ stats.cleaningCount || 0 }}</div>
              <div style="color: #909399; margin-top: 10px">待清洁</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>入住率</template>
            <div style="text-align: center; padding: 20px 0">
              <div style="font-size: 50px; color: #409EFF; font-weight: bold">{{ stats.occupancyRate || '0%' }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>取消率</template>
            <div style="text-align: center; padding: 20px 0">
              <div style="font-size: 50px; color: #F56C6C; font-weight: bold">{{ stats.cancellationRate || '0%' }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row style="margin-top: 20px">
        <el-col :span="24">
          <el-card shadow="hover">
            <template #header>
              <span>房型收入统计</span>
            </template>
            <el-table :data="roomTypeRevenueData" stripe style="width: 100%">
              <el-table-column prop="typeId" label="房型ID" width="120" />
              <el-table-column prop="revenue" label="收入" width="200">
                <template #default="scope">¥{{ scope.row.revenue || 0 }}</template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>订单统计</template>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="总订单数">{{ stats.totalBookings || 0 }}</el-descriptions-item>
              <el-descriptions-item label="已取消">{{ stats.cancelledBookings || 0 }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { statisticsApi } from '../api'

export default {
  name: 'Statistics',
  data() {
    return {
      stats: {},
      roomTypeRevenueData: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const res = await statisticsApi.get()
      this.stats = res.data
      if (res.data.roomTypeRevenue) {
        this.roomTypeRevenueData = Object.entries(res.data.roomTypeRevenue).map(([typeId, revenue]) => ({
          typeId,
          revenue
        }))
      }
    }
  }
}
</script>
