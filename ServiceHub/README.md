# Service Hub

Service Hub, hizmet veren kişilerin hizmet kategorileriyle birlikte listelendiği ve yeni hizmet sağlayıcıların Firebase üzerinden kaydolabildiği bir Android uygulama örneğidir.

Uygulama Firebase Authentication ile e-posta ve şifre üzerinden kullanıcı hesabı oluşturur; profil bilgilerini Firebase Realtime Database’e kaydeder. Ana ekrandaki hizmet sağlayıcı listesi sayfalar hâlinde yüklenir ve yeni kayıtlar veritabanından canlı olarak takip edilir.

## Ekran Görüntüleri

<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src="./screenshots/home.png" alt="Hizmet sağlayıcı listesi" width="300" />
      <br />
      <strong>Ana Sayfa</strong>
    </td>
    <td align="center" width="50%">
      <img src="./screenshots/sign-in.png" alt="Hizmet sağlayıcı kayıt formu" width="300" />
      <br />
      <strong>Kayıt Formu</strong>
    </td>
  </tr>
</table>

## Firebase

Firebase, mobil ve web uygulamalarına kimlik doğrulama ve veritabanı gibi hazır arka uç hizmetleri sunar. Bu projede iki Firebase ürünü kullanılır:

- **Firebase Authentication:** E-posta ve şifreyle hesap oluşturma, oturum durumunu takip etme ve oturumu kapatma.
- **Firebase Realtime Database:** Hizmet sağlayıcı profillerini ve listeleme için gerekli metaverileri bulutta saklama ve değişiklikleri gerçek zamanlı iletme.

Realtime Database verileri JSON ağacı biçiminde saklar. Uygulama `users` düğümündeki kayıtları okur; yeni profil bilgilerini kullanıcı UID’si altında yazar.

```text
users/
  <uid>/
    firstName
    lastName
    serviceCategory
    createdAt

metadata/
  latestUserCreatedAt
  latestUserId
```

`createdAt`, Firebase sunucusunun ürettiği zaman damgasıyla kaydedilir. Böylece kayıt sıralaması cihaz saatine bağlı olmaz.

### Firebase Authentication ile Hesap Oluşturma

Kayıt formunda ad, soyad, hizmet kategorisi, e-posta ve şifre bilgileri alınır. Form gönderilmeden önce boş alanlar, e-posta biçimi ve en az altı karakterlik şifre koşulu kontrol edilir.

Firebase Authentication hesabı başarıyla oluşturduktan sonra Firebase UID’si profil kaydının anahtarı olarak kullanılır. E-posta veya şifreyle ilgili hatalar form alanlarında gösterilir; kayıt sırasında işlem devam ederken form düğmesi devre dışı bırakılıp yüklenme göstergesi açılır.

Profilin veritabanına yazılması başarısız olursa Authentication’da profil verisi olmayan bir hesap bırakmamak için oluşturulan hesap silinmeye çalışılır. Hesap silme işlemi de başarısız olursa oturum kapatılır.

### Realtime Database’e Profil Yazma

Profil bilgileri ve son kayıt metaverisi `updateChildren()` ile tek çok konumlu güncellemede yazılır:

```kotlin
val updates = hashMapOf(
    "users/${firebaseUser.uid}" to userData,
    "metadata/latestUserCreatedAt" to ServerValue.TIMESTAMP,
    "metadata/latestUserId" to firebaseUser.uid
)

database.reference.updateChildren(updates)
```

Tek güncelleme kullanılması, profil ile liste yenilemesinde kullanılan metaverinin birlikte yazılmasını sağlar.

## Sonsuz Kaydırma ve Sayfalama

Ana ekrandaki hizmet sağlayıcılar `ListView` üzerinde gösterilir. Tüm kayıtları tek seferde almak yerine, her istekte 15 kayıt yüklenir. Kullanıcı listenin sonuna yaklaşınca sıradaki sayfa arka planda alınır; böylece uzun listeler daha yönetilebilir hâle gelir.

Sorgu `createdAt` alanına göre sıralanır ve `limitToLast()` ile sınırlandırılır. Sayfalar arasında ilerlemek için son yüklenen kaydın zaman damgası ve UID’si imleç olarak kullanılır. Aynı zaman damgasına sahip kayıtların sırası da UID ile belirlenebilir.

İlk sorgu, başka sayfa olup olmadığını anlamak için 15 yerine 16 kayıt ister. Fazladan kayıt varsa listeye ilk 15 kayıt eklenir ve sonraki sayfanın bulunduğu anlaşılır.

- **Sayfa boyutu:** 15 kayıt.
- **Ön yükleme eşiği:** Listenin son iki öğesine yaklaşınca sonraki sayfa çağrılır.
- **Tekrarlı kayıt kontrolü:** UID kümesi, aynı kullanıcının listeye tekrar eklenmesini engeller.
- **Yükleme koruması:** Devam eden istek varken ikinci bir sayfa isteği başlatılmaz.
- **Sayfa imleci:** Son yüklenen kaydın `createdAt` ve UID değerleri kullanılır.

