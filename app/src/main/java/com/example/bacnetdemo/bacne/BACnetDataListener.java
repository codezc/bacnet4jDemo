package com.example.bacnetdemo.bacne;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : BACnet操作回调接口，定义操作成功和失败的回调方法
 * since  : 0.1
 * -
 */
public interface BACnetDataListener {
    void onSuccess(BACnetDataObject baCnetDataObject);
    void onFail(String message);
}