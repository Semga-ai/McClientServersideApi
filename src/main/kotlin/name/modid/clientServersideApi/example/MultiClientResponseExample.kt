package name.modid.clientServersideApi.example

import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.ClientResponsePayloadMC
import name.modid.clientServersideApi.FriendlyPacketBuilder
import org.bukkit.Location
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class MultiClientResponseExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    override fun init() {
        //
        //  В этом контексте коллекция рабочая, но скорее всего при использовании API вы бы сделали что-то вроде MutableMap<ClientResponsePayloadMC, Consumer<Player>>,
        //  Что-бы передавать туда игрока, вызвавшего событие. А возможно заместо ClientResponsePayloadMC вам было бы удобней использовать битмаски или условия
        //
        val data: MutableMap<ClientResponsePayloadMC, Runnable> = mutableMapOf()
        //
        //  Создаю айди для каждого вида подписчика события что-бы их различать. Тут можно было бы спользовать лишь 2 вида айди, да даже лишь один тк это не помешает идентификации,
        //  Но для примера я буду использовать раздельные виды. Представим что все оставшиеся битмаски у каждого айди уже заняти и нам пришлось пойти на такой шаг
        //
        val interId = 100
        var ignoreId = 101
        var rejectId = 102
        var acceptId = 103




        //  Мета 2 это сигнал о вызове интеракции. Он происходит после нажатия кнопки взаимодействия в случае если у игрока в данный момент есть виджет интеракции.
        //
        //  Здесь идёт подписка на событие с айди нашей интеракции.
        //
        //  Вы должны сами обезопасить события что-бы человек не смог вызывать их используя какой-то фаззер или простой подбор айди.
        //  В этом примере API специально оформлена не безопасно и криво, тут будут подчёркнуты все места, где может произойти IB (Неопределённое поведение) или рекомендации.
        //
        //  Вы можете отправлять множеству клиентов виджеты с одинаковым айди, но проследите что-бы если эти виджеты интерактивны
        //  у игроков не случались ситуации когда они имеют одинаковый айди и вы не сможете разлечить их между собой,
        //  Но в обычной разработке вы, вероятно, создадите 1 слушателя на ваш основной айди.
        //
        data[ClientResponsePayloadMC(interId, 2,0,0,0)] = Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        0f,
                        275f,
                        "Интеракция",
                        "Игрок чёто жмякнул!",
                        false,
                        0).toByteArray())
            }
        }


        //  Первая дополнительная мета при основной мете 0 (Тоесть reject) служит причиной отказа. При значении 0 - обычный отказ. При значении 1 - это таймаут
        //
        //  Как вы видите тут не проверяется действительно ли мы отправляли игроку виджет с айди ignoreId или он отправил его по своей прихоти. Запомните эти моменты,
        //  Их важно замечать что-бы вашу реализацию не смогли эксплоатировать
        //
        data[ClientResponsePayloadMC(ignoreId, 0,1,0,0)] = Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Проигнорировано",
                        "Игрок прогнорировал",
                        false,
                        0).toByteArray())
            }
        }


        //  Мета 0 это событие reject интерактивного сообщения
        //
        //  Тут ситуация та же, что и с верхним. Спойлер - ниже будет тоже самое
        //
        data[ClientResponsePayloadMC(rejectId, 0,0,0,0)] = Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        0f,
                        275f,
                        "Отклонено",
                        "Игрок отклонил",
                        false,
                        0).toByteArray())
            }
        }

        //  Мета 1 это событие принятия интерактивного сообщения
        data[ClientResponsePayloadMC(acceptId, 1,0,0,0)] = Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        0f,
                        275f,
                        "Принято",
                        "Игрок принял",
                        false,
                        0).toByteArray())
            }
        }


        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")


        //  [ Client side ]
        //  Структура:
        //      Int: id
        //      Byte: meta
        //      Byte: additional meta first
        //      Byte: additional meta second
        //      Byte: additional meta third
        //
        //  Основной пакет для ответа клиента. Дополнительная мета служит флагами, что позволяет создавать ответы на события вложенностью до 3х байт.
        //  Ещё удобно использовать битмаски
        //  Карта меты:
        //      0 - Событие отклонения интерактивного сообщения
        //          Первая дополнительная мета:
        //          0 - Обычный reject
        //          1 - Таймаут от клиента
        //      1 - Событие принятия интерактивного сообщения
        //      2 - Вызов интеракции
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_response", { _, plr, payload ->

            //
            //  Используйте FriendlyPacketBuilder для валидации, парсинга, сборки пакетов. Он безопасен и содержит все рекомендации
            //
            val foo = FriendlyPacketBuilder.parseClientResponsePayload(payload)
            if (foo != null) {
                data[foo]?.run()
                return@registerIncomingPluginChannel
            }
        })


        server.scheduler.runTaskLater(plugin, Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Проигнорируй",
                        "",
                        true,
                        ignoreId).toByteArray()
                )
            }
        }, 100L)

        server.scheduler.runTaskLater(plugin, Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Отклони",
                        "",
                        true,
                        rejectId).toByteArray()
                )

                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Прими",
                        "",
                        true,
                        acceptId).toByteArray()
                )
            }
        }, 220L)



        server.scheduler.runTaskTimer(plugin, Runnable {
            server.onlinePlayers.forEach {
                if (it.location.distance(Location(server.worlds[0], -19.0,108.0, -5.0)) < 5) {
                    //
                    //  Вы можете безопасно циклично отправлять игроку одно и то же интерактивное событие. Таким образом оно будет перебивать те, что были до него.
                    //  При получении новой интеракции клиент удалит старую и поставит новую.
                    //  Хорошим тоном будет создание системы приоритетов у интеракций, что могут оказаться рядом.
                    //  Я имею в виду следующее:
                    //  У необязательных событий создаём кеш и отправляем игрокам его лишь раз при тригере. Это позволит более важным событиям перебить очередь
                    //  У обязательных отправлять событие циклично. Если у клиента в приоритете всё ещё ваше событие - ничего не произойдёт, в противном случае вы поставите своё в приоритет
                    //
                    //  В данном случае для безопасности нужно было бы реализовать кеш, который бы позволил нам как перейти к более низкому приоритету (По желанию),
                    //  Так и обезопасить нашу реализацию путём проверки с кешем при получении события интеракции. Сейчас реализация не безопасна
                    //
                    it.sendPluginMessage(plugin,
                        "reliquary:interact_payload",
                        FriendlyPacketBuilder.createInteractionPayload(
                            "Взаимодействовать",
                            interId,
                            false).toByteArray()
                    )
                } else {
                    it.sendPluginMessage(plugin,
                        "reliquary:interact_payload",
                        FriendlyPacketBuilder.createInteractionPayload(
                            "",
                            interId,
                            true).toByteArray()
                        //  Если в этой сигнатуре использовать заместо interId нулевой айди, вы удалите все интеракции что сейчас висят на клиенте.
                        //  В противном случае интеракция удалится только если в данный момент есть интеракция с этим айди
                    )
                }
            }
        }, 1L, 20L)
    }
}