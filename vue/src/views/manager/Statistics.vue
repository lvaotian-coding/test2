<template>
  <div>
    <div class="card" style="margin-bottom: 10px; font-size: 18px">您好！{{ data.user?.name }}，欢迎使用本系统！</div>
    <div >
      <el-row :gutter="10">
        <el-col :span="6">
          <div class="card" style="display: flex; align-items: center; justify-content: center; padding: 30px">
            <div style="flex: 1; text-align: center">
              <img src="@/assets/imgs/设备.png" alt="" style="height: 60px; width: 70px">
            </div>
            <div style="flex: 1; font-size: 20px">
              <div>设备总数</div>
              <div style="font-weight: bold">{{ data.baseData.device }}</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="card" style="display: flex; align-items: center; justify-content: center; padding: 30px">
            <div style="flex: 1; text-align: center">
              <img src="@/assets/imgs/报修.png" alt="" style="height: 60px; width: 80px">
            </div>
            <div style="flex: 1; font-size: 20px">
              <div>报修总数</div>
              <div style="font-weight: bold">{{ data.baseData.fix }}</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="card" style="display: flex; align-items: center; justify-content: center; padding: 30px">
            <div style="flex: 1; text-align: center">
              <img src="@/assets/imgs/资讯.png" alt="" style="height: 60px; width: 70px">
            </div>
            <div style="flex: 1; font-size: 20px">
              <div>资讯总数</div>
              <div style="font-weight: bold">{{ data.baseData.info }}</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="card" style="display: flex; align-items: center; justify-content: center; padding: 30px">
            <div style="flex: 1; text-align: center">
              <img src="@/assets/imgs/维修员.png" alt="" style="height: 60px; width: 70px">
            </div>
            <div style="flex: 1; font-size: 20px">
              <div>维修员数</div>
              <div style="font-weight: bold">{{ data.baseData.repairer }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    <div style="display: flex; margin-top: 10px; grid-gap: 10px">
      <div style="flex: 1; height: 400px" class="card" id="bar"></div>
      <div style="flex: 1; height: 400px" class="card" id="line1"></div>
    </div>
    <div style="display: flex; margin-top: 10px; grid-gap: 10px">
      <div style="flex: 1; height: 400px" class="card" id="line2"></div>
      <div style="flex: 1; height: 400px" class="card" id="pie"></div>
    </div>
  </div>
</template>

<script setup>

import {reactive} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import * as echarts from "echarts";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  baseData: {}
})




