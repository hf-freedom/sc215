<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>价格规则管理</span>
          <el-button type="primary" @click="resetToDefault">恢复默认规则</el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <span>会员折扣规则</span>
            </template>
            <el-form :model="memberRules" label-width="120px">
              <el-form-item label="普通会员">
                <el-slider v-model="memberRules.NORMAL" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    {{ (value / 100).toFixed(2) }} 折
                  </template>
                </el-slider>
              </el-form-item>
              <el-form-item label="银卡会员">
                <el-slider v-model="memberRules.SILVER" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    {{ (value / 100).toFixed(2) }} 折
                  </template>
                </el-slider>
              </el-form-item>
              <el-form-item label="金卡会员">
                <el-slider v-model="memberRules.GOLD" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    {{ (value / 100).toFixed(2) }} 折
                  </template>
                </el-slider>
              </el-form-item>
              <el-form-item label="白金会员">
                <el-slider v-model="memberRules.PLATINUM" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    {{ (value / 100).toFixed(2) }} 折
                  </template>
                </el-slider>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <span>日期加价规则</span>
            </template>
            <el-form :model="dateRules" label-width="120px">
              <el-form-item label="周末加价">
                <el-slider v-model="dateRules.weekendSurcharge" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    +{{ value }}%
                  </template>
                </el-slider>
              </el-form-item>
              <el-form-item label="节假日加价">
                <el-slider v-model="dateRules.holidaySurcharge" :min="0" :max="100" :step="5" show-input>
                  <template #default="{ value }">
                    +{{ value }}%
                  </template>
                </el-slider>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>

      <el-row style="margin-top: 20px">
        <el-col :span="24">
          <el-card shadow="hover">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span>节假日配置</span>
                <el-button type="primary" size="small" @click="showHolidayDialog">添加节假日</el-button>
              </div>
            </template>
            <el-table :data="holidays" stripe style="width: 100%">
              <el-table-column prop="name" label="节日名称" width="150" />
              <el-table-column prop="date" label="日期" width="150" />
              <el-table-column prop="description" label="描述" />
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button size="small" type="danger" @click="deleteHoliday(scope.$index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row style="margin-top: 20px">
        <el-col :span="24">
          <el-card shadow="hover">
            <template #header>
              <span>价格计算器 - 预览</span>
            </template>
            <el-form :inline="true" :model="pricePreview" label-width="100px">
              <el-form-item label="基础房价">
                <el-input-number v-model="pricePreview.basePrice" :min="0" style="width: 120px" />
              </el-form-item>
              <el-form-item label="会员等级">
                <el-select v-model="pricePreview.memberLevel" placeholder="请选择">
                  <el-option label="普通会员" value="NORMAL" />
                  <el-option label="银卡会员" value="SILVER" />
                  <el-option label="金卡会员" value="GOLD" />
                  <el-option label="白金会员" value="PLATINUM" />
                </el-select>
              </el-form-item>
              <el-form-item label="入住日期">
                <el-date-picker v-model="pricePreview.checkInDate" type="date" placeholder="选择日期" />
              </el-form-item>
              <el-form-item label="入住天数">
                <el-input-number v-model="pricePreview.days" :min="1" :max="30" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="calculatePreviewPrice">计算</el-button>
              </el-form-item>
            </el-form>
            <div v-if="previewResult" style="margin-top: 20px; padding: 20px; background: #f5f7fa; border-radius: 8px">
              <h4>价格明细</h4>
              <p>基础总价：¥{{ previewResult.baseTotal }}</p>
              <p>会员折扣：{{ previewResult.memberDiscountText }}</p>
              <p>周末加价：{{ previewResult.weekendDays }}天 × {{ dateRules.weekendSurcharge }}% = +¥{{ previewResult.weekendSurcharge }}</p>
              <p>节假日加价：{{ previewResult.holidayDays }}天 × {{ dateRules.holidaySurcharge }}% = +¥{{ previewResult.holidaySurcharge }}</p>
              <p style="font-size: 20px; font-weight: bold; color: #409eff; margin-top: 10px">
                最终总价：¥{{ previewResult.finalPrice }}
              </p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="holidayDialogVisible" title="添加节假日" width="500px">
      <el-form :model="newHoliday" label-width="100px">
        <el-form-item label="节日名称">
          <el-input v-model="newHoliday.name" placeholder="如：元旦、春节" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="newHoliday.date" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="newHoliday.description" type="textarea" placeholder="可选描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="holidayDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addHoliday">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'PriceRules',
  data() {
    return {
      memberRules: {
        NORMAL: 100,
        SILVER: 95,
        GOLD: 90,
        PLATINUM: 85
      },
      dateRules: {
        weekendSurcharge: 20,
        holidaySurcharge: 50
      },
      holidays: [
        { name: '元旦', date: '2026-01-01', description: '新年第一天' },
        { name: '春节', date: '2026-02-17', description: '农历新年' },
        { name: '国庆节', date: '2026-10-01', description: '国庆假期' },
        { name: '劳动节', date: '2026-05-01', description: '五一劳动节' },
        { name: '圣诞节', date: '2026-12-25', description: '圣诞节' }
      ],
      holidayDialogVisible: false,
      newHoliday: {
        name: '',
        date: null,
        description: ''
      },
      pricePreview: {
        basePrice: 299,
        memberLevel: 'NORMAL',
        checkInDate: null,
        days: 2
      },
      previewResult: null
    }
  },
  mounted() {
    this.loadRules()
  },
  methods: {
    loadRules() {
      const saved = localStorage.getItem('hotelPriceRules')
      if (saved) {
        const rules = JSON.parse(saved)
        this.memberRules = rules.memberRules || this.memberRules
        this.dateRules = rules.dateRules || this.dateRules
        this.holidays = rules.holidays || this.holidays
      }
    },
    saveRules() {
      const rules = {
        memberRules: this.memberRules,
        dateRules: this.dateRules,
        holidays: this.holidays
      }
      localStorage.setItem('hotelPriceRules', JSON.stringify(rules))
      this.$message.success('价格规则已保存')
    },
    resetToDefault() {
      this.$confirm('确定恢复默认价格规则吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.memberRules = { NORMAL: 100, SILVER: 95, GOLD: 90, PLATINUM: 85 }
        this.dateRules = { weekendSurcharge: 20, holidaySurcharge: 50 }
        this.holidays = [
          { name: '元旦', date: '2026-01-01', description: '新年第一天' },
          { name: '春节', date: '2026-02-17', description: '农历新年' },
          { name: '国庆节', date: '2026-10-01', description: '国庆假期' },
          { name: '劳动节', date: '2026-05-01', description: '五一劳动节' },
          { name: '圣诞节', date: '2026-12-25', description: '圣诞节' }
        ]
        this.saveRules()
      }).catch(() => {})
    },
    showHolidayDialog() {
      this.newHoliday = { name: '', date: null, description: '' }
      this.holidayDialogVisible = true
    },
    addHoliday() {
      if (!this.newHoliday.name || !this.newHoliday.date) {
        this.$message.warning('请填写节日名称和日期')
        return
      }
      const dateStr = new Date(this.newHoliday.date).toISOString().split('T')[0]
      this.holidays.push({
        ...this.newHoliday,
        date: dateStr
      })
      this.holidayDialogVisible = false
      this.saveRules()
    },
    deleteHoliday(index) {
      this.$confirm('确定删除此节假日吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.holidays.splice(index, 1)
        this.saveRules()
      }).catch(() => {})
    },
    calculatePreviewPrice() {
      if (!this.pricePreview.checkInDate) {
        this.$message.warning('请选择入住日期')
        return
      }
      
      const baseTotal = this.pricePreview.basePrice * this.pricePreview.days
      const memberDiscount = this.memberRules[this.pricePreview.memberLevel] / 100
      const memberDiscountText = `${this.memberRules[this.pricePreview.memberLevel]}%`
      
      let weekendDays = 0
      let holidayDays = 0
      const checkIn = new Date(this.pricePreview.checkInDate)
      const holidayDates = this.holidays.map(h => h.date)
      
      for (let i = 0; i < this.pricePreview.days; i++) {
        const currentDay = new Date(checkIn)
        currentDay.setDate(currentDay.getDate() + i)
        const dayOfWeek = currentDay.getDay()
        const dateStr = currentDay.toISOString().split('T')[0]
        
        if (dayOfWeek === 0 || dayOfWeek === 6) {
          weekendDays++
        }
        if (holidayDates.includes(dateStr)) {
          holidayDays++
        }
      }
      
      const weekendSurcharge = Math.round(this.pricePreview.basePrice * weekendDays * (this.dateRules.weekendSurcharge / 100))
      const holidaySurcharge = Math.round(this.pricePreview.basePrice * holidayDays * (this.dateRules.holidaySurcharge / 100))
      
      const afterDiscount = Math.round(baseTotal * memberDiscount)
      const finalPrice = afterDiscount + weekendSurcharge + holidaySurcharge
      
      this.previewResult = {
        baseTotal,
        memberDiscountText,
        weekendDays,
        weekendSurcharge,
        holidayDays,
        holidaySurcharge,
        finalPrice
      }
    }
  },
  watch: {
    memberRules: {
      handler() { this.saveRules() },
      deep: true
    },
    dateRules: {
      handler() { this.saveRules() },
      deep: true
    }
  }
}
</script>
