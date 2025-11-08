import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_SCALE_DEVICE_ID
import com.app.saraldairy.utils.PreferenceUtils
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class BluetoothHelper(private val context: Context, private val listener: BluetoothListener) {

    private val bluetoothSockets = ConcurrentHashMap<BluetoothDevice, BluetoothSocket>()
    private val inputStreams = ConcurrentHashMap<BluetoothDevice, InputStream>()
    private val outputStreams = ConcurrentHashMap<BluetoothDevice, OutputStream>()
    private val readThreads = ConcurrentHashMap<BluetoothDevice, Thread>()
    private val isReadingMap = ConcurrentHashMap<BluetoothDevice, Boolean>()
    var selectedDevices = mutableListOf<BluetoothDevice>()

    private val PREFS_NAME = "BluetoothPrefs"
    val KEY_DEVICE_ADDRESSES = "deviceAddresses"
    private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val handler = Handler(Looper.getMainLooper())

    interface BluetoothListener {
        fun onDeviceSelected(device: BluetoothDevice)
        fun onDataReceived(device: BluetoothDevice, data: String)
        fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String)
        fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean)
    }

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    fun isBluetoothAvailable(): Boolean {
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled
    }

    private fun loadStoredDevices() {
        val storedAddresses = PreferenceUtils.getStringSet(KEY_DEVICE_ADDRESSES, emptySet())?.filterNot { it.isEmpty() }?.toSet() ?: emptySet()
        selectedDevices.clear()
        for (address in storedAddresses) {
            val device = bluetoothAdapter?.getRemoteDevice(address)
            Log.d("BluetoothHelper", "Loaded device: $address")
            if (device != null && selectedDevices.none { it.address == device.address }) {
                selectedDevices.add(device)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun saveDevicesToPrefs() {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val addresses = selectedDevices.map { it.address }.toSet()
        with(prefs.edit()) {
            putStringSet(KEY_DEVICE_ADDRESSES, addresses)
            apply()
        }
    }

    @SuppressLint("MissingPermission")
    fun autoConnectStoredDevices() {
        if (!isBluetoothAvailable()) {
            Log.e("BluetoothHelper", "Bluetooth is disabled or not available")
            listener.onConnectionStatusChanged(null, false)
            return
        }
        loadStoredDevices()
        if (selectedDevices.isEmpty()) {
            Log.d("BluetoothHelper", "No stored devices to connect")
            return
        }
        connectToDevices(true)
    }

    fun registerReceiver() {
        context.registerReceiver(mReceiver, IntentFilter("android.bluetooth.devicepicker.action.DEVICE_SELECTED"))
    }

    fun unregisterReceiver() {
        context.unregisterReceiver(mReceiver)
        stopReadingDataForAllDevices()
    }

    private val mReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
            if (device != null && selectedDevices.none { it.address == device.address }) {
                selectedDevices.add(device)
                listener.onDeviceSelected(device)
                saveDevicesToPrefs()
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToStoreDevice(deviceAddress: String,isVisibleDialog : Boolean = false) {
        if (!isBluetoothAvailable()) {
            Log.e("BluetoothHelper", "Bluetooth is disabled or not available")
            listener.onConnectionStatusChanged(null, false)
            return
        }
        val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
        if (device != null) {
            if (selectedDevices.none { it.address == device.address }) {
                selectedDevices.add(device)
                saveDevicesToPrefs()
            }
            connectToDevices(isVisibleDialog)
        } else {
            Log.e("BluetoothHelper", "Stored device not found: $deviceAddress")
            listener.onConnectionStatusChanged(null, false)
        }
    }

    fun isConnected(device: BluetoothDevice? = null): Boolean {
        return if (device == null) {
            bluetoothSockets.any { it.value.isConnected }
        } else {
            bluetoothSockets[device]?.isConnected == true
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevices(isShowDialog: Boolean) {
        for (device in selectedDevices) {
            if (bluetoothSockets.containsKey(device) && bluetoothSockets[device]?.isConnected == true) {
                Log.d("BluetoothHelper", "Device ${device.address} is already connected")
                if (isReadingMap[device] != true) {
                    startReadingData(device)
                }
                continue
            }

            var loadingDialog: ProgressDialog? = null
            if (isShowDialog) {
                loadingDialog = ProgressDialog(context).apply {
                    setMessage("Connecting to ${device.name} (${device.address})...")
                    setCancelable(true)
                    show()
                }
            }

            Thread {
                var socket: BluetoothSocket? = null
                var attempts = 0
                val maxAttempts = 3

                while (attempts < maxAttempts && !isConnected(device)) {
                    try {
                        Log.d("BluetoothHelper", "Attempting connection to ${device.address} (Attempt ${attempts + 1}/$maxAttempts)")
                        socket = createSocket(device)
                        bluetoothAdapter?.cancelDiscovery()
                        socket.connect()

                        if (socket.isConnected) {
                            bluetoothSockets[device] = socket
                            inputStreams[device] = socket.inputStream
                            outputStreams[device] = socket.outputStream
                            isReadingMap[device] = true
                            listener.onConnectionStatusChanged(device, true)
                            startReadingData(device)
                            startKeepAlive(device)

                            Handler(Looper.getMainLooper()).post {
//                                Toast.makeText(context, "Connected to ${device.name} (${device.address})", Toast.LENGTH_SHORT).show()
                                loadingDialog?.dismiss()
                            }
                            break
                        } else {
                            throw IOException("Socket connected but not functional")
                        }
                    } catch (e: IOException) {
                        attempts++
                        Log.e("BluetoothHelper", "Error connecting to ${device.address}: ${e.message}")
                        if (e.message?.contains("read failed, socket might closed or timeout") == true) {
                            Log.w("BluetoothHelper", "Socket timeout or closed detected")
                        }
                        socket?.close()
                        if (attempts < maxAttempts) {
                            Thread.sleep(2000) // Wait 2s before retry
                        }
                    } catch (e: Exception) {
                        Log.e("BluetoothHelper", "Unexpected error connecting to ${device.address}: ${e.message}")
                        break
                    }
                }

                if (!isConnected(device)) {
                    Log.e("BluetoothHelper", "Failed to connect to ${device.address} after $maxAttempts attempts")
                    cleanupDeviceResources(device)
                    listener.onConnectionStatusChanged(device, false)
                    handler.postDelayed({
                        Log.d("BluetoothHelper", "Scheduling retry for ${device.name}")
                        connectToDevices(false)
                    }, 5000)
                }
                loadingDialog?.dismiss()
            }.start()
        }
    }

    @SuppressLint("MissingPermission")
    private fun createSocket(device: BluetoothDevice): BluetoothSocket {
        return try {
            device.createRfcommSocketToServiceRecord(SPP_UUID)
        } catch (e: Exception) {
            Log.w("BluetoothHelper", "Standard socket creation failed: ${e.message}")
            try {
                val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                method.invoke(device, 1) as BluetoothSocket
            } catch (e2: Exception) {
                Log.e("BluetoothHelper", "Fallback socket creation failed: ${e2.message}")
                throw e2
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startReadingData(device: BluetoothDevice) {
        val inputStream = inputStreams[device] ?: return
        val thread = Thread {
            val buffer = ByteArray(1024)
            var bytesRead: Int

            while (isReadingMap[device] == true) {
                try {
                    bytesRead = inputStream.read(buffer)
                    if (bytesRead > 0) {
                        val receivedData = String(buffer, 0, bytesRead)
                        Log.d("BluetoothHelper", "Data from ${device.address}: $receivedData")
                        Handler(Looper.getMainLooper()).post {
                            listener.onDataReceived(device, receivedData)
                            listener.onDataReceivedAnalyzer(device, receivedData)
                        }
                    }
                } catch (e: IOException) {
                    Log.e("BluetoothHelper", "Reading error from ${device.name}: ${e.message}")
                    if (e.message?.contains("socket closed") == true) {
                        isReadingMap[device] = false
                        cleanupDeviceResources(device)
                        listener.onConnectionStatusChanged(device, false)
                        handler.postDelayed({
                            Log.d("BluetoothHelper", "Socket closed, reconnecting ${device.name}")
                            connectToDevices(false)
                        }, 1000)
                    }
                    break
                } catch (e: Exception) {
                    Log.e("BluetoothHelper", "Unexpected error from ${device.name}: ${e.message}")
                    break
                }
            }
        }
        thread.start()
        readThreads[device] = thread
    }

    @SuppressLint("MissingPermission")
    private fun startKeepAlive(device: BluetoothDevice) {
        handler.postDelayed(object : Runnable {
            override fun run() {
                val socket = bluetoothSockets[device]
                if (isReadingMap[device] == true && socket?.isConnected == true) {
                    try {
                        val outputStream = outputStreams[device]
                        outputStream?.write(byteArrayOf(0x00)) // Dummy keep-alive
                        outputStream?.flush()
                        Log.d("BluetoothHelper", "Sent keep-alive to ${device.name}")
                    } catch (e: IOException) {
                        Log.w("BluetoothHelper", "Keep-alive failed for ${device.name}: ${e.message}")
                    }
                    handler.postDelayed(this, 5000) // Every 5s
                }
            }
        }, 5000)
    }

    @SuppressLint("MissingPermission")
    private fun reconnectToDevice(device: BluetoothDevice) {
        Log.d("BluetoothHelper", "Attempting to reconnect to ${device.name} (${device.address})")
        cleanupDeviceResources(device)

        Thread {
            var socket: BluetoothSocket? = null
            var attempts = 0
            val maxAttempts = 5

            while (attempts < maxAttempts && !isConnected(device)) {
                try {
                    socket = createSocket(device)
                    socket.connect()

                    if (socket.isConnected) {
                        bluetoothSockets[device] = socket
                        inputStreams[device] = socket.inputStream
                        outputStreams[device] = socket.outputStream
                        isReadingMap[device] = true
                        listener.onConnectionStatusChanged(device, true)
                        startReadingData(device)
                        startKeepAlive(device)
                        Log.d("BluetoothHelper", "Successfully reconnected to ${device.name}")
                        break
                    }
                } catch (e: Exception) {
                    attempts++
                    Log.e("BluetoothHelper", "Reconnect attempt $attempts failed for ${device.name}: ${e.message}")
                    socket?.close()
                    if (attempts < maxAttempts) {
                        Thread.sleep(2000)
                    }
                }
            }

            if (!isConnected(device)) {
                Log.e("BluetoothHelper", "Max reconnect attempts reached for ${device.name}")
                listener.onConnectionStatusChanged(device, false)
            }
        }.start()
    }

    @SuppressLint("MissingPermission")
    fun cleanupDeviceResources(device: BluetoothDevice) {
        try {
            isReadingMap[device] = false
            readThreads[device]?.interrupt()
            readThreads.remove(device)
            inputStreams[device]?.close()
            inputStreams.remove(device)
            outputStreams[device]?.close()
            outputStreams.remove(device)
            bluetoothSockets[device]?.close()
            bluetoothSockets.remove(device)
        } catch (e: IOException) {
            Log.e("BluetoothHelper", "Error closing socket or cleanup for ${device.name}: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnectDevice(device: BluetoothDevice) {
        cleanupDeviceResources(device)
        selectedDevices.remove(device)
        listener.onConnectionStatusChanged(device, false)
        Log.d("BluetoothHelper", "Disconnected from ${device.name} (${device.address})")
    }

    fun stopReadingData(device: BluetoothDevice) {
        cleanupDeviceResources(device)
        listener.onConnectionStatusChanged(device, false)
    }

    fun stopReadingDataForAllDevices() {
        selectedDevices.toList().forEach { stopReadingData(it) }
        selectedDevices.clear()
    }

    fun hasBluetoothPermissions(): Boolean {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
        return permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    }

    fun requestBluetoothPermissions(activity: Activity) {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
        if (!permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) {
            ActivityCompat.requestPermissions(activity, permissions, 1)
        }
    }

    @SuppressLint("MissingPermission")
    fun sendData(device: BluetoothDevice, data: String) {
        val socket = bluetoothSockets[device]
        if (socket != null && socket.isConnected) {
            try {
                val outputStream = outputStreams[device]
                outputStream?.write(data.toByteArray())
                outputStream?.flush()
                Log.d("BluetoothHelper", "Sent data: $data to ${device.name}")
            } catch (e: Exception) {
                Log.e("BluetoothHelper", "Error sending data to ${device.name}: ${e.message}")
            }
        } else {
            Log.e("BluetoothHelper", "Socket is null or not connected for ${device.name}")
        }
    }


    //Print



    companion object{

        private var bluetoothSocket: BluetoothSocket? = null
        private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
        private var outputStream: OutputStream? = null

        @SuppressLint("MissingPermission")
        private fun createSocket1(device: BluetoothDevice): BluetoothSocket {
            return try {
                device.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"))
            } catch (e: Exception) {
                Log.w("BluetoothHelper", "Standard socket creation failed: ${e.message}")
                try {
                    val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    method.invoke(device, 1) as BluetoothSocket
                } catch (e2: Exception) {
                    Log.e("BluetoothHelper", "Fallback socket creation failed: ${e2.message}")
                    throw e2
                }
            }
        }

        @SuppressLint("MissingPermission")
        fun connectToPrinter(activity: Activity, deviceName: String, isShowDialog: Boolean = true,listener: BluetoothListener) {
                val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter!!.bondedDevices
                val printerDevice: BluetoothDevice? = pairedDevices?.find { it.name == deviceName }

            if (bluetoothSocket?.isConnected == true) {
                Log.d("PrinterHelper", "Already connected to $deviceName")
                listener.onConnectionStatusChanged(printerDevice,true)
                return
            }

            var loadingDialog: ProgressDialog? = null
            if (isShowDialog) {
                loadingDialog = ProgressDialog(activity).apply {
                    setMessage("Connecting to printer: $deviceName...")
                    setCancelable(false)
                    show()
                }
            }

            Thread {
                var attempts = 0
                val maxAttempts = 3
                var socket: BluetoothSocket? = null

                while (attempts < maxAttempts) {
                    try {
                        Log.d("PrinterHelper", "Attempting to connect to $deviceName (Attempt ${attempts + 1}/$maxAttempts)")

                        val pairedDevices = bluetoothAdapter?.bondedDevices
                        val device = pairedDevices?.find { it.name == deviceName }

                        if (device == null) {
                            Log.e("PrinterHelper", "Printer not found in paired devices")
                            break
                        }

                        bluetoothAdapter?.cancelDiscovery()
                        Thread.sleep(500) // Allow discovery to fully stop

                        socket = device.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"))
                        socket.connect()

                        if (socket.isConnected) {
                            outputStream = socket.outputStream
                            Log.d("PrinterHelper", "Connected successfully to $deviceName")

                            Handler(Looper.getMainLooper()).post {
                                loadingDialog?.dismiss()
                                listener.onConnectionStatusChanged(printerDevice,true)
//                                Toast.makeText(activity, "Connected to printer", Toast.LENGTH_SHORT).show()
                            }
                            return@Thread
                        }
                    } catch (e: IOException) {
//                        listener.onConnectionStatusChanged(printerDevice,false)
                        Log.e("PrinterHelper", "Error connecting to printer: ${e.message}")
                        socket?.close()
                        socket = null
                    }

                    attempts++
                    if (attempts < maxAttempts) {
                        Log.d("PrinterHelper", "Retrying connection in 2 seconds...")
                        Thread.sleep(2000)
                    }
                }

                Log.e("PrinterHelper", "Failed to connect to printer after $maxAttempts attempts")
                Handler(Looper.getMainLooper()).post {
                    loadingDialog?.dismiss()
                    listener.onConnectionStatusChanged(printerDevice,true)
//                    Toast.makeText(activity,"Connected To Printer",Toast.LENGTH_SHORT).show()
//                    Toast.makeText(activity, "Failed to connect to printer", Toast.LENGTH_SHORT).show()
                }
            }.start()
        }
        fun closeConnection() {
            try {
                outputStream?.close()
                bluetoothSocket?.close()
            } catch (e: IOException) {
                Log.e("Printer", "Error closing connection", e)
            } finally {
                outputStream = null
                bluetoothSocket = null
            }
        }
        fun initializePrinter(bluetoothSocket: BluetoothSocket) {
            try {
                outputStream = bluetoothSocket.outputStream
                outputStream?.write(byteArrayOf(0x1B, 0x40)) // ESC @ (Reset Printer)
                outputStream?.flush()
                Log.d("Printer", "Printer initialized successfully")
            } catch (e: IOException) {
                Log.e("Printer", "Error initializing printer", e)
                outputStream = null
            }
        }
        //Print Image Receipt
        fun sendTextToPrinterBytes(receiptData: ByteArray) {
            try {
                if (outputStream == null) {
                    Log.e("Printer", "OutputStream is null. Reconnect to printer.")
                    return
                }

                outputStream?.write(receiptData)
                outputStream?.flush()

                // Add spacing
                outputStream?.write("\n\n".toByteArray(Charsets.US_ASCII))
                outputStream?.flush()

                // Send cut command (if supported)
                outputStream?.write(byteArrayOf(0x1D, 0x56, 0x41, 0x10)) // Partial Cut Command
                outputStream?.flush()

            } catch (e: IOException) {
                Log.e("Printer", "Error writing to printer", e)
                e.printStackTrace()
            }
        }

        //Print Text Receipt
        fun sendTextToPrinter(receiptData: String) {
            try {
                if (outputStream == null) {
                    Log.e("Printer", "OutputStream is null. Reconnect to printer.")
                    return
                }

                val printData = formatReceipt(receiptData)
                outputStream?.write(printData)
                outputStream?.flush()

                // Add spacing
                outputStream?.write("".toByteArray())
                outputStream?.flush()

                // Send cut command (if supported)
                outputStream?.write(byteArrayOf(0x1D, 0x56, 0x41, 0x10)) // Partial Cut Command
                outputStream?.flush()

            } catch (e: IOException) {
                Log.e("Printer", "Error writing to printer", e)
                e.printStackTrace()
            }
        }

        // ESC/POS Printer Commands
        private val ESC_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01) // Center align
        private val ESC_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)  // Left align

        private fun formatReceipt(receiptData: String): ByteArray {
            val sb = StringBuilder()


            // Center title
//            sb.append("\n")
//            sb.append(ESC_ALIGN_CENTER)
//        sb.append("** Dairy Milk Report **\n")
//            sb.append(ESC_ALIGN_LEFT)

            // Add separator
//            sb.append("--------------------------------\n")

            // Print receipt data
            sb.append(receiptData)

            // Final message
            sb.append("\n--------------------------------\n")
//            sb.append("<<<<< Thank you >>>>>\n\n")

            return sb.toString().toByteArray(Charsets.UTF_8)
        }



        //Print Image
        fun printImage(bitmap: Bitmap){
            if (outputStream != null) {
                try {
                    val printerBytes = convertBitmapToEscPos(bitmap)
                    outputStream?.write(printerBytes)
                    outputStream?.flush()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        private fun convertBitmapToEscPos(bitmap: Bitmap): ByteArray {
            val width = bitmap.width
            val height = bitmap.height
            val data = ByteArrayOutputStream()

            // ESC * m nL nH  (Graphics Mode)
            data.write(byteArrayOf(0x1B, 0x2A, 33, (width % 256).toByte(), (width / 256).toByte()))

            for (y in 0 until height) {
                for (x in 0 until width step 8) {
                    var byte = 0
                    for (bit in 0 until 8) {
                        val pixelX = x + bit
                        if (pixelX < width) {
                            val pixel = bitmap.getPixel(pixelX, y)
                            if (pixel and 0xFF < 128) { // Convert to black/white
                                byte = byte or (1 shl (7 - bit))
                            }
                        }
                    }
                    data.write(byte)
                }
                data.write(0x0A) // New line
            }

            return data.toByteArray()
        }

        fun disconnectPrint(){
            try {
                outputStream?.close()
                bluetoothSocket?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

        fun centerText(text: String, width: Int): String {
            val textLength = text.length
            return if (textLength >= width) {
                text // If text is longer than width, return as it is
            } else {
                val padding = (width - textLength) / 2
                " ".repeat(padding) + text + " ".repeat(padding)
            }
        }

    }

}