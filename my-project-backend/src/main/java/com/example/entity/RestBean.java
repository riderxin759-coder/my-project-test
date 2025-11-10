package com.example.entity;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;


public record RestBean<T> (int code, T data, String message){  //用于api统一返回结构，record自动生成私有且不可变的字段等价于private final
    public static <T> RestBean<T> success (T data){
        return new RestBean<T> (200,data,"请求成功");
    }
    public static <T> RestBean<T> success() {
        return success(null);
    }

    public static <T> RestBean<T> failure (int code, String message){
        return new RestBean<T> (code,null,message);
    }
    public String asJsonString(){
      return  JSONObject.toJSONString(this, JSONWriter.Feature.WriteNulls);  //表示保留null字段，返回Json字符串.
    }
}
