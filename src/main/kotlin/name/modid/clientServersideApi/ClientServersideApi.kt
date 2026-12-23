package name.modid.clientServersideApi

import name.modid.clientServersideApi.example.MultiClientResponseExample
import name.modid.clientServersideApi.example.OnJoinHelloMessageExample
import name.modid.clientServersideApi.example.OnJoinInteractMessageExample
import name.modid.clientServersideApi.example.TestInit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin





//
//------------------------------------------------------|
//                                                      |
//                                                      |
//               >>  All payload types <<               |
//                                                      |
//                                                      |
//------------------------------------------------------|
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
//
//
//------------------------------------------------------
//
//
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")
//
//
//  [ Server side ]
//  Структура:
//      Utf8: name space
//      Int: id
//      Bool: is remove
//
//  Важно!
//      Все типы, где используется формат Utf8 для кодирования применяйти ByteArrayDataOutput.writeCurrentString(value: String) а не обычный writeString.
//      Формат Utf8 требует запись длины строки в виде LEB128, что используется только в моей реализации записи с помощью ByteArrayDataOutput.writeLeb128Integer.
//      С.м Extensions.kt
//
//  Создаёт или уничтожает интеракции
//
//
//
//------------------------------------------------------    <<                  >>  ------------------------------------------------------
//------------------------------------------------------   << Client side here!! >> ------------------------------------------------------
//------------------------------------------------------    <<                  >>  ------------------------------------------------------
//
//
//
//  [ Client side ]
//  Содержит только версию клиента в формате Integer
//
//server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->
//
//
//
//------------------------------------------------------
//
//
//
//  [ Client side ]
//  Структура:
//      Int: id
//      Byte: meta
//      Byte: additional meta first
//      Byte: additional meta second
//      Byte: additional meta third
//
//  Основной пакет для ответа клиента. Дополнительная мета служит флагами, что позволяет создавать ответы на события вложенностью до 3х байт. + удобно использовать битмаски
//  Карта меты:
//      0 - Событие отклонения интерактивного сообщения
//          Первая дополнительная мета:
//          0 - Обычный reject
//          1 - Таймаут от клиента
//      1 - Событие принятия интерактивного сообщения
//      2 - Вызов интеракции
//
//
//  Примеры есть в MultiClientResponseExample
//
//server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_response", {_, plr, payload ->




data class Client(
    private val id: Int
)


class ClientServersideApi: JavaPlugin() {
    private val clientSet = hashMapOf<Player, Client>()
    private val testSet = hashSetOf<TestInit>()

    override fun onEnable() {
        testSet.add(OnJoinHelloMessageExample(server, this, clientSet))
        testSet.add(OnJoinInteractMessageExample(server, this, clientSet))
        testSet.add(MultiClientResponseExample(server, this, clientSet))

        testSet.forEach {
            it.init()
        }
    }
}
