<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
       <el-input v-model="data.userName" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入报修学生名称"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin: 0 10px" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px" v-if="data.user.role === 'ADMIN'">

      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table stripe :data="data.tableData" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" v-if="data.user.role === 'ADMIN'"/>

        <el-table-column prop="userName" label="学生名称" />
                <el-table-column prop="deviceName" label="设备名称" />
                <el-table-column prop="deviceImg" label="设备图片" width="80">
                  <template v-slot="scope">
                    <el-image style="width: 60px; height: 60px; border-radius: 5px; display: block" v-if="scope.row.deviceImg"
                              :src="scope.row.deviceImg" :preview-src-list="[scope.row.deviceImg]" preview-teleported></el-image>
                  </template>
                </el-table-column>
                <el-table-column prop="repairerName" label="维修员" />
                <el-table-column prop="score" label="反馈评分" />
                <el-table-column prop="content" label="反馈内容" />
                <el-table-column prop="time" label="反馈时间" />
                <el-table-column prop="replyContent" label="回复内容" />
                <el-table-column prop="replyTime" label="回复时间" />



        <el-table-column label="操作" width="200" fixed="right">
          <template v-slot="scope">

          <el-button plain type="danger" v-if="data.user.role === 'ADMIN'" @click="del(scope.row.id)">删除</el-button>
          <el-button plain type="success" :disabled = "scope.row.replyContent" v-if="data.user.role === 'REPAIRER'" @click="replyInit(scope.row)">回复</el-button>

          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>

    <el-dialog title="回复信息" v-model="data.formVisible" width="40%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="95px" style="padding: 20px">
        <el-form-item prop="replyContent" label="回复内容">
          <el-input type="textarea" :rows="3" v-model="data.form.replyContent" placeholder="请输入回复内容"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>


      </div>
    </template>

<script setup>

import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";
const formRef = ref()



const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  userName: null,
  ids: [],
  rules: {
    replyContent: [
      { required: true, message: '请输入维修说明', trigger: 'blur' }
    ],
  },
})

const load = () => {
  request.get('/feedback/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userName: data.userName
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}

const replyInit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.put('/feedback/update', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('更新成功')
          data.formVisible = false
          load()
        }
      })
    }
  })
}

const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/feedback/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}
const delBatch = () => {
  if (!data.ids.length) {
    ElMessage.warning("请选择数据")
    return
  }
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/feedback/delete/batch", {data: data.ids}).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}
const handleSelectionChange = (rows) => {
  data.ids = rows.map(v => v.id)
}

const reset = () => {
  data.userName = null
  load()
}

load()
</script>