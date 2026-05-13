<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>房间管理</span>
          <el-button type="primary" @click="showAddDialog">添加房间</el-button>
        </div>
      </template>
      
      <el-table :data="rooms" stripe style="width: 100%">
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="roomTypeId" label="房型ID" width="100" />
        <el-table-column label="房型" width="120">
          <template #default="scope">
            {{ getRoomTypeName(scope.row.roomTypeId) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" type="success" @click="showBookingDialog(scope.row)" :disabled="scope.row.status !== 'AVAILABLE'">
              锁定预订
            </el-button>
            <el-button size="small" type="warning" @click="setRoomStatus(scope.row, 'MAINTENANCE')" :disabled="scope.row.status === 'MAINTENANCE' || scope.row.status === 'OCCUPIED'">
              设为维修
            </el-button>
            <el-button size="small" type="danger" @click="deleteRoom(scope.row.id)" :disabled="scope.row.status !== 'AVAILABLE' && scope.row.status !== 'MAINTENANCE'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="addDialogVisible" title="添加房间" width="500px">
      <el-form :model="roomForm" label-width="100px">
        <el-form-item label="房间号">
          <el-input v-model="roomForm.roomNumber" />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input v-model="roomForm.floor" />
        </el-form-item>
        <el-form-item label="房型">
          <el-select v-model="roomForm.roomTypeId" placeholder="请选择房型">
            <el-option v-for="type in roomTypes" :key="type.id" :label="type.name" :value="type.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roomForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addRoom">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bookingDialogVisible" title="预订房间 - 先锁定后支付" width="650px">
      <el-form :model="bookingForm" label-width="120px">
        <el-form-item label="房间号">
          <el-input :value="selectedRoom?.roomNumber" disabled />
        </el-form-item>
        <el-form-item label="房型">
          <el-input :value="getRoomTypeName(selectedRoom?.roomTypeId)" disabled />
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="bookingForm.userId" placeholder="请选择用户" style="width: 100%" @change="calculatePrice">
            <el-option v-for="user in users" :key="user.id" :label="user.name + ' (' + getMemberLevelText(user.memberLevel) + ')'" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住日期">
          <el-date-picker v-model="bookingForm.checkInDate" type="date" placeholder="选择日期" style="width: 100%" @change="calculatePrice" />
        </el-form-item>
        <el-form-item label="退房日期">
          <el-date-picker v-model="bookingForm.checkOutDate" type="date" placeholder="选择日期" style="width: 100%" @change="calculatePrice" />
        </el-form-item>
        <el-form-item label="入住人数">
          <el-input-number v-model="bookingForm.guestCount" :min="1" />
        </el-form-item>
        <el-form-item label="预估总价">
          <el-input :value="'¥' + estimatedPrice" disabled>
            <template #append>
              <span style="color: #909399; font-size: 12px">会员折扣已应用</span>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <div style="background: #f0f9eb; padding: 15px; border-radius: 4px; margin: 10px 0">
        <p style="margin: 0; color: #67c23a">
          <strong>💡 预订说明：</strong><br>
          1. 点击"锁定房间"后，房间将被锁定30分钟<br>
          2. 请在30分钟内前往"预订管理"完成支付<br>
          3. 超时未支付将自动取消并释放房间
        </p>
      </div>
      <template #footer>
        <el-button @click="bookingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createBooking" :disabled="!canBook">锁定房间</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { roomApi, roomTypeApi, userApi, bookingApi } from '../api'

export default {
  name: 'Rooms',
  data() {
    return {
      rooms: [],
      roomTypes: [],
      users: [],
      addDialogVisible: false,
      bookingDialogVisible: false,
      selectedRoom: null,
      estimatedPrice: 0,
      roomForm: {
        roomNumber: '',
        floor: '',
        roomTypeId: null,
        description: ''
      },
      bookingForm: {
        roomId: null,
        userId: null,
        checkInDate: null,
        checkOutDate: null,
        guestCount: 1
      }
    }
  },
  computed: {
    canBook() {
      return this.bookingForm.userId && this.bookingForm.checkInDate && this.bookingForm.checkOutDate
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [roomsRes, typesRes, usersRes] = await Promise.all([
        roomApi.getAll(),
        roomTypeApi.getAll(),
        userApi.getAll()
      ])
      this.rooms = roomsRes.data
      this.roomTypes = typesRes.data
      this.users = usersRes.data
    },
    getRoomTypeName(typeId) {
      const type = this.roomTypes.find(t => t.id === typeId)
      return type ? type.name : '未知房型'
    },
    getMemberLevelText(level) {
      const map = {
        'NORMAL': '普通会员',
        'SILVER': '银卡会员',
        'GOLD': '金卡会员',
        'PLATINUM': '白金会员'
      }
      return map[level] || level
    },
    getStatusType(status) {
      const map = {
        'AVAILABLE': 'success',
        'BOOKED': 'warning',
        'OCCUPIED': 'primary',
        'CLEANING': 'info',
        'MAINTENANCE': 'danger'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'AVAILABLE': '空闲',
        'BOOKED': '已预订',
        'OCCUPIED': '已入住',
        'CLEANING': '待清洁',
        'MAINTENANCE': '维修中'
      }
      return map[status] || status
    },
    calculatePrice() {
      if (!this.bookingForm.userId || !this.bookingForm.checkInDate || !this.bookingForm.checkOutDate || !this.selectedRoom) {
        this.estimatedPrice = 0
        return
      }
      const roomType = this.roomTypes.find(t => t.id === this.selectedRoom.roomTypeId)
      const user = this.users.find(u => u.id === this.bookingForm.userId)
      if (!roomType) {
        this.estimatedPrice = 0
        return
      }
      const checkIn = new Date(this.bookingForm.checkInDate)
      const checkOut = new Date(this.bookingForm.checkOutDate)
      const days = Math.ceil((checkOut - checkIn) / (1000 * 60 * 60 * 24))
      if (days <= 0) {
        this.estimatedPrice = 0
        return
      }
      let basePrice = roomType.basePrice * days
      const discountMap = { 'NORMAL': 1, 'SILVER': 0.95, 'GOLD': 0.9, 'PLATINUM': 0.85 }
      const discount = user && discountMap[user.memberLevel] ? discountMap[user.memberLevel] : 1
      let totalPrice = basePrice * discount
      for (let i = 0; i < days; i++) {
        const currentDay = new Date(checkIn)
        currentDay.setDate(currentDay.getDate() + i)
        const dayOfWeek = currentDay.getDay()
        if (dayOfWeek === 0 || dayOfWeek === 6) {
          totalPrice += roomType.basePrice * 0.2 * discount
        }
      }
      this.estimatedPrice = Math.round(totalPrice)
    },
    async setRoomStatus(room, status) {
      try {
        await this.$confirm(`确定将房间 ${room.roomNumber} 设为${this.getStatusText(status)}吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
        await roomApi.updateStatus(room.id, status)
        this.loadData()
        this.$message.success('状态更新成功')
      } catch (e) {
      }
    },
    showAddDialog() {
      this.roomForm = { roomNumber: '', floor: '', roomTypeId: null, description: '' }
      this.addDialogVisible = true
    },
    async addRoom() {
      await roomApi.create(this.roomForm)
      this.addDialogVisible = false
      this.loadData()
      this.$message.success('添加成功')
    },
    async deleteRoom(id) {
      await this.$confirm('确定删除此房间吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
      await roomApi.delete(id)
      this.loadData()
      this.$message.success('删除成功')
    },
    showBookingDialog(room) {
      this.selectedRoom = room
      this.estimatedPrice = 0
      this.bookingForm = {
        roomId: room.id,
        userId: null,
        checkInDate: null,
        checkOutDate: null,
        guestCount: 1
      }
      this.bookingDialogVisible = true
    },
    async createBooking() {
      const data = {
        ...this.bookingForm,
        checkInDate: this.bookingForm.checkInDate?.toISOString().split('T')[0],
        checkOutDate: this.bookingForm.checkOutDate?.toISOString().split('T')[0]
      }
      const res = await bookingApi.lock(data)
      this.bookingDialogVisible = false
      this.loadData()
      await this.$message({
        type: 'success',
        message: `预订锁定成功！订单号：${res.data.id}，请前往预订管理页面完成支付`,
        duration: 5000
      })
    }
  }
}
</script>
