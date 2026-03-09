package com.example.bacnetdemo.bacne;

import com.serotonin.bacnet4j.LocalDevice;
import com.serotonin.bacnet4j.RemoteDevice;
import com.serotonin.bacnet4j.exception.BACnetException;
import com.serotonin.bacnet4j.npdu.ip.IpNetwork;
import com.serotonin.bacnet4j.npdu.ip.IpNetworkBuilder;
import com.serotonin.bacnet4j.transport.DefaultTransport;
import com.serotonin.bacnet4j.type.Encodable;
import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier;
import com.serotonin.bacnet4j.util.RequestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : 创建连接类来处理BACnet连接读写操作逻辑
 * since  : 0.1
 * - actionContainer, resultContainer, errorContainer是三个队列分别保存读写操作，又返回的读写操作，错误操作，BACnet连接错误时会重试5次
 */
public class BACnetConnection extends Observable implements Runnable {
    private static final String TAG = "BACnetConnection";
    private static final int RETRY_COUNT = 5;//重连次数

    private final Container actionContainer, resultContainer, errorContainer;
    private final int devId;
    private final int port;
    private LocalDevice localDevice;
    private boolean isInitSuccess;

    public BACnetConnection(Container actionContainer, Container resultContainer, Container errorContainer, int devId, int port) {
        this.actionContainer = actionContainer;
        this.resultContainer = resultContainer;
        this.errorContainer = errorContainer;
        this.devId = devId;
        this.port = port;
    }

    @Override
    public void run() {
        BACnetDataObject object;
        int errorCount = 1;
        while (errorCount < RETRY_COUNT) {  //
            if (!isInitSuccess) {
                initBACnet();
                if (isInitSuccess) {
                    errorCount = 1;
                } else {
                    errorCount++;
                }
            } else {
                object = actionContainer.pop();
                if (object == null) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    continue;
                }
                if (!object.isUnProcessable()) {
                    RemoteDevice remoteDevice = findDevice(object.getRemoteDeviceId());
                    if (!object.isRead()) {
                        try {
                            RequestUtils.writePresentValue(localDevice, remoteDevice, object.getObjectIdentifier(), object.getValue());
                            resultContainer.push(object);
                        } catch (Exception e) {
                            e.printStackTrace();
                            object.increaseErrors();
                            actionContainer.push(object);
                            closeDevice();
                        }
                    } else {
                        try {
                            // readProperty变更为getProperty， 使用getProperty方法，它不会检查ServicesSupported
                            Encodable presentValue = RequestUtils.getProperty(localDevice, remoteDevice, object.getObjectIdentifier(), object.getPropertyIdentifier());
                            object.setValue(presentValue);
                            notifySuccess(object);
                        } catch (Exception e) {
                            e.printStackTrace();
                            object.increaseErrors();
                            notifyFail(object, e.getMessage());
                            actionContainer.push(object);
                            closeDevice();
                        }
                    }
                } else {
                    errorContainer.push(object);
                }
            }
        }
        setInitSuccess(false);
    }

    /**
     * 返回给定实例编号的远程设备，使用默认超时时间。如果未找到缓存的实例，则会使用查找器尝试查找。如果仍然找不到，则会抛出超时异常。
     *
     * @param instanceNumber
     * @return RemoteDevice 找到的远程设备实例，或null如果未找到
     */
    private RemoteDevice findDevice(int instanceNumber) {
        if (localDevice != null) {
            try {
                RemoteDevice rd = localDevice.getRemoteDeviceBlocking(instanceNumber);
                if (rd != null) {
                    return rd;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private void initBACnet() {
        System.out.println("initBACnet");
        try {
            IpNetwork ipNetwork = new IpNetworkBuilder()
                    //.withLocalBindAddress("192.168.2.103")// 0.0.0.0 可以绑定到任意IP 本机IP
                    .withSubnet("255.255.255.0", 24)
                    .withPort(port)
                    .withReuseAddress(true)
                    .build();
            localDevice = new LocalDevice(devId, new DefaultTransport(ipNetwork));
            localDevice.initialize();
            isInitSuccess = true;
        } catch (Exception e) {
            System.out.println("BACnet初始化失败: " + e.getMessage());
            e.printStackTrace();
            isInitSuccess = false;
            if (localDevice != null) {
                localDevice.terminate();
            }
        }
    }

    private void setInitSuccess(boolean success) {
        if (success != this.isInitSuccess) {
            this.setChanged();
        }
        this.isInitSuccess = success;
        this.notifyObservers((Boolean) success);
    }

    private void notifySuccess(BACnetDataObject baCnetDataObject) {
        if (baCnetDataObject != null && baCnetDataObject.getBaCnetDataListener() != null) {
            baCnetDataObject.getBaCnetDataListener().onSuccess(baCnetDataObject);
        }
    }

    private void notifyFail(BACnetDataObject baCnetDataObject, String message) {
        if (baCnetDataObject != null && baCnetDataObject.getBaCnetDataListener() != null) {
            baCnetDataObject.getBaCnetDataListener().onFail(message);
        }
    }

    public void closeDevice() {
        isInitSuccess = false;
        if (localDevice != null) {
            localDevice.terminate();
        }
        localDevice = null;
    }

    public LocalDevice getLocalDevice() {
        if (isInitSuccess == true) {
            return localDevice;
        } else {
            return null;
        }
    }

    public List<ObjectIdentifier> getObjectList(int remoteDeviceId) {
        RemoteDevice dev = findDevice(remoteDeviceId);
        List<ObjectIdentifier> objectList = new ArrayList<>();
        if (localDevice == null || !localDevice.isInitialized() || dev == null) {
            return objectList;
        }
        try {
            objectList = RequestUtils.getObjectList(localDevice, dev).getValues();
        } catch (BACnetException e) {
            e.printStackTrace();
        }
        return objectList;
    }
}