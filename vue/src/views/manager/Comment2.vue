<template>
  <div style="width: 80%; margin: 0 auto">
    <div class="card" style="padding: 10px 20px">
      <div style="font-weight: bold; font-size: 20px">请留下您的反馈信息：</div>
      <div style="margin-top: 10px">
        <el-input type="textarea" :rows="5" v-model="data.content" placeholder="请输入您的反馈信息"></el-input>
      </div>
      <div style="margin-top: 10px; text-align: right">
        <el-button type="primary" @click="submit">提 交</el-button>
      </div>
    </div>
    <div class="card" style="margin-top: 10px; padding: 10px 20px">
      <div style="font-weight: bold; font-size: 20px">反馈数：{{ data.allComments }}</div>
      <div style="margin-top: 20px">
        <div style="margin-bottom: 20px; display: flex; grid-gap: 10px" v-for="item in data.commentData">
          <img :src="item.userAvatar" alt="" style="width: 50px; height: 50px; border-radius: 50%">
          <div style="flex: 1">
            <div style="color: #666666">{{ item.userName }}</div>
            <div style="margin-top: 5px">{{ item.content }}</div>
            <div style="margin-top: 10px; display: flex; align-items: center; grid-gap: 20px">
              <div style="color: #666666">{{ item.time }}</div>
              <div style="display: flex; align-items: center; cursor: pointer" @click="initFlag(item)">
                <el-icon><ChatDotSquare /></el-icon>
                <div>回复</div>
              </div>
              <div style="display: flex; align-items: center; cursor: pointer" v-if="item.userId === data.user.id" @click="del(item.id)">
                <el-icon style="color: red"><Delete /></el-icon>
                <div>删除</div>
              </div>
            </div>
            <div style="margin-top: 10px" v-if="item.flag">
              <el-input type="textarea" :rows="2" v-model="item.replyContent" placeholder="请输入回复内容"></el-input>
              <div style="text-align: right; margin-top: 10px">
                <el-button size="small" type="primary" @click="replySubmit(item, item.id)">提交</el-button>
              </div>
            </div>
            <div style="margin-top: 20px">
              <div style="margin-bottom: 20px; display: flex; grid-gap: 10px" v-for="child in item.children">
                <img :src="child.userAvatar" alt="" style="width: 50px; height: 50px; border-radius: 50%">
                <div style="flex: 1">
                  <div style="color: #666666">{{ child.userName }} 回复：{{ child.replyName }}</div>
                  <div style="margin-top: 5px">{{ child.content }}</div>
                  <div style="margin-top: 10px; display: flex; align-items: center; grid-gap: 20px">
                    <div style="color: #666666">{{ child.time }}</div>
                    <div style="display: flex; align-items: center; cursor: pointer" @click="initChildFlag(child)">
                      <el-icon><ChatDotSquare /></el-icon>
                      <div>回复</div>
                    </div>
                    <div style="display: flex; align-items: center; cursor: pointer" v-if="child.userId === data.user.id" @click="del(child.id)">
                      <el-icon style="color: red"><Delete /></el-icon>
                      <div>删除</div>
                    </div>
                  </div>
                  <div style="margin-top: 10px" v-if="child.childFlag">
                    <el-input type="textarea" :rows="2" v-model="child.replyContent" placeholder="请输入回复内容"></el-input>
                    <div style="text-align: right; margin-top: 10px">
                      <el-button size="small" type="primary" @click="replySubmit(child, item.id)">提交</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="data.total" style="margin-top: 30px">
        <el-pagination size="small" @current-change="loadComment" background layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
      </div>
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
  content: null,
  commentData: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  allComments: 0,
})

const initFlag = (row) => {
  row.flag = !row.flag;
}

const initChildFlag = (row) => {
  console.log(row)
  row.childFlag = !row.childFlag;
  console.log(row)
}

const replySubmit = (row, parentId) => {
  if (!row.replyContent) {
    ElMessage.warning('请输入回复内容')
    return
  }
  request.post('/comment/add', {
    content: row.replyContent,
    userId: data.user.id,
    replyId: row.userId,
    parentId: parentId
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('回复成功')
      loadComment()
      loadTotal()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const submit = () => {
  if (!data.content) {
    ElMessage.warning('请输入反馈内容')
    return
  }
  request.post('/comment/add', {
    userId: data.user.id,
    content: data.content
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('发布成功')
      data.content = null
      loadComment()
      loadTotal()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const loadComment = () => {
  request.get('/comment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      parentId: 0
    }
  }).then(res => {
    if (res.code === '200') {
      data.commentData = res.data?.list
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadComment()

const loadTotal = () => {
  request.get('/comment/selectAll').then(res => {
    if (res.code === '200') {
      data.allComments = res.data.length
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadTotal()

const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/comment/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        loadComment()
        loadTotal()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

</script>