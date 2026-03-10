package com.example.bacnetdemo

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.bacnetdemo.bacne.BACnetDataListener
import com.example.bacnetdemo.bacne.BACnetDataObject
import com.example.bacnetdemo.bacne.BACnetManager
import com.serotonin.bacnet4j.LocalDevice.CacheUpdate
import com.serotonin.bacnet4j.RemoteDevice
import com.serotonin.bacnet4j.RemoteObject
import com.serotonin.bacnet4j.event.DeviceEventListener
import com.serotonin.bacnet4j.obj.BACnetObject
import com.serotonin.bacnet4j.service.Service
import com.serotonin.bacnet4j.type.constructed.Address
import com.serotonin.bacnet4j.type.constructed.Choice
import com.serotonin.bacnet4j.type.constructed.DateTime
import com.serotonin.bacnet4j.type.constructed.PropertyValue
import com.serotonin.bacnet4j.type.constructed.SequenceOf
import com.serotonin.bacnet4j.type.constructed.TimeStamp
import com.serotonin.bacnet4j.type.enumerated.EventState
import com.serotonin.bacnet4j.type.enumerated.EventType
import com.serotonin.bacnet4j.type.enumerated.MessagePriority
import com.serotonin.bacnet4j.type.enumerated.NotifyType
import com.serotonin.bacnet4j.type.enumerated.ObjectType
import com.serotonin.bacnet4j.type.enumerated.PropertyIdentifier
import com.serotonin.bacnet4j.type.error.ErrorClassAndCode
import com.serotonin.bacnet4j.type.notificationParameters.NotificationParameters
import com.serotonin.bacnet4j.type.primitive.Boolean
import com.serotonin.bacnet4j.type.primitive.CharacterString
import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier
import com.serotonin.bacnet4j.type.primitive.Real
import com.serotonin.bacnet4j.type.primitive.UnsignedInteger
import com.serotonin.bacnet4j.util.PropertyValues
import com.serotonin.bacnet4j.util.RequestUtils

class MainActivity : ComponentActivity() {

    private val TAG = "MainActivity"

    private lateinit var edtRemoteDeviceId: EditText
    private lateinit var tvGetObjectList: TextView
    private lateinit var tvReadStatus: TextView
    private lateinit var tvWriteStatus: TextView
    private lateinit var tvStartRemoteDeviceDiscovery: TextView
    private lateinit var tvEventHandler: TextView
    private lateinit var tvReadAllStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        initBACnetManager(223344)

