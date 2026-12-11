# Contact Manager

Bu uygulama, Android'de yerel SQLite veritabanı kullanarak kişi kayıtlarını yönetmeyi ve uygulamayla birlikte gelen hazır bir veritabanını kullanmayı öğrenmek amacıyla hazırlanmıştır.

Kişiler ad, soyad ve e-posta bilgileriyle saklanır. Kullanıcı kişi ekleyebilir, kayıtlı kişileri listeleyebilir, bilgilerini düzenleyebilir ve kişileri silebilir. Kişi listesi ad ve soyada göre sıralanır; kayıtlar sayfalar hâlinde yüklenir.

## Ekran Görüntüleri

<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src="./screenshots/home.png" alt="Kişi listesi" width="300" />
      <br />
      <strong>Kişi Listesi</strong>
    </td>
    <td align="center" width="50%">
      <img src="./screenshots/contact-form.png" alt="Kişi ekleme ve düzenleme formu" width="300" />
      <br />
      <strong>Kişi Formu</strong>
    </td>
  </tr>
</table>

## Konu: Yerel Veritabanı İşlemleri ve Hazır Veritabanı Kullanımı

Yerel veritabanı, uygulamanın verilerini internet bağlantısı olmadan kullanıcının cihazında saklamasını sağlar. Bu projede veriler SQLite veritabanında tutulur.

Proje iki veritabanı kaynağını destekler:

- **LOCAL:** Cihazda `SQLiteOpenHelper` tarafından oluşturulan `ContactDb` veritabanı.
- **EXTERNAL:** Uygulama kaynaklarına eklenmiş hazır SQLite dosyasından başlatılan `ContactExternalDb` veritabanı.

Buradaki `EXTERNAL`, veritabanının bir sunucudan veya internetten geldiği anlamına gelmez. Hazır veritabanı `res/raw/db_contact.db` dosyasında uygulamayla birlikte dağıtılır ve ilk kullanımda cihazın uygulamaya özel veritabanı alanına kopyalanır.

`DatabaseConfig` içinde etkin kaynak varsayılan olarak `EXTERNAL` seçilmiştir:

```kotlin
object DatabaseConfig {
    var activeSource: DatabaseSource = DatabaseSource.EXTERNAL
}
```

## Hazır Veritabanının Kopyalanması

`DatabaseOpenHelper.copyExternalDatabaseIfNeeded()` metodu hazır veritabanı dosyasını uygulamanın veritabanı dizinine kopyalar. Hedef dosya zaten varsa tekrar kopyalama yapılmaz; bu sayede uygulamanın mevcut verileri başlangıç veritabanıyla üzerine yazılmaz.

```kotlin
val dbFile = context.getDatabasePath(dbName)
if (dbFile.exists()) return

context.resources.openRawResource(R.raw.db_contact).use { inputStream ->
    FileOutputStream(tempFile).use { outputStream ->
        inputStream.copyTo(outputStream)
    }
}
```

Kopyalama önce geçici dosyaya yapılır. Böylece işlem yarıda kesilirse hedef veritabanının eksik bir dosya hâlinde kalma riski azaltılır.

`LOCAL` kaynağı seçildiğinde ise hazır dosya kopyalanmaz. `SQLiteOpenHelper` yerel veritabanını oluşturur ve `onCreate()` içinde `Contact` tablosunu hazırlar.

## Veritabanı Yapısı

`Contact` tablosu kişi bilgilerini ve kayıt zamanlarını içerir:

| Sütun | Açıklama |
| --- | --- |
| `id` | Otomatik artan birincil anahtar |
| `firstName` | Kişinin adı |
| `lastName` | Kişinin soyadı |
| `email` | Kişinin e-posta adresi; benzersiz olmalıdır |
| `createdAt` | Kayıt oluşturulma zamanı |
| `updatedAt` | Son güncelleme zamanı |

Yerel veritabanı oluşturulurken `DatabaseOpenHelper.onCreate()` bu tabloyu oluşturur. `email` sütunundaki `UNIQUE` kısıtlaması aynı e-posta adresinin birden fazla kez kaydedilmesini engeller.

## Contact Modeli ve DAO

`Contact` veri sınıfı bir kişi kaydını uygulama içinde temsil eder. Veritabanı işlemleri `ContactDAO` sınıfında toplanır. DAO, veritabanını açıp işlemi çalıştırır; sorgu sonuçlarını `Contact` nesnelerine dönüştürür.

### Kişileri Listeleme ve Sayfalama

`getAll()` tüm kişileri ada ve soyada göre sıralar. Ekrandaki liste için `MainActivity`, her seferinde 20 kayıt almak üzere `getByOffset()` metodunu kullanır.

```kotlin
val sql = """SELECT * FROM Contact
    |ORDER BY firstName ASC,
    |lastName ASC
    |LIMIT ?
    |OFFSET ?""".trimMargin()

val cursor = database.rawQuery(
    sql,
    arrayOf(limit.toString(), offset.toString())
)
```

