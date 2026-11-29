package com.srap.wash.logic.state

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

enum class Code(val value: Int) {
    SUCCESS(0),
    ERROR(1),
    NOT_LOGIN(2),
    CODE_ERROR(1001),

    /** 未在枚举中登记的其它业务返回码（如频控 2002 等）：按失败处理，具体原因见响应 msg。 */
    UNKNOWN(-9999);

    companion object {
        /** 宽松解析：遇到未登记的码返回 [UNKNOWN]，绝不抛异常（避免把「短信已发出但返回码未知」误判为崩溃/发送失败）。 */
        fun fromValue(value: Int): Code {
            return entries.firstOrNull { it.value == value } ?: UNKNOWN
        }
    }
}

class CodeAdapter : TypeAdapter<Code>() {
    override fun write(out: JsonWriter, value: Code) {
        out.value(value.value)
    }

    override fun read(reader: JsonReader): Code {
        return Code.fromValue(reader.nextInt())
    }
}