        edtRemoteDeviceId = findViewById<EditText>(R.id.edt_remoteDeviceId)
        tvGetObjectList = findViewById<TextView>(R.id.tv_get_object_list)
        tvReadStatus = findViewById<TextView>(R.id.tv_read_status)
        tvWriteStatus = findViewById<TextView>(R.id.tv_write_status)
        tvStartRemoteDeviceDiscovery = findViewById<TextView>(R.id.tv_startRemoteDeviceDiscovery)
        tvEventHandler = findViewById<TextView>(R.id.tvEventHandler)
        tvReadAllStatus = findViewById<TextView>(R.id.tvReadAllStatus)
        tvGetObjectList.setOnClickListener {
            val remoteDeviceId = edtRemoteDeviceId.text?.toString()?.toIntOrNull() ?: 1001

            val objectList = BACnetManager.getInstance().getObjectList(remoteDeviceId)
            Log.i(TAG, "remoteDeviceId：${remoteDeviceId} size: ${objectList.size}")
            for (objectItem in objectList) {
                Log.i(
                    TAG, "remoteDeviceId：${remoteDeviceId} objectItem ---> \n" +
                            "   ---> typeId ${objectItem.typeId}\n" +
                            "   ---> instanceNumber ${objectItem.instanceNumber}\n" +
                            "   ---> isUninitialized ${objectItem.isUninitialized}\n" +
                            "   ---> objectType ${objectItem.objectType}\n" +
                            "   ---> objectType.typeId ${objectItem.objectType.typeId}\n"
                )
            }
        }
        tvReadAllStatus.setOnClickListener {

            val remoteDeviceId = edtRemoteDeviceId.text?.toString()?.toIntOrNull() ?: 1001
            val localDevice = BACnetManager.getInstance().baCnetConnection?.localDevice
            val remoteDevice = BACnetManager.getInstance().baCnetConnection.findDevice(remoteDeviceId)
            val oids = listOf(
                ObjectIdentifier(ObjectType.analogInput, 0),
                ObjectIdentifier(ObjectType.analogInput, 1),
                ObjectIdentifier(ObjectType.analogInput, 2)
            )
            val values: PropertyValues = RequestUtils.readOidPresentValues(
                localDevice,
                remoteDevice,
                oids,
                null
            )
            values?.let {
                // for (index in oids.indices){
                //     val value0 = values.get(oids[index], PropertyIdentifier.presentValue)
                //     // Log.i(TAG, "remoteDeviceId：${remoteDeviceId} value --->${(value0 as CharacterString).toString()} \n")
                //     Log.i(TAG, "remoteDeviceId：${remoteDeviceId} value --->${value0} \n")
                // }

                for (oid in oids) {

                    val value = values.getNoErrorCheck(oid, PropertyIdentifier.presentValue)
                    if (value is ErrorClassAndCode) {
                        Log.i(TAG, "ErrorClassAndCode $oid = $value")
                        continue
                    }
                    if (value != null) {
                        Log.i(TAG, "$oid = $value")
                    } else {
                        Log.w(TAG, "$oid 读取失败")
                    }
                }
            }

            // for (propertyValue in values) {
            //     propertyValue.getValue(oids)
            //     Log.i(TAG, "remoteDeviceId：${remoteDeviceId} propertyValue ---> \n" +
            //             "   ---> propertyIdentifier ${propertyValue.propertyIdentifier}\n" +
            //             "   ---> instanceNumber ${propertyValue.objectIdentifier.instanceNumber}\n" +
            //             "   ---> objectType ${propertyValue.objectIdentifier.objectType}\n"
            //     )
            // }

        }
        tvReadStatus.setOnClickListener {

            val remoteDeviceId = edtRemoteDeviceId.text?.toString()?.toIntOrNull() ?: 1001

            // // 获取对象列表并读取第一个 analog-input 对象的 presentValue
            // val objectList = BACnetManager.getInstance().getObjectList(remoteDeviceId)
            // val firstAnalogInput = objectList.find { it.objectType == ObjectType.analogInput }
            //
            // if (firstAnalogInput != null) {
            //     Log.i(TAG, "正在读取对象: ${firstAnalogInput.objectType}, 实例号: ${firstAnalogInput.instanceNumber}")
            //     BACnetManager.getInstance().read(remoteDeviceId, firstAnalogInput, PropertyIdentifier.presentValue, object : BACnetDataListener {
            //         override fun onSuccess(baCnetDataObject: BACnetDataObject?) {
            //             if (baCnetDataObject != null && baCnetDataObject.value != null) {
            //                 Log.i(TAG, "读取成功 - remoteDeviceId: ${remoteDeviceId}, 对象: ${firstAnalogInput.objectType}, 实例号: ${firstAnalogInput.instanceNumber}, 值: ${baCnetDataObject.value}")
            //             } else {
            //                 Log.i(TAG, "读取成功但值为空")
            //             }
            //         }
            //
            //         override fun onFail(message: String?) {
            //             Log.e(TAG, "读取失败: $message")
            //         }
            //     })
            // } else {
            //     Log.e(TAG, "未找到 analog-input 对象")
            // }

            val instanceNumber = 2 // 替换为实际的对象实例号
            val objectIdentifier = ObjectIdentifier(ObjectType.analogInput, instanceNumber) // ObjectType   模拟量输入0
            val propertyIdentifier = PropertyIdentifier.presentValue // 属性标识符（描述）
            BACnetManager.getInstance().read(remoteDeviceId, objectIdentifier, propertyIdentifier, object : BACnetDataListener {
                override fun onSuccess(baCnetDataObject: BACnetDataObject?) {
                    if (baCnetDataObject != null && baCnetDataObject.value != null) {
                        Log.i(
                            TAG,
                            "读取成功 - remoteDeviceId: ${remoteDeviceId}, 对象: ${objectIdentifier.objectType}, 实例号: ${objectIdentifier.instanceNumber}, 值: ${baCnetDataObject.value}"
                        )
                    } else {
                        Log.i(TAG, "读取成功但值为空")
                    }
                }

                override fun onFail(message: String?) {
                    Log.e(TAG, "读取失败: $message")
                }
            })
        }
        tvWriteStatus.setOnClickListener {
            val remoteDeviceId = edtRemoteDeviceId.text?.toString()?.toIntOrNull() ?: 1001

            // 获取对象列表并写入第一个 analog-input 对象的 presentValue
            val objectList = BACnetManager.getInstance().getObjectList(remoteDeviceId)
            val firstAnalogInput = objectList.find { it.objectType == ObjectType.analogInput }

            if (firstAnalogInput != null) {
                try {
                    // 创建要写入的值 (使用 Real 类型，即浮点数)
                    val valueToWrite = Real(25.5f) // 写入值 25.5

                    Log.i(TAG, "正在写入对象: ${firstAnalogInput.objectType}, 实例号: ${firstAnalogInput.instanceNumber}, 值: 25.5")
                    BACnetManager.getInstance().write(remoteDeviceId, firstAnalogInput, valueToWrite)
                    Log.i(TAG, "写入指令已发送")
                } catch (e: Exception) {
                    Log.e(TAG, "写入失败: ${e.message}")
                }
            } else {
                Log.e(TAG, "未找到 analog-input 对象")
            }
        }
        tvStartRemoteDeviceDiscovery.setOnClickListener {
            try {
                // 获取本地设备并启动远程设备发现
                val localDevice = BACnetManager.getInstance().getBACnetConnection()?.localDevice
                if (localDevice == null) {
                    Log.e(TAG, "本地设备未初始化")
                    return@setOnClickListener
                }

                // 启动远程设备发现
                localDevice.startRemoteDeviceDiscovery(CacheUpdate.ALWAYS) { remoteDevice ->
                    // 发现到远程设备时的回调
                    Log.i(TAG, "发现远程设备: 实例号=${remoteDevice.getInstanceNumber()}, 地址=${remoteDevice.getAddress()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "启动设备发现失败: ${e.message}")
            }
        }
        initEventHandler()
    }

    private fun initEventHandler() {
        try {
            // 获取本地设备并启动远程设备发现
            BACnetManager.getInstance().baCnetConnection?.localDevice?.eventHandler?.addListener(object : DeviceEventListener {
                override fun listenerException(e: Throwable?) {
                    Log.e(TAG, "事件处理异常: ${e?.message}")
                }

                override fun iAmReceived(d: RemoteDevice?) {
                    Log.i(TAG, "收到 I-Am 消息: ${d?.instanceNumber}, ${d?.address}")
                }

                override fun allowPropertyWrite(
                    from: Address?,
                    obj: BACnetObject?,
                    pv: PropertyValue?
                ): kotlin.Boolean {
                    Log.i(TAG, "允许属性写入: ${pv?.propertyIdentifier}, ${pv?.propertyArrayIndex}")
                    return true
                }

                override fun propertyWritten(
                    from: Address?,
                    obj: BACnetObject?,
                    pv: PropertyValue?
                ) {
                    Log.i(TAG, "属性写入: from ${from}, ${pv?.propertyIdentifier}, ${pv?.propertyArrayIndex}")
                }

                override fun iHaveReceived(d: RemoteDevice?, o: RemoteObject?) {
                    Log.i(TAG, "收到 I-Have 消息: ${d?.getInstanceNumber()}, ${o?.objectIdentifier}")
                }

                override fun covNotificationReceived(
                    subscriberProcessIdentifier: UnsignedInteger?,
                    initiatingDeviceIdentifier: ObjectIdentifier?,
                    monitoredObjectIdentifier: ObjectIdentifier?,
                    timeRemaining: UnsignedInteger?,
                    listOfValues: SequenceOf<PropertyValue?>?
                ) {
                    Log.i(
                        TAG,
                        "COV 通知: ${subscriberProcessIdentifier}, ${initiatingDeviceIdentifier}, ${monitoredObjectIdentifier}, ${timeRemaining}, ${listOfValues}"
                    )
                }

                override fun eventNotificationReceived(
                    processIdentifier: UnsignedInteger?,
                    initiatingDeviceIdentifier: ObjectIdentifier?,
                    eventObjectIdentifier: ObjectIdentifier?,
                    timeStamp: TimeStamp?,
                    notificationClass: UnsignedInteger?,
                    priority: UnsignedInteger?,
                    eventType: EventType?,
                    messageText: CharacterString?,
                    notifyType: NotifyType?,
                    ackRequired: Boolean?,
                    fromState: EventState?,
                    toState: EventState?,
                    eventValues: NotificationParameters?
                ) {
                    Log.i(
                        TAG,
                        "事件通知: ${processIdentifier}, ${initiatingDeviceIdentifier}, ${eventObjectIdentifier}, ${timeStamp}, ${notificationClass}, ${priority}, ${eventType}, ${messageText}, ${notifyType}, ${ackRequired}, ${fromState}, ${toState}, ${eventValues}"
                    )
                }

                override fun textMessageReceived(
                    textMessageSourceDevice: ObjectIdentifier?,
                    messageClass: Choice?,
                    messagePriority: MessagePriority?,
                    message: CharacterString?
                ) {
                    Log.i(TAG, "文本消息: ${textMessageSourceDevice}, ${messageClass}, ${messagePriority}, ${message}")
                }

                override fun synchronizeTime(
                    from: Address?,
                    dateTime: DateTime?,
                    utc: kotlin.Boolean
                ) {
                    Log.i(TAG, "同步时间: ${from}, ${dateTime}, ${utc}")
                }

                override fun requestReceived(from: Address?, service: Service?) {
                    Log.i(TAG, "收到请求: ${from}, ${service}")
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "启动设备发现失败: ${e.message}")
        }
    }

    fun initBACnetManager(localDeviceId: Int) {
        BACnetManager.getInstance().init(localDeviceId)
    }
}