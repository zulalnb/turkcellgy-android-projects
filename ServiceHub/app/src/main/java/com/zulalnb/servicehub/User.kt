package com.zulalnb.servicehub

// Varsayılan değerler Firebase deserialization'ın gerektirdiği parametresiz constructor için korunur;
// createdAt alanı model dışında tutulur, yalnızca DB yazma ve sıralama sorgularında kullanılır.
data class User(
    var firstName: String = "",
    var lastName: String = "",
    var serviceCategory: String = ""
)