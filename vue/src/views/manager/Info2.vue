<template>
  <div style="width: 90%; margin: 0 auto">
    <div class="card" style="margin-bottom: 10px; display: flex; grid-gap: 20px; cursor: pointer" @click="router.push('/manager/infoDetail?id=' + item.id)" v-for="item in data.tableData">
      <img :src="item.img" alt="" style="width: 200px; height: 130px; border-radius: 5px">
      <div>
        <div style="font-size: 18px">{{ item.name }}</div>
        <div style="margin-top: 5px; text-align: justify; color: #666666" class="line3">{{ item.description }}</div>
        <div style="margin-top: 10px; display: flex; align-items: center; grid-gap: 20px; color: #666666">
          <div style="display: flex; align-items: center; grid-gap: 5px">
            <img :src="item.userAvatar" alt="" style="width: 25px; height: 25px; border-radius: 50%">
            <div>{{ item.username }}</div>
          </div>
          <div style="display: flex; align-items: center; grid-gap: 5px">
            <el-icon size="18"><View /></el-icon>
            <div>{{ item.views }}</div>
          </div>
        </div>
      </div>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>
  </div>
</template>

<script setup>

import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import router from "@/router/index.js";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 4,
  total: 0,
})

const load = () => {
  request.get('/info/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}

load()
</script>