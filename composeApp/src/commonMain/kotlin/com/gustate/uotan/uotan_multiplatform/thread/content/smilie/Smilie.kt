package com.gustate.uotan.uotan_multiplatform.thread.content.smilie

data class Smilie(
    val title: String,
    val x: Int,
    val y: Int,
    val w: Int = 44,
    val h: Int = 44,
    val triggers: List<String>
) {
    // 表情映射表
    companion object {
        val smilieList = listOf(
            Smilie(title = "微笑", x = 0, y = 0, triggers = listOf(":)", ":-)", "(:")),
            Smilie(title = "眨眼", x = 0, y = -352, triggers = listOf(";)")),
            Smilie(title = "皱眉", x = 0, y = -528, triggers = listOf(":(")),
            Smilie(title = "疯狂的", x = 0, y = -132, triggers = listOf(":mad:", ">:(", ":@")),
            Smilie(title = "困惑的", x = 0, y = -308, triggers = listOf(":confused:")),
            Smilie(title = "酷", x = 0, y = -88, triggers = listOf(":cool:", "8-)")),
            Smilie(title = "调皮", x = 0, y = -264, triggers = listOf(":p", ":P", ":-p", ":-P")),
            Smilie(title = "大笑", x = 0, y = -44, triggers = listOf(":D")),
            Smilie(title = "惊慌", x = 0, y = -484, triggers = listOf(":eek:", ":o")),
            Smilie(title = "哎呀！", x = 0, y = -440, triggers = listOf(":oops:")),
            Smilie(title = "翻白眼", x = 0, y = -220, triggers = listOf(":rolleyes:")),
            Smilie(title = "Er... what?", x = 0, y = -616, triggers = listOf("o_O", "O_o", "o.O", "O.o")),
            Smilie(title = "Cautious", x = 0, y = -836, triggers = listOf(":cautious:")),
            Smilie(title = "Censored", x = 0, y = -1320, triggers = listOf(":censored:")),
            Smilie(title = "Crying", x = 0, y = -968, triggers = listOf(":cry:")),
            Smilie(title = "爱了", x = 0, y = -1012, triggers = listOf(":love:")),
            Smilie(title = "Laugh", x = 0, y = -792, triggers = listOf(":LOL:")),
            Smilie(title = "ROFL", x = 0, y = -572, triggers = listOf(":ROFLMAO:")),
            Smilie(title = "Sick", x = 0, y = -1364, triggers = listOf(":sick:")),
            Smilie(title = "Sleep", x = 0, y = -704, triggers = listOf(":sleep:")),
            Smilie(title = "Sneaky", x = 0, y = -1408, triggers = listOf(":sneaky:")),
            Smilie(title = "Thumbs up", x = 0, y = -1100, triggers = listOf("(y)")),
            Smilie(title = "Thumbs down", x = 0, y = -1144, triggers = listOf("(n)")),
            Smilie(title = "Unsure", x = 0, y = -1056, triggers = listOf(":unsure:")),
            Smilie(title = "Whistling", x = 0, y = -1496, triggers = listOf(":whistle:")),
            Smilie(title = "Coffee", x = 0, y = -396, triggers = listOf(":coffee:")),
            Smilie(title = "Giggle", x = 0, y = -660, triggers = listOf(":giggle:")),
            Smilie(title = "Alien", x = 0, y = -1232, triggers = listOf(":alien:")),
            Smilie(title = "Devil", x = 0, y = -1276, triggers = listOf(":devilish:")),
            Smilie(title = "Geek", x = 0, y = -176, triggers = listOf(":geek:")),
            Smilie(title = "大便", x = 0, y = -924, triggers = listOf(":poop:")),
            Smilie(title = "Ninja", x = 0, y = -748, triggers = listOf(":ninja:"))
        )
    }
}