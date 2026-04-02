<template>
  <div>
    <el-row :gutter ="10">
      <el-col :span="5" v-for="item in data.tableData" style="margin-bottom: 10px">
        <div class="card">
           <img :src="item.img" alt="" style="width: 100%; height: 150px; border-radius: 5px">
           <div>设备分类：<span style="color: #666666">{{item.categoryName}}</span></div>
           <div style="margin-top: 5px">设备名称：<span style="color: #666666">{{item.name}}</span></div>
           <div style="margin-top: 5px" class="line1">设备型号：<span style="color: #666666">{{item.type}}</span></div>
           <div style="margin-top: 5px" class="line1">
             <span>设备描述：</span>
                         <el-popover
                             :content="item.description"
                             placement="top-start"
                             :width:="500"
                         >
                           <template #reference>
                             <span style="color: #666666; cursor: pointer">{{ item.description }}</span>
                           </template>
                         </el-popover>
                       </div>
           <div style="margin-top: 5px">设备数量：<span style="color: #666666">{{item.num}}</span></div>
           <div style="margin-top: 10px; text-align: center">
             <el-button type="primary" @click="init(item.id)" :disabled="item.num === 0">申请</el-button>
           </div>
        </div>

      </el-col>

    </el-row>
     <div class="card" v-if="data.total">
          <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
        </div>

      <el-dialog title="申请信息" v-model="data.formVisible" width="40%" destroy-on-close>
        <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 20px">
          <el-form-item prop="reason" label="申请原因">
            <el-input type="textarea" :rows="4" v-model="data.form.reason" placeholder="请输入申请原因"></el-input>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="data.formVisible = false">取 消</el-button>
            <el-button type="primary" @click="submit">确 定</el-button>
          </span>
        </template>
      </el-dialog>

  </div>
</template>

<script setup>

import {reactive,ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";

const formRef = ref()


const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  form: {},
  formVisible: false,
 rules: {
     reason: [
       { required: true, message: '请输入申请原因', trigger: 'blur' }
     ],
   }
 })
const load = () => {
  request.get('/device/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}
const init = (deviceId) => {
   data.form = {}
   data.form.deviceId = deviceId
   data.formVisible = true

}
const submit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.userId = data.user.id
      data.form.status = '待审核'
      request.post('/apply/add', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('申请成功，等待管理员审核')
          data.formVisible = false
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
load()
</script>
<style>
.el-col-5 {
  width: 20%;
  max-width: 20%;
}
</style>