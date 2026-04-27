package com.kmnaseef.climber.vm

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress


private const val tag = "vm"

class MainViewModel(application: Application) : AndroidViewModel(application) {

/**
     * 1. create datagram socket with port
     * 2. listen port (it is blocking function)
     *      if the esp32 connected to android, it will send some dummy packets. so we will get climberIp
     * 3. once get the climberIp, start sending vertical and horiz values continuously
     * 4. datagram packet is a ByteArray.
     *      first element is vertical value and second is horizontal value
*/

    private val port = 1234
    private var socket: DatagramSocket? = null
    private var esp32_ip: String = "192.168.4.1"

    var verticalValue   by mutableFloatStateOf(0f)
    var horizontalValue by mutableFloatStateOf(0f)

    init {
        sendToClimber()
    }

    private fun sendToClimber(){
        try {
            socket = DatagramSocket(port)
            //val buffer = ByteArray(1024)
            //val receivePacket = DatagramPacket(buffer, buffer.size)

            viewModelScope.launch(Dispatchers.IO) {

                while (true){
                    val data = getSpeedFromSliderValue()
                    val address = InetAddress.getByName(esp32_ip)
                    val packet = DatagramPacket(data, data.size, address, port)
                    socket?.send(packet)
                    delay(50)
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getSpeedFromSliderValue(): ByteArray{

        val udpData = ByteArray(2)
        udpData[0] = verticalValue.toInt().toByte()
        udpData[1] = horizontalValue.toInt().toByte()
        return udpData
    }

    override fun onCleared() {
        super.onCleared()
        socket?.close()
    }
}
