<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.deviceName" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入设备名称"></el-input>
      <el-input v-model="data.userName" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入报修学生名称"></el-input>

      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin: 0 10px" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">

      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table stripe :data="data.tableData" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="userName" label="学生名称" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="type" label="报修类型" >
        <template v-slot="scope">
                    <el-tag type="warning" v-if="scope.row.type === '轻微'">{{ scope.row.type }}</el-tag>

                    <el-tag type="danger" v-if="scope.row.type === '紧急'">{{ scope.row.type }}</el-tag>
                    <el-tag type="info" v-if="scope.row.type === '一般'">{{ scope.row.type }}</el-tag>
                    <el-tag type="primary" v-if="scope.row.type === '重要'">{{ scope.row.type }}</el-tag>

        </template>

        </el-table-column>
        <el-table-column prop="content" label="问题描述" />
        <el-table-column prop="img" label="报修图片" width="80">
                   <template v-slot="scope">
                              <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.img"
                                        :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported></el-image>
                   </template>
        </el-table-column>
        <el-table-column prop="time" label="报修时间" />
        <el-table-column prop="status" label="状态">
          <template v-slot="scope">
            <el-tag type="info" v-if="scope.row.status === '已报修'">{{ scope.row.status }}</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '维修中'">{{ scope.row.status }}</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">{{ scope.row.status }}</el-tag>

          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template v-slot="scope">
          <el-button plain v-if="data.user.role === 'USER'" :disabled="scope.row.status !== '已报修'" type="info" @click="fixInit(scope.row)">编辑</el-button>
          <el-button plain v-if="data.user.role === 'ADMIN'" :disabled="scope.row.status !== '已报修'" type="info" @click="allocationInit(scope.row)">分配</el-button>

          <el-button plain type="danger" v-if="data.user.role === 'ADMIN'" @click="del(scope.row.id)">删除</el-button>

          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>

    <el-dialog title="设备报修" v-model="data.formVisible" width="40%" destroy-on-close>
          <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 20px">
            <el-form-item prop="type" label="报修类型">
              <el-select v-model="data.form.type" placeholder="请选择报修类型">
                <el-option label="轻微" value="轻微"/>
                <el-option label="一般" value="一般"/>
                <el-option label="重要" value="重要"/>
                <el-option label="紧急" value="紧急"/>
              </el-select>
            </el-form-item>
            <el-form-item prop="content" label="问题描述">
              <el-input type="textarea" :rows="4" v-model="data.form.content" placeholder="请输入问题描述"></el-input>
            </el-form-item>
            <el-form-item prop="img" label="报修图片">
              <el-upload
                  :action="baseUrl + '/files/upload'"
                  :on-success="handleImgUpload"
                  list-type="picture"
              >
                <el-button type="primary">点击上传</el-button>
              </el-upload>
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="data.formVisible = false">取 消</el-button>
              <el-button type="primary" @click="fixSubmit">提 交</el-button>
            </span>
          </template>
        </el-dialog>

        <el-dialog title="报修分配" v-model="data.formVisible2" width="40%" destroy-on-close>
                  <el-form ref="formRef2" :rules="data.rules2" :model="data.formAllocation" label-width="80px" style="padding: 20px">
                    <el-form-item prop="repairerId" label="维修员">
                      <el-select v-model="data.formAllocation.repairerId" placeholder="请选择维修员">
                                            <el-option
                                                v-for="item in data.repairerData"
                                                :key="item.id"
                                                :label="item.name"
                                                :value="item.id"
                                            />
                                </el-select>
                    </el-form-item>
                    </el-form>

                  <template #footer>
                    <span class="dialog-footer">
                      <el-button @click="data.formVisible2 = false">取 消</el-button>
                      <el-button type="primary" @click="allocation">保 存</el-button>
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
const formRef2 = ref()
const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  formVisible2: false,

  form: {},
  formAllocation: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  title: null,
  ids: [],
  rules: {
          type: [
            { required: true, message: '请选择报修类型', trigger: 'blur' }
          ],
          content: [
            { required: true, message: '请填写报修描述', trigger: 'blur' }
          ],
          img: [
            { required: true, message: '请上传报修图片', trigger: 'blur' }
          ],
          },
  rules2: {
            repairerId: [
              { required: true, message: '请选择维修员', trigger: 'blur' }
            ],

            },
  repairerData: [],
  deviceName: null,
  userName: null,

})

const loadRepairer = () => {
   request.get('/repairer/selectAll').then(res =>{
     if (res.code === '200') {
        data.repairerData = res.data
     }else{
      ElMessage.error(res.msg)
     }


   })

}
loadRepairer()

const load = () => {
  request.get('/fix/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      deviceName: data.deviceName,
      userName: data.userName
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}
const fixInit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}
const allocationInit = (row) => {
  // 先加这一行清空旧数据
  data.formAllocation = {}
  // 下面的保留，不变
  data.formAllocation.userId = row.userId
  data.formAllocation.fixId = row.id
  data.formAllocation.status = '维修中'
  // 再加这一行初始化维修员ID
  data.formAllocation.repairerId = ''
  data.formVisible2 = true
}


const allocation = () => {
  formRef2.value.validate(valid => {
      if (valid) {
        request.post('/fixRecord/add',data.formAllocation).then(res =>{
          if (res.code === '200'){
            ElMessage.success('分配成功，等待维修员维修')
            load()
            data.formVisible2 = false

          }else{
            ElMessage.error(res.msg)
          }
        })

      }
    })
}
const fixSubmit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.put('/fix/update', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('更新成功')
          load()
          data.formVisible = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/apply/delete/' + id).then(res => {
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
    request.delete("/fix/delete/batch", {data: data.ids}).then(res => {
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

const handleImgUpload = (res) => {
   data.form.img = res.data

}
const reset = () => {
  data.deviceName = null
  data.userName = null
  load()
}
load()
</script>