package com.example.bacnetdemo.bacne;

import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier;

import java.util.List;
import java.util.Observable;
import java.util.Observer;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : 创建通信代理类
 * since  : 0.1
 * -
 */
public class BACnetCommunication implements Observer {
    private final BACnetConnection baCnetConnection;
    private final Container actionContainer;
    private final Container resultContainer;
    private final Container errorContainer;
    private final int devId;
    private final int port;
    private boolean isInitSuccess = false;

    public BACnetCommunication(int devId, int port) {
        this.actionContainer = new Container();
        this.resultContainer = new Container();
        this.errorContainer = new Container();
        this.devId = devId;
        this.port = port;
        this.baCnetConnection = new BACnetConnection(actionContainer, resultContainer, errorContainer, devId, port);
        baCnetConnection.addObserver(this);
        Thread thread = new Thread(baCnetConnection);
        thread.start();
    }

    public int getDevId() {
        return devId;
    }

    public int getPort() {
        return port;
    }

    public boolean isInitSuccess() {
        return isInitSuccess;
    }

    public void destroy() {
        baCnetConnection.closeDevice();
    }

    public void readBACnet(BACnetDataObject baCnetDataObject) {
        actionContainer.push(baCnetDataObject);
    }

    public void writeBACnet(BACnetDataObject baCnetDataObject) {
        actionContainer.push(baCnetDataObject);
    }

    public List<ObjectIdentifier> getObjectList(int remoteDeviceId) {
        return baCnetConnection.getObjectList(remoteDeviceId);
    }

    public BACnetConnection getBACnetConnection() {
        return baCnetConnection;
    }

    @Override
    public void update(Observable observable, Object data) {
        if (data instanceof Boolean) {
            boolean terminated = ((Boolean) data).booleanValue();
            this.isInitSuccess = terminated;
        }
    }
}