const loadBaseData = () => {
  request.get('/statistics/base').then(res => {
    if (res.code === '200') {
      data.baseData = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadBaseData()

const loadBar = () => {
  request.get('/statistics/bar').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById("bar");
      let myChart = echarts.init(chartDom)
      // 初始化柱状图对应的数据结构关键数据
      barOptions.xAxis.data = res.data.xAxis
      barOptions.series[0].data = res.data.yAxis
      myChart.setOption(barOptions)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadBar()

const loadPie = () => {
  request.get('/statistics/pie').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById("pie");
      let myChart = echarts.init(chartDom)
      // 初始化饼图对应的数据结构关键数据
      pieOptions.series[0].data = res.data
      myChart.setOption(pieOptions)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadPie()

const loadLine1 = () => {
  request.get('/statistics/line1').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById("line1");
      let myChart = echarts.init(chartDom)
      // 初始化这线图对应的数据结构关键数据
      lineOptions1.xAxis.data = res.data.xAxis
      lineOptions1.series[0].data = res.data.yAxis
      myChart.setOption(lineOptions1)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadLine1()

const loadLine2 = () => {
  request.get('/statistics/line2').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById("line2");
      let myChart = echarts.init(chartDom)
      // 初始化这线图对应的数据结构关键数据
      lineOptions2.xAxis.data = res.data.xAxis
      lineOptions2.series[0].data = res.data.yAxis
      myChart.setOption(lineOptions2)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadLine2()


// 平滑折线图
let lineOptions1 = {
  title: {
    text: '系统中近7天报修数量趋势图',
    subtext: '统计维度：最近一周',
    left: 'center'
  },
  legend: {
    data: [],
    template:""
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '20%',
    containLabel: true
  },
  tooltip: {
    trigger: 'item'
  },
  xAxis: {
    name: '日期',
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  },
  yAxis: {
    name: '流水金额',
    type: 'value'
  },
  series: [
    {
      name: '报修数量',
      data: [820, 932, 901, 934, 1290, 1330, 1320],
      type: 'line',
      smooth: true,
      markLine: {
        data: [{ type: 'average', name: '系统中近7天报修数量平均值' }]
      },
      markPoint: {
        data: [
          { type: 'max', name: '最大值' },
          { type: 'min', name: '最小值' }
        ]
      },
    },
  ]
}
let lineOptions2 = {
  title: {
    text: '系统中最近7天的交流讨论数',
    subtext: '统计维度：最近一周',
    left: 'center'
  },
  legend: {
    data: [],
    template:""
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '20%',
    containLabel: true
  },
  tooltip: {
    trigger: 'item'
  },
  xAxis: {
    name: '日期',
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  },
  yAxis: {
    name: '交流数量',
    type: 'value'
  },
  series: [
    {
      name: '交流数量',
      data: [820, 932, 901, 934, 1290, 1330, 1320],
      type: 'line',
      smooth: true,
      markLine: {
        data: [{ type: 'average', name: '系统中最近7天的交流讨论数平均值' }]
      },
      markPoint: {
        data: [
          { type: 'max', name: '最大值' },
          { type: 'min', name: '最小值' }
        ]
      },
    },
  ]
}
// 饼图
let pieOptions = {
  title: {
    text: '系统中报修类型占比', // 主标题
    subtext: '统计维度：报修类型', // 副标题
    left: 'center'
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b} : {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '数量占比', // 鼠标移上去显示内容
      type: 'pie',
      radius: '50%',
      center: ['50%', '60%'],
      data: [
        {value: 1, name: '轻微'}, // 示例数据：name表示维度，value表示对应的值
        {value: 735, name: '雀巢咖啡'},
        {value: 580, name: '星巴克咖啡'},
        {value: 484, name: '栖巢咖啡'},
        {value: 300, name: '小武哥咖啡'}
      ]
    }
  ]
}
// 柱状图
let barOptions = {
  title: {
    text: '系统中不同设备分类下的设备数量统计（柱状图）', // 主标题
    subtext: '统计维度：设备分类', // 副标题
    left: 'center'
  },
  grid : {   // ---------------------------增加这个属性，bottom就是距离底部的距离
    bottom : '10%',
    top: '25%'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  xAxis: {
    type: 'category',
    data: ['哈哈哈', '嘿嘿嘿', '呵呵呵', 'Thu', 'Fri', 'Sat', 'Sun'], // 示例数据：统计的维度（横坐标）
    name: '分类名称',
    axisLabel: {
      show: true, // 是否显示刻度标签，默认显示
      interval: 0, // 坐标轴刻度标签的显示间隔，在类目轴中有效；默认会采用标签不重叠的策略间隔显示标签；可以设置成0强制显示所有标签；如果设置为1，表示『隔一个标签显示一个标签』，如果值为2，表示隔两个标签显示一个标签，以此类推。
      rotate: -60, // 刻度标签旋转的角度，在类目轴的类目标签显示不下的时候可以通过旋转防止标签之间重叠；旋转的角度从-90度到90度
      inside: false, // 刻度标签是否朝内，默认朝外
      margin: 6, // 刻度标签与轴线之间的距离
    },
  },
  yAxis: {
    type: 'value',
    name: '设备数量',
  },
  tooltip: {
    trigger: 'item',
  },
  series: [
    {
      data: [120, 250, 150, 80, 70, 110, 130], // 示例数据：横坐标维度对应的值（纵坐标）
      type: 'bar',
      itemStyle: {
        normal: {
          color: function () {
            return "#" + Math.floor(Math.random() * (256 * 256 * 256 - 1)).toString(16);
          }
        },
      },
    }
  ]
}
</script>