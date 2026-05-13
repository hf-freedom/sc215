<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>预订管理</span>
          <el-button type="primary" @click="loadData">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>
      </template>

      <el-alert
        title="💡 预订流程说明"
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <ol style="margin: 0; padding-left: 20px">
          <li>房间管理 → 点击"锁定预订" → 房间变为已预订状态</li>
          <li>在预订管理列表中找到"已锁定"状态的订单</li>
          <li>点击"支付确认" → 订单变为已确认状态</li>
          <li>客人入住时点击"办理入住" → 房间变为已入住状态</li>
          <li>退房时点击"办理退房" → 房间进入待清洁状态</li>
          <li>⚠️ 锁定超过30分钟未支付的订单将自动取消，房间释放</li>
        </ol>
      </el-alert>
      
      <el-table :data="bookings" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="订单号" width="100" />
        <el-table-column label="房间" width="120">
          <template #default="scope">
            {{ getRoomNumber(scope.row.roomId) }}
          </template>
        </el-table-column>
        <el-table-column label="用户" width="120">
          <template #default="scope">
            {{ getUserName(scope.row.userId) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkInDate" label="入住日期" width="120" />
        <el-table-column prop="checkOutDate" label="退房日期" width="120" />
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="scope">¥{{ scope.row.totalPrice }}</template>
        </el-table-column>
        <el-table-column label="状态" width="180">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
            <div v-if="scope.row.status === 'LOCKED'" style="margin-top: 5px; font-size: 12px; color: #e6a23c">
              剩余: {{ getRemainingTime(scope.row.lockedAt) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="scope">
            {{ scope.row.lockedAt || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="scope">
            <el-button size="small" type="success" @click="pay(scope.row)" :disabled="scope.row.status !== 'LOCKED'">
              支付确认
            </el-button>
            <el-button size="small" type="primary" @click="checkIn(scope.row)" :disabled="scope.row.status !== 'CONFIRMED'">
              办理入住
            </el-button>
            <el-button size="small" type="info" @click="checkOut(scope.row)" :disabled="scope.row.status !== 'CHECKED_IN'">
              办理退房
            </el-button>
            <el-button size="small" type="warning" @click="cancel(scope.row)" :disabled="['CHECKED_IN', 'CHECKED_OUT', 'CANCELLED', 'TIMEOUT_CANCELLED'].includes(scope.row.status)">
              取消订单
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="bookings.length === 0" description="暂无订单数据，请先在房间管理页面锁定预订" />
    </el-card>

    <el-dialog v-model="payDialogVisible" title="支付确认" width="500px">
      <el-alert
        title="支付说明"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        支付后订单将变为"已确认"状态，房间保持"已预订"状态，直至客人办理入住
      </el-alert>
      <el-form label-width="100px">
        <el-form-item label="订单号">
          <el-input :value="selectedBooking?.id" disabled />
        </el-form-item>
        <el-form-item label="房间">
          <el-input :value="getRoomNumber(selectedBooking?.roomId)" disabled />
        </el-form-item>
        <el-form-item label="用户">
          <el-input :value="getUserName(selectedBooking?.userId)" disabled />
        </el-form-item>
        <el-form-item label="入住日期">
          <el-input :value="selectedBooking?.checkInDate" disabled />
        </el-form-item>
        <el-form-item label="退房日期">
          <el-input :value="selectedBooking?.checkOutDate" disabled />
        </el-form-item>
        <el-form-item label="应付金额">
          <el-input :value="'¥' + selectedBooking?.totalPrice" disabled>
            <template #append>元</template>
          </el-input>
        </el-form-item>
        <el-form-item label="实付金额">
          <el-input-number v-model="payAmount" :min="0" :max="Number(selectedBooking?.totalPrice) || 99999" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { bookingApi, roomApi, userApi } from '../api'

export default {
  name: 'Bookings',
  data() {
    return {
      bookings: [],
      rooms: [],
      users: [],
      payDialogVisible: false,
      selectedBooking: null,
      payAmount: 0,
      loading: false,
      refreshTimer: null
    }
  },
  mounted() {
    this.loadData()
    this.startAutoRefresh()
  },
  beforeUnmount() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    startAutoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.loadData()
      }, 30000)
    },
    async loadData() {
      this.loading = true
      try {
        const [bookingsRes, roomsRes, usersRes] = await Promise.all([
          bookingApi.getAll(),
          roomApi.getAll(),
          userApi.getAll()
        ])
        this.bookings = bookingsRes.data
        this.rooms = roomsRes.data
        this.users = usersRes.data
      } finally {
        this.loading = false
      }
    },
    getRoomNumber(roomId) {
      const room = this.rooms.find(r => r.id === roomId)
      return room ? room.roomNumber : '未知'
    },
    getUserName(userId) {
      const user = this.users.find(u => u.id === userId)
      return user ? user.name : '未知'
    },
    getRemainingTime(lockedAt) {
      if (!lockedAt) return '-'
      const lockedTime = new Date(lockedAt)
      const now = new Date()
      const diff = 30 * 60 * 1000 - (now - lockedTime)
      if (diff <= 0) return '即将超时'
      const minutes = Math.floor(diff / 60000)
      const seconds = Math.floor((diff % 60000) / 1000)
      return `${minutes}分${seconds}秒`
    },
    getStatusType(status) {
      const map = {
        'LOCKED': 'warning',
        'CONFIRMED': 'success',
        'CHECKED_IN': 'primary',
        'CHECKED_OUT': 'info',
        'CANCELLED': 'danger',
        'TIMEOUT_CANCELLED': 'danger'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'LOCKED': '已锁定',
        'CONFIRMED': '已确认',
        'CHECKED_IN': '已入住',
        'CHECKED_OUT': '已退房',
        'CANCELLED': '已取消',
        'TIMEOUT_CANCELLED': '超时取消'
      }
      return map[status] || status
    },
    pay(row) {
      this.selectedBooking = row
      this.payAmount = Number(row.totalPrice)
      this.payDialogVisible = true
    },
    async confirmPay() {
      try {
        await bookingApi.pay(this.selectedBooking.id, this.payAmount)
        this.payDialogVisible = false
        this.loadData()
        this.$message.success('支付成功，订单已确认！')
      } catch (e) {
        this.$message.error('支付失败：' + (e.response?.data || e.message))
      }
    },
    async checkIn(row) {
      try {
        await bookingApi.checkIn(row.id)
        this.loadData()
        this.$message.success('入住成功，房间已标记为已入住！')
      } catch (e) {
        this.$message.error('入住失败：' + (e.response?.data || e.message))
      }
    },
    async checkOut(row) {
      try {
        await bookingApi.checkOut(row.id)
        this.loadData()
        this.$message.success('退房成功，房间已进入待清洁状态！')
      } catch (e) {
        this.$message.error('退房失败：' + (e.response?.data || e.message))
      }
    },
    async cancel(row) {
      try {
        await this.$confirm('确定取消此订单吗？取消后房间将释放回空闲状态。', '提示', { confirmButtonText: '确定取消', cancelButtonText: '保留', type: 'warning' })
        await bookingApi.cancel(row.id, '用户取消')
        this.loadData()
        this.$message.success('订单已取消，房间已释放！')
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('取消失败：' + (e.response?.data || e.message))
        }
      }
    }
  }
}
</script>
