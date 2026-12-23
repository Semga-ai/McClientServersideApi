package name.modid.clientServersideApi.example

import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.FriendlyPacketBuilder
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class OnJoinInteractMessageExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    private val nameSize: Float = 16f
    private val descSize: Float = 12f
    private val minHeight: Float = 115f
    private val maxWidth: Float = 275f



    private var id = 0


    override fun init() {


        //
        //  Server side
        //  Структура:
        //      Float: Name text size
        //      Float: Description text size
        //      Float: Min banner height
        //      Float: Max banner width
        //      Utf8: Name text
        //      Utf8: Description text
        //      Bool: Is has response
        //      Int: Id
        //
        //  Важно!
        //      Все типы, где используется формат Utf8 для кодирования применяйти ByteArrayDataOutput.writeCurrentString(value: String) а не обычный writeString.
        //      Формат Utf8 требует запись длины строки в виде LEB128, что используется только в моей реализации записи с помощью ByteArrayDataOutput.writeLeb128Integer.
        //      С.м Extensions.kt
        //
        //  Сообщение уничтожается после 10_000 мс. Если Is has response == false вы можете подставлять любой айди, я рекомендую нулевой
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")


        //
        //  [ Client side ]
        //  Содержит только версию клиента в формате Integer
        //
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->

            //
            //  Используйте FriendlyPacketBuilder для валидации, парсинга, сборки пакетов. Он безопасен и содержит все рекомендации
            //
            val foo = FriendlyPacketBuilder.parseClientHelloPayload(payload)
            if (foo != null) {
                clientSet[plr] = Client(foo.id)


                //
                //  Используйте FriendlyPacketBuilder для валидации, парсинга, сборки пакетов. Он безопасен и содержит все рекомендации
                //
                val messagePayload = FriendlyPacketBuilder.createMessagePayload(
                    nameSize,
                    descSize,
                    minHeight,
                    maxWidth,
                    "Привет!",
                    "Это интерактивное уведомление.",
                    true,
                    id
                ).toByteArray()
                //
                //  Вы можете отправлять множеству клиентов виджеты с одинаковым айди, но проследите что-бы если эти виджеты интерактивны
                //  у игроков не случались ситуации когда они имеют одинаковый айди и вы не сможете разлечить их между собой.
                //
                //  Поэтому я использовал инкремент в поле id, на самом деле есть множество способов решить эту проблему, но здесь нет смысла переусложнять.
                //  Возможно у вас возникнет вопрос: "Зачем мы делаем инкремент в айди если мы отправляем его лишь один раз при заходе. Разве это не будет гарантом что мы сможем различить их?"
                //  И вы будете правы в конктексте, где нам не важно прошлый это пакет или же новый, но в противном случае играет роль архитектура клиента.
                //  После перезахода он не удаляет виджеты, он сохраняет их и выполняет поставленную логику. Следовательно
                //  Если мы хотели бы изменять логику в зависимости от "свежести" пакета, нам пришлось в любом случае пришлось использовать динамический пул айди для идентификации
                //
                //  Представьте что у нас как раз 2 случай, хоть это и не так. Я сделал именно его что-бы подвести к некоторым нюансам, что могут вызвать неожиданные визуальные баги
                //
                id += 1



                server.scheduler.runTaskLater(plugin, Runnable {
                    plr.sendPluginMessage(plugin, "reliquary:message_payload", messagePayload)
                }, 55L)
            }
        })
    }
}