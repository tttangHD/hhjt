<!--
<template>
  <el-button type="primary" class="btn" @click="batchExportExcel">批量导出(Excel)</el-button>
  <el-button type="success" class="btn" @click="chooseExportExcel">选择导出(Excel)</el-button>

  <el-table
      :data="productList"
      style="width: 100%"
      @selection-change="handleSelectionChange">
    <el-table-column type="selection" width="50"/>
    <el-table-column type="index" label="序号" width="65"/>
    <el-table-column property="name" label="产品名" width="120" />
    <el-table-column property="guidePriceS" label="官方指导起始价"/>
    <el-table-column property="guidePriceE" label="官方指导最高价"/>
    <el-table-column property="quotation" label="经销商报价" width="120"/>
    <el-table-column property="state" label="状态 " width="120"/>
    <el-table-column property="createTime" label="创建时间"/>
    <el-table-column property="createBy" label="创建人"/>
    <el-table-column property="editTime" label="编辑时间"/>
    <el-table-column property="editBy" label="编辑人"/>

  </el-table>

  <p>
    <el-pagination
        background
        layout="prev, pager, next"
        :page-size="pageSize"
        :total="total"
        @prev-click="page"
        @next-click="page"
        @current-change="page"/>
  </p>
</template>

<script>
import {defineComponent} from 'vue'
import {doGet} from "../http/httpRequest.js";
import axios from "axios";
import {getToken, messageTip} from "../util/util.js";

export default defineComponent({
  name: "ProductView",

  data() {
    return {
      //客户列表数据对象，初始值是空
      productList : [{
        name : {},
        guidePriceS : {},
        guidePriceE : {},
        quotation : {},
        state : {},
        createTime : {},
        createBy : {},
        editTime : {},
        editBy : {},
      }],
      //分页时每页显示多少条数据
      pageSize : 0,
      //总共有多少条
      total : 0,
      //客户的id数组，初始值是空
      customerIdArray : []
    }
  },

  mounted() {
    this.getData();
  },

  methods : {

    //勾选或者取消勾选时，触发该函数(已经勾选的数据或传给我们这个函数)
    handleSelectionChange(selectionnDataArray) {
      this.customerIdArray = [];
      console.log(selectionnDataArray);
      selectionnDataArray.forEach(data => {
        let customerId = data.id;
        this.customerIdArray.push(customerId);
      })
    },

    //获取线索分页列表数据
    getData(number) {
      doGet("/api/products").then(resp => {
        if (resp.data.code === 200) {
          this.productList = resp.data.data; // resp.data  =  R 对象
          this.pageSize = resp.data.data.pageSize;
          this.total = resp.data.data.total;
        }
      })
    },

    //分页函数
    page(number) { //number值是element-plus回调时传给我们的，number这个值就是当前页
      this.getData(number);
    },

    //批量导出客户的Excel数据
    exportExcel(ids) {
      let token = getToken();
      //1、向后端发送一个请求 （我们来实现）
      let iframe = document.createElement("iframe")
      if (ids) {
        iframe.src = axios.defaults.baseURL + "/api/exportExcel?Authorization="+token + "&ids="+ ids;
      } else {
        iframe.src = axios.defaults.baseURL + "/api/exportExcel?Authorization="+token
      }
      iframe.style.display = "none"; //iframe隐藏，页面上不要显示出来
      document.body.appendChild(iframe);
      //2、后端查询数据库的数据，把数据写入Excel，然后把Excel以IO流的方式输出到前端浏览器（我们来实现）
      //3、前端浏览器弹出一个下载框进行文件下载（浏览器本身实现的，不需要我们去实现）
    },

    //批量导出客户的Excel数据
    batchExportExcel() {
      this.exportExcel(null);
    },

    //选择导出
    chooseExportExcel() {
      if (this.customerIdArray.length <= 0) {
        messageTip("请选择要导出的数据", "warning");
        return;
      }
      // ids = "1,3,6,11,15";
      let ids = this.customerIdArray.join(",");
      this.exportExcel(ids);
    }
  }

})
</script>

<style scoped>
.el-table {
  margin-top: 10px;
}
</style>

-->






