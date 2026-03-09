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

    private BACnetCommunication getBACnetCommunication(int devId) {
        Iterator<BACnetCommunication> iterator = communicationObjects.iterator();
        BACnetCommunication baCnetCommunication;
        while (iterator.hasNext()) {
            baCnetCommunication = iterator.next();
            if (baCnetCommunication.getDevId() == devId) {
                if (baCnetCommunication.isInitSuccess()) {
                    return baCnetCommunication;
                } else {
                    iterator.remove();
                    break;
                }
            }
        }
        baCnetCommunication = new BACnetCommunication(devId, 47808);
        communicationObjects.add(baCnetCommunication);
        return baCnetCommunication;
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


