<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.name" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入设备名称查询"></el-input>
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
        <el-table-column prop="reason" label="申请原因" />
        <el-table-column prop="time" label="申请时间" />
        <el-table-column prop="status" label="状态">
          <template v-slot="scope">
            <el-tag type="warning" v-if="scope.row.status === '待审核'">{{ scope.row.status }}</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已通过'">{{ scope.row.status }}</el-tag>
            <el-tag type="danger" v-if="scope.row.status === '已拒绝'">{{ scope.row.status }}</el-tag>
            <el-tag type="info" v-if="scope.row.status === '已归还'">{{ scope.row.status }}</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已报修'">{{ scope.row.status }}</el-tag>
            <el-tag v-if="scope.row.status === '报修完成'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="审核内容" />
        <el-table-column label="操作" width="250" fixed="right">
          <template v-slot="scope">
            <el-button plain v-if="data.user.role === 'USER'" type="warning" @click="fixInit(scope.row)" :disabled="scope.row.status !== '已通过'">报修</el-button>
            <el-button plain v-if="data.user.role === 'USER'" type="primary" @click="returns(scope.row)" :disabled="!(scope.row.status === '已通过' || scope.row.status === '报修完成')">归还</el-button>
            <el-button plain v-if="data.user.role === 'USER'" :disabled="scope.row.status !== '待审核'" type="info" @click="init(scope.row)">编辑</el-button>
            <el-button plain type="success" v-if="data.user.role === 'ADMIN'" @click="applyInit(scope.row)" :disabled="scope.row.status !== '待审核'">审核</el-button>
            <el-button plain type="danger" v-if="data.user.role === 'ADMIN'" @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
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
          <el-button type="primary" @click="update">确 定</el-button>
        </span>
      </template>
    </el-dialog>

<el-dialog title="审核信息" v-model="data.formVisible2" width="40%" destroy-on-close>
  <el-form ref="formRef2" :rules="data.rules2" :model="data.form" label-width="80px" style="padding: 20px">
    <el-form-item prop="status" label="审核状态">
      <el-select v-model="data.form.status" placeholder="请选择审核状态">
        <el-option label="已通过" value="已通过"/>
        <el-option label="已拒绝" value="已拒绝"/>
      </el-select>
    </el-form-item>
    <el-form-item prop="content" label="审核说明">
      <el-input type="textarea" :rows="4" v-model="data.form.content" placeholder="请输入审核说明"></el-input>
    </el-form-item>
  </el-form>
  <template #footer>
    <span class="dialog-footer">
      <el-button @click="data.formVisible2 = false">取 消</el-button>
      <el-button type="primary" @click="check">确 定</el-button>
    </span>
  </template>
</el-dialog>

<el-dialog title="设备报修" v-model="data.formVisible3" width="40%" destroy-on-close>
  <el-form ref="formRef3" :rules="data.rules3" :model="data.form3" label-width="80px" style="padding: 20px">
    <el-form-item prop="type" label="报修类型">
      <el-select v-model="data.form3.type" placeholder="请选择审核状态">
        <el-option label="轻微" value="轻微"/>
        <el-option label="一般" value="一般"/>
        <el-option label="重要" value="重要"/>
        <el-option label="紧急" value="紧急"/>
      </el-select>
    </el-form-item>
    <el-form-item prop="content" label="问题描述">
      <el-input type="textarea" :rows="4" v-model="data.form3.content" placeholder="请输入问题描述"></el-input>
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
      <el-button @click="data.formVisible2 = false">取 消</el-button>
      <el-button type="primary" @click="fixSubmit">提 交</el-button>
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
const formRef2 = ref()
const formRef3 = ref()
const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  formVisible2: false,
  formVisible3: false,
  form3: {},
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  name: null,
  rules: {
    reason: [
      { required: true, message: '请输入申请原因', trigger: 'blur' }
    ],
  },
  rules2: {
    status: [
      { required: true, message: '请选择审核状态', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请填写审核说明', trigger: 'blur' }
    ],
    },
    rules3: {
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
        ids: [],
})

const load = () => {
  request.get('/apply/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      deviceName: data.name
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}

const init = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}
const applyInit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.form.status = null
  data.formVisible2 = true
}
const fixInit = (row) => {
  data.form3.userId = row.userId
  data.form3.deviceId = row.deviceId
  data.formVisible3 = true
}

const update = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.put('/apply/update', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('操作成功')
          data.formVisible = false
          load()
        }
      })
    }
  })
}
const check = () => {
  formRef2.value.validate(valid => {
    if (valid) {
      request.put('/apply/update', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('操作成功')
          data.formVisible2 = false
          load()
        }
      })
    }
  })
}


const fixSubmit = () => {
  formRef3.value.validate(valid => {
    if (valid) {
      data.form3.status = '已报修'
      request.post('/fix/add', data.form3).then(res => {
        if (res.code === '200') {
          ElMessage.success('报修成功，等待管理员分配维修员')
          load()
          data.formVisible3 = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
const returns = (row) => {
   data.form = JSON.parse(JSON.stringify(row))
   data.form.status = '已归还'
   request.put('/apply/update', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('操作成功')
            data.formVisible = false
            load()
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
    request.delete("/apply/delete/batch", {data: data.ids}).then(res => {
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


const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      update()

    }


  })

}

const handleImgUpload = (res) => {
   data.form3.img = res.data

}
const reset = () => {
  data.name = null
  load()
}

load()
</script>