package com.example.bacnetdemo.bacne;

import com.serotonin.bacnet4j.type.Encodable;
import com.serotonin.bacnet4j.type.enumerated.PropertyIdentifier;
import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : .创建单例类 来保存BACnet连接和读写操作 如果连接不存在则会创建新的连接
 * since  : 0.1
 * -
 */
public class BACnetManager {
    private BACnetCommunication baCnetCommunication;
    private final static List<BACnetCommunication> communicationObjects = new LinkedList<BACnetCommunication>();

    public static BACnetManager getInstance() {
        return SingletonHolder.INSTANCE;
    }

    private static class SingletonHolder {
        private static final BACnetManager INSTANCE = new BACnetManager();

        private SingletonHolder() {

        }
    }

    private BACnetManager(){

    }

    public void init(int devId) {
        baCnetCommunication = getBACnetCommunication(devId);
    }

    /**
     * 获取或创建BACnet通信连接
     * 实现连接池管理，支持连接复用和失败连接清理
     *
     * @param devId 本地设备ID，用于标识BACnet设备
     * @return BACnetCommunication实例，已初始化的通信对象
     */
    private BACnetCommunication getBACnetCommunication(int devId) {
        // 遍历现有连接池，查找匹配的连接
        Iterator<BACnetCommunication> iterator = communicationObjects.iterator();
        BACnetCommunication baCnetCommunication;
        while (iterator.hasNext()) {
            baCnetCommunication = iterator.next();
            if (baCnetCommunication.getDevId() == devId) {
                // 检查连接状态
                if (baCnetCommunication.isInitSuccess()) {
                    // 如果连接正常，直接复用
                    return baCnetCommunication;
                } else {
                    // 如果连接失败，从池中移除
                    iterator.remove();
                    break;
                }
            }
        }
        // 如果没有找到匹配连接或现有连接失败，创建新连接
        baCnetCommunication = new BACnetCommunication(devId, 47808);
        communicationObjects.add(baCnetCommunication);
        return baCnetCommunication;
    }

    public BACnetConnection getBACnetConnection(){
        return baCnetCommunication.getBACnetConnection();
    }

    public List<ObjectIdentifier> getObjectList(int remoteDeviceId){
        return baCnetCommunication.getObjectList(remoteDeviceId);
    }

    public void read(int remoteDeviceId, ObjectIdentifier objectIdentifier, PropertyIdentifier propertyIdentifier, BACnetDataListener baCnetDataListener) {
        BACnetDataObject baCnetDataObject = new BACnetDataObject(remoteDeviceId,objectIdentifier,propertyIdentifier,true,baCnetDataListener);
        baCnetCommunication.readBACnet(baCnetDataObject);
    }

    public void write(int remoteDeviceId, ObjectIdentifier objectIdentifier, Encodable present_value) {
        BACnetDataObject baCnetDataObject = new BACnetDataObject(remoteDeviceId,objectIdentifier,false,present_value);
        baCnetCommunication.writeBACnet(baCnetDataObject);
    }


    public void destroy() {
        baCnetCommunication.destroy();
    }
}


