<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.name" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入资讯名称查询"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin: 0 10px" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table stripe :data="data.tableData" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="img" label="封面" width="80">
           <template v-slot="scope">
                      <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.img"
                                :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported></el-image>
                    </template>
        </el-table-column>
        <el-table-column prop="name" label="标题" />
        <el-table-column prop="content" label="内容" >
        <template v-slot="scope">
          <el-button type="primary" @click="viewInit(scope.row.content)">查看内容</el-button>
        </template>
        </el-table-column>
        <el-table-column prop="time" label="发布时间" />
        <el-table-column prop="username" label="发布人" />
        <el-table-column prop="views" label="浏览量" />

        <el-table-column label="操作" width="100" fixed="right">
          <template v-slot="scope">
            <el-button type="primary" circle :icon="Edit" @click="handleEdit(scope.row)"></el-button>
            <el-button type="danger" circle :icon="Delete" @click="del(scope.row.id)"></el-button>
          </template>
        </el-table-column>
      </el-table>

    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>

    <el-dialog title="资讯信息" v-model="data.formVisible" width="50%" destroy-on-close>
      <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 20px">

        <el-form-item prop="name" label="资讯名称">
          <el-input v-model="data.form.name" placeholder="请输入资讯名称"></el-input>
        </el-form-item>
        <el-form-item prop="content" label="资讯内容">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 500px; overflow-y: hidden;"
                v-model="data.form.content"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
           </div>
        </el-form-item>

        <el-form-item prop="img" label="咨询主图">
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

    <el-dialog title="资讯信息" v-model="data.viewVisible" width="50%" destroy-on-close>
          <div style="padding: 0 20px" v-html="data.viewContent"></div>
        </el-dialog>
  </div>
</template>

<script setup>

import {reactive,onBeforeUnmount,ref,shallowRef} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";
import '@wangeditor/editor/dist/css/style.css'
import {Editor,Toolbar} from '@wangeditor/editor-for-vue'

const formRef = ref()
const baseUrl = import.meta.env.VITE_BASE_URL
const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  name: null,
  ids: [],
  categoryData: [],
  rules:{
      name: [
        { required: true, message: '请输入设备名称', trigger: 'blur' }
      ],
       content: [
        { required: true, message: '请输入资讯内容', trigger: 'blur' }
      ],
      img: [
        { required: true, message: '请上传设备图片', trigger: 'blur' }
      ],
      viewContent: null,
      viewVisible: false,


  }

})
/* wangEditor5 初始化开始 */
const editorRef = shallowRef()
const mode = 'default'
const editorConfig = {MENU_CONF: {} }
editorConfig.MENU_CONF['uploadImage'] = {
  headers:{
    token:data.user.token,

  },
  server:baseUrl + '/files/wang/upload',
  fieldName: 'file'
}
onBeforeUnmount(() =>{
   const editor = editorRef.value
   if (editor == null)return
   editor.destroy()
})
const handleCreated = (editor) => {
   editorRef.value = editor
}




const load = () => {
  request.get('/info/selectPage', {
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
const handleAdd = () => {
  data.form = {}
  data.form.username = data.user.username
  data.formVisible = true
}
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.form.username = data.user.username
  data.formVisible = true
}
const add = () => {
  request.post('/info/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}
const viewInit = (content) => {
   data.viewContent = content
   data.viewVisible = true


}

const update = () => {
  request.put('/info/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    }
  })
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()

    }


  })

}

const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/info/delete/' + id).then(res => {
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
    request.delete("/info/delete/batch", {data: data.ids}).then(res => {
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
  data.name = null
  load()
}
const handleImgUpload = (res) => {
   data.form.img = res.data

}

load()
</script>