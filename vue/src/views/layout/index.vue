<template>
  <div class="page-shell">
    <router-view />

    <van-tabbar route>
      <van-tabbar-item replace to="/home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/health" icon="chart-trending-o">健康</van-tabbar-item>
      <van-tabbar-item replace to="/chat" icon="chat-o">AI 助手</van-tabbar-item>
      <van-tabbar-item replace to="/appointment" icon="calendar-o">预约</van-tabbar-item>
      <van-tabbar-item replace to="/activity" icon="friends-o">活动</van-tabbar-item>
      <van-tabbar-item replace to="/user" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>