- `ORDER BY`: Kişileri ad ve soyada göre alfabetik sıralar.
- `LIMIT`: Sorgudan en fazla kaç kayıt döneceğini belirler.
- `OFFSET`: Sonuçların hangi kayıttan itibaren alınacağını belirler.

Kullanıcı listenin sonuna yaklaştığında sonraki kayıt grubu yüklenir ve RecyclerView listesine eklenir. Sorgu parametrelerinin `?` yer tutucularıyla aktarılması, değerlerin SQL metnine doğrudan eklenmesini önler.

### Kişi Ekleme — Create

Kişi bilgileri `ContentValues` içine alınır ve `insert()` ile veritabanına eklenir.

```kotlin
val values = ContentValues().apply {
    put("firstName", contact.firstName)
    put("lastName", contact.lastName)
    put("email", contact.email)
}

database.insert("Contact", null, values)
```

`id`, `createdAt` ve `updatedAt` değerleri veritabanı tarafından oluşturulur.

### Kişi Okuma — Read

`getById()` tek bir kişiyi `id` değerine göre bulur. `getAll()` ve `getByOffset()` ise kişileri listelemek için kullanılır. Sorgu sonuçlarındaki satırlar `Cursor` üzerinden okunarak `Contact` nesnelerine çevrilir.

### Kişi Güncelleme — Update

`update()` metodu, ilgili kişinin adını, soyadını ve e-posta adresini günceller. Ayrıca `updatedAt` alanı güncelleme zamanı ile yenilenir.

```kotlin
database.update(
    "Contact",
    values,
    "id = ?",
    arrayOf(contact.id.toString())
)
```

`id = ?` koşulu sayesinde yalnızca seçilen kişi güncellenir.

### Kişi Silme — Delete

`delete()` metodu, `id` değerine göre kişiyi siler. Silmeden önce kullanıcıya onay iletişim kutusu gösterilir.

### E-posta Kontrolü

Form kaydedilmeden önce ad, soyad ve e-posta alanlarının doldurulup doldurulmadığı kontrol edilir. E-posta biçimi doğrulanır ve aynı e-posta adresinin başka bir kişide bulunup bulunmadığı veritabanından sorgulanır.

Bir kişi düzenlenirken o kişinin kendi `id` değeri kontrol dışında tutulur; böylece kişi e-posta adresini değiştirmeden kaydı güncelleyebilir.

## Uygulama Akışı

1. `MainActivity`, `DatabaseConfig` içinde seçilen kaynağa göre `ContactDAO` oluşturur.
2. Varsayılan `EXTERNAL` kaynağı seçiliyse `db_contact.db` ilk kullanımda uygulamanın veritabanı alanına kopyalanır.
3. Kişi listesi ad ve soyada göre sıralanarak ilk 20 kayıt hâlinde yüklenir.
4. Kullanıcı yeni kişi ekleme butonuyla form ekranını açar.
5. Formdaki bilgiler doğrulanır ve yeni kişi veritabanına kaydedilir.
6. Listedeki bir kişiye dokunulduğunda aynı form, mevcut bilgilerle düzenleme amacıyla açılır.
7. Kayıt güncellendiğinde veya silindiğinde kişi listesi yeniden yüklenir.
8. Kullanıcı listeyi kaydırdıkça sonraki kayıt grupları yüklenir.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- SQLite
- SQLiteOpenHelper
- SQLiteDatabase
- ContentValues
- Cursor
- RecyclerView
- AndroidX Activity Result API
- AndroidX AppCompat
- ConstraintLayout

## Öğrenme Kazanımları

- Yerel SQLite veritabanı kullanımı.
- Hazır veritabanı dosyasını uygulama kaynaklarına ekleme ve cihaza kopyalama.
- `SQLiteOpenHelper` ile veritabanı ve tablo oluşturma.
- DAO sınıfında veritabanı işlemlerini düzenleme.
- CRUD işlemlerini (Create, Read, Update, Delete) uygulama.
- `ContentValues`, `Cursor` ve parametreli sorgularla çalışma.
- E-posta benzersizliğini ve form verilerini doğrulama.
- `LIMIT` ve `OFFSET` ile veritabanı sorgularını sayfalama.
- SQLite kayıtlarını RecyclerView üzerinde listeleme.

## Kaynaklar

- [Android’de SQLite ile veri saklama](https://developer.android.com/training/data-storage/sqlite)
- [`SQLiteOpenHelper` API referansı](https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper)
- [`SQLiteDatabase` API referansı](https://developer.android.com/reference/android/database/sqlite/SQLiteDatabase)
- [`ContentValues` API referansı](https://developer.android.com/reference/android/content/ContentValues)
- [`Cursor` API referansı](https://developer.android.com/reference/android/database/Cursor)
- [RecyclerView ile dinamik listeler oluşturma](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [Room ile yerel veritabanında veri saklama](https://developer.android.com/training/data-storage/room)