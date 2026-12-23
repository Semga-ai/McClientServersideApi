package name.modid.clientServersideApi

import com.google.common.io.ByteArrayDataOutput
import java.nio.ByteBuffer
import kotlin.experimental.and
import kotlin.experimental.inv

//
//  Реализация енкодеров для формата строк
//

fun ByteArrayDataOutput.writeLeb128Integer(bytes: ByteArray) {
    var res: Int = 0
    for (byte in bytes.reversed().withIndex()) {
        res = res or (byte.value.and(0x80.toByte().inv()).toInt() shl (byte.index * 7))
        if ((byte.value.and(0x80.toByte())) == 0x7F.toByte()) {
            break
        }
    }
    write(res)
}

fun ByteArrayDataOutput.writeCurrentString(value: String) {
    val foo = value.toByteArray()
    writeLeb128Integer(ByteBuffer.allocate(4).putInt(foo.size).array())
    write(foo)
}