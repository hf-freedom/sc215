<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #545c64">
      <el-menu
        :default-active="activeMenu"
        router
        style="border-right: none"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/rooms">
          <span>房间管理</span>
        </el-menu-item>
        <el-menu-item index="/room-types">
          <span>房型管理</span>
        </el-menu-item>
        <el-menu-item index="/bookings">
          <span>预订管理</span>
        </el-menu-item>
        <el-menu-item index="/cleaning">
          <span>保洁管理</span>
        </el-menu-item>
        <el-menu-item index="/statistics">
          <span>统计报表</span>
        </el-menu-item>
        <el-menu-item index="/price-rules">
          <span>价格规则</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background-color: #b3c0d1; text-align: right; font-size: 20px; padding-right: 20px; line-height: 60px">
        <span style="float: left; font-weight: bold; color: #333">🏨 酒店预订管理系统</span>
      </el-header>
      <el-main style="background-color: #f5f7fa">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: 'App',
  computed: {
    activeMenu() {
      return this.$route.path
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