Bu yaklaşım, tüm kullanıcı kayıtlarını başlangıçta belleğe almadan listeyi kademeli olarak büyütür.

## Gerçek Zamanlı Liste Güncellemeleri

İlk sayfa yüklendikten sonra uygulama, yeni kayıtları takip etmek için `ChildEventListener` ekler. Ayrıca ekranda yüklenmiş sayfa aralıkları için dinleyiciler bağlanır. Yeni bir profil eklendiğinde, mevcut profil değiştiğinde veya silindiğinde ilgili liste öğesi güncellenir.

Activity arka plana geçtiğinde gereksiz ağ ve pil kullanımını önlemek için aktif Firebase dinleyicileri kaldırılır. Activity yeniden görünür olduğunda dinleyiciler tekrar bağlanır. Uygulama beş dakikadan uzun süre arka planda kaldıysa ve kullanıcı listenin üst tarafındaysa liste yenilenir.

## Kullanıcı Deneyimi Tercihleri

- **Yükleme göstergesi:** İlk yükleme ve sonraki sayfa istekleri sırasında listenin altında ilerleme göstergesi yer alır.
- **Sayfa bazlı hata ve tekrar deneme:** Sayfa yükleme başarısız olduğunda hata durumu ve tekrar deneme düğmesi gösterilir.
- **Boş durum:** Henüz hizmet sağlayıcı yoksa boş liste yerine açıklayıcı bir mesaj ve ekleme yönlendirmesi sunulur.
- **Yeni kayıt göstergesi:** Kullanıcı listenin üst kısmında değilken yeni kayıt gelirse, yukarı dönme düğmesi gösterilir. Kullanıcı düğmeye bastığında listenin başına yumuşak kaydırma yapılır.
- **Form doğrulama:** Eksik veya geçersiz alanlar form üzerinde açıklanır; kullanıcı yazmaya başladığında ilgili hata temizlenir ve ilk hatalı alana odaklanılır.
- **Kayıt sırasında durum bildirimi:** Tekrarlı gönderimi önlemek için kayıt düğmesi işlem boyunca devre dışı kalır ve yüklenme göstergesi görünür.
- **Çıkış onayı:** Oturumu kapatmadan önce kullanıcıdan onay istenir.
- **Yaşam döngüsüne uyum:** Firebase dinleyicileri ekran görünürken etkin tutulur, ekran durduğunda kaldırılır.

Yeni kayıt göstergesi, listeye yeni bir kayıt eklendiğinde kullanıcıyı otomatik olarak bulunduğu konumdan koparmadan değişikliği fark etmesine yardımcı olur.

## Uygulama Akışı

1. Uygulama açılır ve Firebase Authentication üzerinden mevcut oturum kontrol edilir.
2. Realtime Database’den hizmet sağlayıcıların ilk sayfası istenir.
3. Kayıtlar `createdAt` alanına göre sıralanıp listede gösterilir.
4. Kullanıcı kaydırdıkça sonraki sayfalar yüklenir.
5. Kullanıcı yeni kayıt formunu açıp bilgilerini doldurur.
6. Form doğrulanır ve Firebase Authentication hesabı oluşturulur.
7. Profil ile liste metaverisi Realtime Database’e yazılır.
8. Başarılı kayıt sonrası ana ekrana dönülür ve yeni kayıt listeye eklenir.
9. Kullanıcı oturum açmış durumdaysa düğme üzerinden çıkış onayı verip oturumu kapatabilir.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- Firebase Authentication
- Firebase Realtime Database
- AndroidX AppCompat
- AndroidX Activity Result API
- Material Components
- ListView ve BaseAdapter

## Öğrenme Kazanımları

- Firebase Authentication ile e-posta ve şifre üzerinden hesap oluşturma.
- Firebase Realtime Database’den veri okuma ve veritabanına veri yazma.
- Firebase UID’sini kullanıcı profilinin anahtarı olarak kullanma.
- `ServerValue.TIMESTAMP` ile sunucu zaman damgası kaydetme.
- `updateChildren()` ile birden fazla veritabanı konumunu güncelleme.
- `ChildEventListener` ile veritabanı değişikliklerini takip etme.
- `orderByChild()`, `limitToLast()`, `startAfter()` ve `endBefore()` kullanarak sayfalama.
- Sonsuz kaydırmada yükleme, hata ve tekrar deneme durumlarını yönetme.
- Firebase dinleyicilerini Activity yaşam döngüsüne göre ekleyip kaldırma.
- Form doğrulama ve kayıt hatalarını kullanıcıya anlaşılır biçimde gösterme.

## Kaynaklar

- [Firebase Authentication: Android'de e-posta ve şifreyle kimlik doğrulama](https://firebase.google.com/docs/auth/android/password-auth)
- [Firebase Realtime Database: Android'de veri okuma ve yazma](https://firebase.google.com/docs/database/android/read-and-write)
- [Firebase Realtime Database: Listelerle çalışma ve sorgulama](https://firebase.google.com/docs/database/android/lists-of-data)
- [Firebase Realtime Database güvenlik kuralları](https://firebase.google.com/docs/database/security)