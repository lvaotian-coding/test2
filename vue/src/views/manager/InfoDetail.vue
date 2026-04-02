<template>
  <div style="width: 80%; margin: 0 auto">
    <div class="card" style="padding: 40px">
      <div style="text-align: center; font-size: 18px; font-weight: bold">{{ data.infoData.name }}</div>
      <div style="margin-top: 20px; display: flex; align-items: center; justify-content: center; grid-gap: 20px; color: #666666">
        <div>发布人：{{ data.infoData.username }}</div>
        <div>{{ data.infoData.time }}</div>
        <div style="display: flex; align-items: center; grid-gap: 5px">
          <el-icon size="18"><View /></el-icon>
          <div>{{ data.infoData.views }}</div>
        </div>
      </div>
      <div style="margin-top: 30px" v-html="data.infoData.content"></div>
    </div>
  </div>
</template>

<script setup>

import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import router from "@/router/index.js";

const data = reactive({
  infoId: router.currentRoute.value.query.id,
  infoData: {},
})

const loadInfo = () => {
  request.get('/info/selectById/' + data.infoId).then(res => {
    if (res.code === '200') {
      data.infoData = res.data
      data.infoData.views = data.infoData.views + 1
      request.put('/info/update', data.infoData)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadInfo()
</script>




