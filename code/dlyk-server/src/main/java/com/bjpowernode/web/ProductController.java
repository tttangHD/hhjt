package com.bjpowernode.web;

import com.bjpowernode.model.TProduct;
import com.bjpowernode.result.R;
import com.bjpowernode.service.ProductService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {
    @Resource
    private ProductService productService;


    @GetMapping("/api/products")
    public R list(){

        List<TProduct> allOnSaleProduct = productService.getAllOnSaleProduct();
//        System.out.println("看看我打印啦吗");
//        System.out.println(allOnSaleProduct);
        return R.OK(allOnSaleProduct);
    }

    @PostMapping("/dashboard/product/add")
    public R add(@RequestBody TProduct tProduct){
        productService.add(tProduct);
        return R.OK();
    }



}
