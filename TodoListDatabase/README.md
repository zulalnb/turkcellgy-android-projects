# Todo List Database

Bu proje, Android uygulamalarında verileri cihaz üzerinde saklamak için yerel SQLite veritabanı kullanımını öğrenmek amacıyla hazırlanmıştır.

Uygulama, yapılacak işleri (`Todo`) bir veritabanı tablosunda saklar. Veritabanı işlemleri `SQLiteOpenHelper` ve `SQLiteDatabase` kullanılarak gerçekleştirilir. `TodoDAO` sınıfı ekleme, listeleme, güncelleme ve silme işlemlerini yönetir.

## Konu: Yerel Veritabanı

Yerel veritabanı, uygulamanın verilerini internet bağlantısına ihtiyaç duymadan kullanıcının cihazında saklamasını sağlar. Uygulama kapatılıp yeniden açıldığında veriler cihazda tutulmaya devam eder.

Android'de SQLite, ilişkisel bir yerel veritabanı sunar. Veriler tablolarda saklanır; SQL sorguları kullanılarak eklenebilir, okunabilir, güncellenebilir ve silinebilir. Bu projede her yapılacak iş `id`, `title` ve `content` alanlarıyla temsil edilir.

Yerel veritabanı, verileri farklı cihazlarla otomatik olarak eşitlemez. Cihazdan silinen uygulamanın veritabanı da genellikle uygulama verileriyle birlikte kaldırılır.

## SQLiteOpenHelper

`SQLiteOpenHelper`, veritabanını oluşturma ve sürüm değişikliklerini yönetme işlemlerini kolaylaştıran Android sınıfıdır.

Bu projedeki `DatabaseOpenHelper`, `TodoDb` isimli veritabanıyla çalışır. Veritabanı ilk oluşturulduğunda `onCreate()` çağrılır ve `Todo` tablosu oluşturulur.

```kotlin
val sql = """CREATE TABLE Todo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT,
    content TEXT
)"""

db!!.execSQL(sql)
```

- `id`: Her kayıt için otomatik artan birincil anahtardır.
- `title`: Yapılacak işin başlığını tutar.
- `content`: Yapılacak işle ilgili içeriği tutar.
- `execSQL()`: Veritabanında SQL komutunu çalıştırır.

`TodoDb` veritabanının adı, sürüm numarası ise `1` olarak belirlenmiştir. `onUpgrade()` metodu projede henüz uygulanmadığı için sonraki veritabanı şema değişikliklerine yönelik bir geçiş işlemi bulunmaz.

## Todo Modeli

`Todo` sınıfı, veritabanındaki bir kaydın uygulama içindeki karşılığıdır.

```kotlin
class Todo {
    var id: Int? = null
    var title: String? = null
    var content: String? = null
}
```

Veritabanından okunan satırlar `Todo` nesnelerine dönüştürülür. Yeni kayıt eklenirken de başlık ve içerik bu model üzerinden DAO sınıfına aktarılır.

## DAO ile Veritabanı İşlemleri

`TodoDAO`, veritabanına erişim ve kayıt işlemlerini tek bir sınıfta toplar. `open()` yazılabilir veritabanını açar; işlem tamamlandığında `close()` veritabanı bağlantısını kapatır.

### Kayıt Ekleme — Create

Yeni bir `Todo` kaydı eklemek için `ContentValues` kullanılır. `ContentValues`, sütun adlarıyla değerleri eşleştirerek SQLite işlemlerine aktarır.

```kotlin
val values = ContentValues().apply {
    put("title", todo.title)
    put("content", todo.content)
}

database!!.insert("todo", null, values)
```

`insert()` metodu kaydı tabloya ekler. `id` alanı otomatik arttığı için ekleme sırasında ayrıca verilmez.

### Kayıtları Okuma — Read

`getAll()` metodu tablodaki kayıtları sorgular ve her satırı bir `Todo` nesnesine dönüştürür.

```kotlin
val sql = "SELECT * FROM Todo"
val cursor = database!!.rawQuery(sql, null)
```

`Cursor`, sorgu sonucundaki satırlar üzerinde gezinmeyi sağlar. `moveToFirst()` ilk kayda, `moveToNext()` sonraki kayda ilerler. Okuma tamamlandığında `Cursor` kapatılır.

### Kayıt Güncelleme — Update

`update()` metodu, `id` değerine göre seçilen kaydın başlık ve içerik alanlarını değiştirir.

```kotlin
database!!.update(
    "todo",
    values,
    "id = ?",
    arrayOf(todo.id.toString())
)
```

`id = ?` koşulundaki değer parametre olarak verilir. Böylece güncelleme yalnızca eşleşen kaydı etkiler.

### Kayıt Silme — Delete

`delete()` metodu, verilen `id` değerine sahip kaydı siler.

```kotlin
database!!.delete(
    "todo",
    "id = ?",
    arrayOf(id.toString())
)
```

Projede ekleme ve okuma metotları uygulama açılışında çağrılır. Güncelleme ve silme metotları tanımlıdır ancak `MainActivity` içindeki çağrıları yorum satırında bırakılmıştır.

## Uygulama Akışı

1. `MainActivity` içerisinde `TodoDAO` oluşturulur.
2. Örnek başlık ve içeriğe sahip bir `Todo` nesnesi hazırlanır.
3. `add()` ile kayıt yerel veritabanına eklenir.
4. `getAll()` ile tablodaki kayıtlar okunur.
5. Okunan kayıtların `id`, `title` ve `content` değerleri Logcat çıktısına yazdırılır.
6. `update()` ve `delete()` metotları DAO içerisinde örnek olarak bulunur; çağrıları etkin değildir.

Uygulama her açıldığında ekleme işlemi çalıştığı için aynı örnek kayıt tekrar eklenebilir.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- SQLite
- SQLiteOpenHelper
- SQLiteDatabase
- ContentValues
- Cursor
- AndroidX AppCompat
- ConstraintLayout

## Öğrenme Kazanımları

- Yerel veritabanının ne olduğunu ve hangi durumlarda kullanıldığını anlama.
- SQLite ile tablo oluşturma.
- `SQLiteOpenHelper` üzerinden veritabanı oluşturma yapısını öğrenme.
- `ContentValues` ile kayıt ekleme ve güncelleme.
- SQL sorgusu ve `Cursor` kullanarak verileri okuma.
- DAO sınıfıyla veritabanı işlemlerini bir araya getirme.
- CRUD işlemlerinin (Create, Read, Update, Delete) temel kullanımını öğrenme.

## Kaynaklar

- [Android’de SQLite ile veri saklama](https://developer.android.com/training/data-storage/sqlite)
- [`SQLiteOpenHelper` API referansı](https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper)
- [`SQLiteDatabase` API referansı](https://developer.android.com/reference/android/database/sqlite/SQLiteDatabase)
- [`ContentValues` API referansı](https://developer.android.com/reference/android/content/ContentValues)
- [`Cursor` API referansı](https://developer.android.com/reference/android/database/Cursor)
- [Room ile yerel veritabanında veri saklama](https://developer.android.com/training/data-storage/room)