<template>
  <el-button type="danger" class="btn" @click="batchDelClue" v-hasPermission="'clue:delete'">批量删除</el-button>

  <el-table
      :data="productList"
      style="width: 100%"
      @selection-change="handleSelectionChange">
    <el-table-column type="selection" width="50"/>
    <el-table-column type="index" label="序号" width="65"/>
    <el-table-column property="name" label="产品名" width="120" />
    <el-table-column property="guidePriceS" label="官方指导起始价"/>
    <el-table-column property="guidePriceE" label="官方指导最高价"/>
    <el-table-column property="quotation" label="经销商报价" width="120"/>
    <el-table-column property="state" label="状态 " width="120"/>
    <el-table-column property="createTime" label="创建时间"/>
<!--    <el-table-column property="createBy" label="创建人"/>
    <el-table-column property="editTime" label="编辑时间"/>
    <el-table-column property="editBy" label="编辑人"/>-->
    <el-table-column label="操作" width="230">
      <template #default="scope">
        <el-button type="primary" @click="view(scope.row.id)" v-hasPermission="'clue:view'">新增</el-button>
        <el-button type="success" @click="edit(scope.row.id)" v-hasPermission="'clue:edit'">编辑</el-button>
        <el-button type="danger" @click="del(scope.row.id)" v-hasPermission="'clue:delete'">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
  <p>
    <el-pagination
        background
        layout="prev, pager, next"
        :page-size="pageSize"
        :total="total"
        @prev-click="toPage"
        @next-click="toPage"
        @current-change="toPage"/>
  </p>

</template>

<script>
import {defineComponent} from 'vue'
import {doDelete, doGet, doPost} from "../http/httpRequest.js";
import {messageConfirm, messageTip} from "../util/util.js";

export default defineComponent({
  name: "ProductView",

  //注入
  inject : ['reload'],

  data()  {
    return {
      //线索列表对象，初始值是空
      productList : [{
        name : {},
        guidePriceS : {},
        guidePriceE : {},
        quotation : {},
        state : {},
        createTime : {},
        createBy : {},
        editTime : {},
        editBy : {},
      }],
      //分页时每页显示多少条数据
      pageSize : 0,
      //分页总共查询出多少条数据
      total : 0,
      //导入线索Excel的弹窗，true弹，false不弹
      importExcelDialogVisible : false
    }
  },

  mounted() {
    this.getData(1);
  },

  methods : {
    handleSelectionChange() {
    },

    //查询商品列表数据
    getData(/*current*/) {
      doGet("/api/products", {
        /*current : current //当前查询第几页*/
      }).then(resp => {
        console.log(resp);
        /*if (resp.data.data.list.state === 0){
          resp.data.data.list.staue = "起售"
        }else {
          resp.data.data.list.staue = "售罄"
        }*/
        if (resp.data.code === 200) {
          /**/
          this.productList = resp.data.data;


          this.pageSize = resp.data.data.pageSize;
          this.total = resp.data.data.total;
        }
      })
    },

    //分页函数(current这个参数是ele-plus组件传过来，就是传的当前页)
    toPage(current) {
      this.getData(current);
    },


    //录入线索
    addClue() {
      this.$router.push("/dashboard/product/add")
    },

    //编辑
    edit(id) {
      this.$router.push("/dashboard/clue/edit/" + id);
    },

    //详情
    view(id) {
      this.$router.push("/dashboard/product/add");
    },

    //删除线索
    del(id) {
      messageConfirm("您确定要删除该数据吗？").then(() => { //用户点击“确定”按钮就会触发then函数
        doDelete("/api/product/" + id, {}).then(resp => {
          console.log(resp);
          if (resp.data.code === 200) {
            messageTip("删除成功", "success");
            //页面刷新
            this.reload();
          } else {
            messageTip("删除失败，原因：" + resp.data.msg, "error");
          }
        })
      }).catch(() => { //用户点击“取消”按钮就会触发catch函数
        messageTip("取消删除", "warning");
      })
    }
  }
})
</script>

<style scoped>
.el-table {
  margin-top: 15px;
}
.fileTip {
  padding-top: 15px;
}
</style>