package com.example.bacnetdemo

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.bacnetdemo.bacne.BACnetDataListener
import com.example.bacnetdemo.bacne.BACnetDataObject
import com.example.bacnetdemo.bacne.BACnetManager
import com.serotonin.bacnet4j.type.enumerated.ObjectType
import com.serotonin.bacnet4j.type.enumerated.PropertyIdentifier
import com.serotonin.bacnet4j.type.primitive.ObjectIdentifier
import com.serotonin.bacnet4j.type.primitive.Real

class MainActivity : ComponentActivity() {

    private val TAG = "MainActivity"

    private lateinit var edtRemoteDeviceId: EditText
    private lateinit var tvGetObjectList: TextView
    private lateinit var tvReadStatus: TextView
    private lateinit var tvWriteStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        initBACnetManager(223344)

        edtRemoteDeviceId = findViewById<EditText>(R.id.edt_remoteDeviceId)
        tvGetObjectList = findViewById<TextView>(R.id.tv_get_object_list)
        tvReadStatus = findViewById<TextView>(R.id.tv_read_status)
        tvWriteStatus = findViewById<TextView>(R.id.tv_write_status)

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
    }

    fun initBACnetManager(localDeviceId: Int) {
        BACnetManager.getInstance().init(localDeviceId)
    }
}