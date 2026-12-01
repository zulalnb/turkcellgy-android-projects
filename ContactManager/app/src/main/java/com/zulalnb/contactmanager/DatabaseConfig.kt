package com.zulalnb.contactmanager

enum class DatabaseSource(val dbName: String) {
    LOCAL("ContactDb"),
    EXTERNAL("ContactExternalDb")
}

object DatabaseConfig {
    var activeSource: DatabaseSource = DatabaseSource.EXTERNAL
}
