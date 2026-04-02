<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.repairerName" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入维修员名称"></el-input>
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
        <el-table-column prop="repairerName" label="维修员" />
        <el-table-column prop="userName" label="学生名称" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="repairerPhone" label="联系方式" />
        <el-table-column prop="fixContent" label="问题描述" />
        <el-table-column prop="start" label="开始时间" />
        <el-table-column prop="end" label="结束时间" />


        <el-table-column prop="content" label="材料说明" />
        <el-table-column prop="img" label="报修图片" width="80">
                   <template v-slot="scope">
                              <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.fixImg"
                                        :src="scope.row.fixImg" :preview-src-list="[scope.row.fixImg]" preview-teleported></el-image>
                   </template>
        </el-table-column>
         <el-table-column prop="img" label="维修后图片" width="80">
                           <template v-slot="scope">
                                      <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.img"
                                                :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported></el-image>
                           </template>
         </el-table-column>

        <el-table-column prop="status" label="状态">
          <template v-slot="scope">

            <el-tag type="primary" v-if="scope.row.status === '维修中'">{{ scope.row.status }}</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">{{ scope.row.status }}</el-tag>

          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template v-slot="scope">
          <el-button plain type="primary" v-if="data.user.role === 'REPAIRER'" :disabled="scope.row.status === '已完成'" @click="repairInit(scope.row)">维修记录</el-button>

          <el-button plain type="danger" v-if="data.user.role === 'ADMIN'" @click="del(scope.row.id)">删除</el-button>
          <el-button plain type="success" v-if="data.user.role === 'USER'" :disabled="scope.row.status !== '已完成'" @click="replyInit(scope.row)">反馈说明</el-button>

          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>

    <el-dialog title="维修信息" v-model="data.formVisible" width="40%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="95px" style="padding: 20px">
        <el-form-item prop="content" label="维修说明">
          <el-input type="textarea" :rows="3" v-model="data.form.content" placeholder="请输入维修说明"></el-input>
        </el-form-item>
        <el-form-item prop="img" label="维修后图片">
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
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog title="反馈信息" v-model="data.formVisible2" width="40%" destroy-on-close>
      <el-form ref="formRef2" :model="data.form2" :rules="data.rules2" label-width="95px" style="padding: 20px">
        <el-form-item prop="content" label="反馈内容">
          <el-input type="textarea" :rows="3" v-model="data.form2.content" placeholder="请输入反馈内容"></el-input>
        </el-form-item>
        <el-form-item prop="score" label="维修评分">
          <el-rate v-model="data.form2.score" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible2 = false">取 消</el-button>
          <el-button type="primary" @click="save2">确 定</el-button>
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
  form2: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  repairerName: null,
  userName: null,
  ids: [],
  rules: {
    content: [
      { required: true, message: '请输入维修说明', trigger: 'blur' }
    ],
    img: [
      {
        required: true, message: '请上传维修后图片', trigger: 'blur' }
      ],
  },
  rules2: {
      content: [
        { required: true, message: '请输入维修说明', trigger: 'blur' }
      ],
      score: [
        {
          required: true, message: '请给维修打分', trigger: 'blur' }
        ],
    },

})

const load = () => {
  request.get('/fixRecord/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      repairerName: data.repairerName,
      userName: data.userName

    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    }
  })
}
const repairInit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

const handleImgUpload = (res) => {
   data.form.img = res.data
}
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.put('/fixRecord/update', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('更新成功')
          data.formVisible = false
          load()
        }
      })
    }
  })
}

const save2 = () => {
  formRef2.value.validate(valid => {
    if (valid) {
      request.post('/feedback/add', data.form2).then(res => {
        if (res.code === '200') {
          ElMessage.success('反馈成功')
          data.formVisible2 = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
const replyInit = (row) => {
  data.form2.userId = row.userId
  data.form2.repairerId = row.repairerId
  data.form2.fixId = row.fixId
  data.formVisible2 = true


}

const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/fixRecord/delete/' + id).then(res => {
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
    request.delete("/fixRecord/delete/batch", {data: data.ids}).then(res => {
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
 data.repairerName = null
 data.userName = null
 load()

}
load()
</script>