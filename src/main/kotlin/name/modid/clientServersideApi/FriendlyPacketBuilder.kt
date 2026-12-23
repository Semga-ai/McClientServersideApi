package name.modid.clientServersideApi

import com.google.common.io.ByteArrayDataOutput
import com.google.common.io.ByteStreams

object FriendlyPacketBuilder {
    //
    //  Все вызовы parse + packet type функций возвращают Nullable значение. Это сделано для того, что-бы
    //  Вы имели возможность проверять валидность пакета вместе с получением его содержимого
    //


    fun createMessagePayload(
        nameSize: Float,
        descSize: Float,
        minHeight: Float,
        maxWidth: Float,
        name: String,
        desc: String,
        isResponse: Boolean,
        id: Int
    ): ByteArrayDataOutput {
        var outStream = ByteStreams.newDataOutput()

        outStream.writeFloat(nameSize)
        outStream.writeFloat(descSize)
        outStream.writeFloat(minHeight)
        outStream.writeFloat(maxWidth)

        //  !!!
        //
        //  НЕ ИСПОЛЬЗУЙТЕ outStream.writeUtf8("foo") КОГДА ЕСТЬ writeCurrentString
        //
        //  !!!
        outStream.writeCurrentString(name)
        outStream.writeCurrentString(desc)

        outStream.writeBoolean(isResponse)
        outStream.writeInt(id)

        return outStream
    }

    fun createInteractionPayload(
        nameSpace: String,
        id: Int,
        isRemove: Boolean,
    ): ByteArrayDataOutput {
        var outStream = ByteStreams.newDataOutput()

        //  !!!
        //
        //  НЕ ИСПОЛЬЗУЙТЕ outStream.writeUtf8("foo") КОГДА ЕСТЬ writeCurrentString
        //
        //  !!!
        outStream.writeCurrentString(nameSpace)

        outStream.writeInt(id)
        outStream.writeBoolean(isRemove)

        return outStream
    }






    fun parseClientHelloPayload(payload: ByteArray): ClientHelloPayloadMC? {
        if (payload.count() == 4) {
            val foo = ByteStreams.newDataInput(payload)
            return ClientHelloPayloadMC(
                foo.readInt()
            )
        }
        return null
    }

    fun validateClientHelloPayload(payload: ByteArray): Boolean {
        return payload.count() == 4
    }


    fun parseClientResponsePayload(payload: ByteArray): ClientResponsePayloadMC? {
        if (payload.count() == 8) {
            val foo = ByteStreams.newDataInput(payload)
            return ClientResponsePayloadMC(
                foo.readInt(),
                foo.readByte(),
                foo.readByte(),
                foo.readByte(),
                foo.readByte()
            )
        }
        return null
    }

    fun validateClientResponsePayload(payload: ByteArray): Boolean {
        return payload.count() == 8
    }

}



data class ClientHelloPayloadMC(
    val id: Int
)

data class ClientResponsePayloadMC(
    val id: Int,
    val meta: Byte,
    val metaAdditionalFirst: Byte,
    val metaAdditionalSecond: Byte,
    val metaAdditionalThird: Byte
)