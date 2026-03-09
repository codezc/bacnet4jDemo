package com.example.bacnetdemo.bacne;

import com.serotonin.bacnet4j.type.Encodable;
import com.serotonin.bacnet4j.type.enumerated.PropertyIdentifier;
import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : BACnet数据对象，封装读写操作的相关信息，包括远程设备ID、对象标识符、属性标识符、读写类型、值、错误计数和回调监听器
 * since  : 0.1
 * -
 */
public class BACnetDataObject {
    private final int remoteDeviceId;
    private final ObjectIdentifier objectIdentifier;
    private final PropertyIdentifier propertyIdentifier;
    private final boolean isRead;
    private Encodable value;
    private int errorCount;
    private final BACnetDataListener baCnetDataListener;

    public BACnetDataObject(int remoteDeviceId, ObjectIdentifier objectIdentifier, PropertyIdentifier propertyIdentifier, boolean isRead, BACnetDataListener baCnetDataListener) {
        this.remoteDeviceId = remoteDeviceId;
        this.objectIdentifier = objectIdentifier;
        this.propertyIdentifier = propertyIdentifier;
        this.isRead = isRead;
        this.baCnetDataListener = baCnetDataListener;
        this.errorCount = 0;
    }

    public BACnetDataObject(int remoteDeviceId, ObjectIdentifier objectIdentifier, boolean isRead, Encodable present_value) {
        this.remoteDeviceId = remoteDeviceId;
        this.objectIdentifier = objectIdentifier;
        this.propertyIdentifier = null;
        this.isRead = isRead;
        this.value = present_value;
        this.baCnetDataListener = null;
        this.errorCount = 0;
    }

    public boolean isUnProcessable() {
        return errorCount >= 5;
    }

    public int getRemoteDeviceId() {
        return remoteDeviceId;
    }

    public boolean isRead() {
        return isRead;
    }

    public ObjectIdentifier getObjectIdentifier() {
        return objectIdentifier;
    }

    public Encodable getValue() {
        return value;
    }

    public void increaseErrors() {
        this.errorCount++;
    }

    public void setValue(Encodable value) {
        this.value = value;
    }

    public PropertyIdentifier getPropertyIdentifier() {
        return propertyIdentifier;
    }

    public BACnetDataListener getBaCnetDataListener() {
        return baCnetDataListener;
    }
}