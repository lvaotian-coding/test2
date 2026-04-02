<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.name" prefix-icon="Search" style="width: 240px; margin-right: 10px" placeholder="请输入设备名称查询"></el-input>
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
        <el-table-column prop="img" label="图片" width="80">
           <template v-slot="scope">
                      <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.img"
                                :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported></el-image>
                    </template>
        </el-table-column>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="categoryName" label="所属分类" />
        <el-table-column prop="type" label="型号" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip/>
        <el-table-column prop="num" label="设备数量" />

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

    <el-dialog title="设备信息" v-model="data.formVisible" width="40%" destroy-on-close>
      <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 20px">
        <el-form-item prop="categoryId" label="设备分类">

          <el-select v-model="data.form.categoryId" placeholder="请选择设备分类">
                      <el-option
                          v-for="item in data.categoryData"
                          :key="item.id"
                          :label="item.name"
                          :value="item.id"
                      />
          </el-select>
        </el-form-item>
        <el-form-item prop="name" label="设备名称">
          <el-input v-model="data.form.name" placeholder="请输入设备名称"></el-input>
        </el-form-item>
        <el-form-item prop="type" label="设备型号">
          <el-input v-model="data.form.type" placeholder="请输入设备型号"></el-input>
        </el-form-item>

        <el-form-item prop="img" label="设备图片">
                  <el-upload
                      :action="baseUrl + '/files/upload'"
                      :on-success="handleImgUpload"
                      list-type="picture"
                      >
                    <el-button type="primary">点击上传</el-button>
                  </el-upload>
        </el-form-item>

        <el-form-item prop="description" label="分类描述">
          <el-input type="textarea" :rows="4" v-model="data.form.description" placeholder="请输入分类描述"></el-input>
        </el-form-item>
        <el-form-item prop="num" label="设备数量">
                  <el-input-number :min="1" v-model="data.form.num" placeholder="设备数量"></el-input-number>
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

import {reactive,ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";

const formRef = ref()
const baseUrl = import.meta.env.VITE_BASE_URL
const data = reactive({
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
       categoryId: [
        { required: true, message: '请选择设备分类', trigger: 'blur' }
      ],
      description: [
        { required: true, message: '请输入设备描述', trigger: 'blur' }
      ],
      type: [
        { required: true, message: '请输入设备型号', trigger: 'blur' }
      ],
      img: [
        { required: true, message: '请上传设备图片', trigger: 'blur' }
      ],
      num: [
        { required: true, message: '请输入设备数量', trigger: 'blur' }
      ],


  }

})
const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
     if (res.code === '200') {
        data.categoryData = res.data

     }else{
      ElMessage.error(res.msg)
     }


  })

}
loadCategory()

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
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}
const add = () => {
  request.post('/device/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/device/update', data.form).then(res => {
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
    request.delete('/device/delete/' + id).then(res => {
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
    request.delete("/device/delete/batch", {data: data.ids}).then(res => {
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