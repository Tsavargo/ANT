package com.example.models.data

enum class RouteType(val code: Int) {
    TRAM(0),
    METRO(1),
    RAIL(2),
    BUS(3),
    FERRY(4),
    TROLLEY(11),
    HEV(109);

    companion object {
        fun fromCode(code: Int): RouteType =
            requireNotNull(entries.find { it.code == code }) { "Invalid route type: $code" }
    }
}
