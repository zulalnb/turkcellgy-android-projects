# Alarm Basics

Bu proje, Android’de `AlarmManager` kullanarak belirli bir saate alarm planlamayı ve alarm zamanı geldiğinde kullanıcıya alarm ekranı göstermeyi örnekler. Kullanıcı saat seçer, alarmı iptal edebilir ve alarm çaldığında ekrandan kapatabilir.

## Ekran Görüntüleri

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src="./screenshots/home.png" alt="Alarm Basics ana ekranı" width="220" />
      <br />
      <strong>Ana ekran</strong>
    </td>
    <td align="center" width="33%">
      <img src="./screenshots/set-alarm.png" alt="Alarm saati seçme ekranı" width="220" />
      <br />
      <strong>Saat seçimi</strong>
    </td>
    <td align="center" width="33%">
      <img src="./screenshots/ring-alarm.png" alt="Alarm çalma ekranı" width="220" />
      <br />
      <strong>Alarm çalarken</strong>
    </td>
  </tr>
</table>

## AlarmManager Nedir?

Uygulamalar bazen belirli bir zamanda veya belirli bir zaman aralığından sonra bir işlem başlatmak ister. Bu tür görevleri planlamak için Android’in sistem servislerinden `AlarmManager` kullanılabilir.

`AlarmManager`, arka planda çalışan bir uygulama servisi değildir. Alarm planını Android sistemine kaydeder. Zaman geldiğinde sistem, planlanan `PendingIntent` işlemini tetikler. Uygulamanın sürecinin bellekte olmaması, tek seferlik alarmın sistem tarafından gönderilmesine tek başına engel değildir.

AlarmManager; saat, takvim hatırlatıcısı ve kullanıcı tarafından belirlenen zamanlı olaylar gibi belirli bir zamanda gerçekleşmesi gereken işler için uygundur. Uygulama açıkken yapılacak kısa zamanlayıcılar veya düzenli arka plan işleri için her zaman doğru araç olmayabilir. [AlarmManager ile alarm planlama](https://developer.android.com/develop/background-work/services/alarms)

## Alarm Türleri

AlarmManager, alarmın hangi zaman kaynağına göre çalışacağını ve cihaz uyurken cihazı uyandırıp uyandırmayacağını belirleyen dört temel alarm türü sunar.

| Alarm türü | Zaman kaynağı | Cihaz uyurken davranışı |
| --- | --- | --- |
| `RTC` | Gerçek dünya saati (`System.currentTimeMillis()`) | Cihazı uyandırmaz; alarm cihaz uyandığında işlenebilir. |
| `RTC_WAKEUP` | Gerçek dünya saati (`System.currentTimeMillis()`) | Alarm zamanı geldiğinde cihazı uyandırır. |
| `ELAPSED_REALTIME` | Cihaz açıldığından beri geçen süre (`SystemClock.elapsedRealtime()`) | Cihazı uyandırmaz. |
| `ELAPSED_REALTIME_WAKEUP` | Cihaz açıldığından beri geçen süre (`SystemClock.elapsedRealtime()`) | Alarm zamanı geldiğinde cihazı uyandırır. |

`ELAPSED_REALTIME` türlerinde geçen süre, cihazın derin uyku durumunda olduğu süreyi de hesaba katar. Bu türler “cihaz açıldıktan sonra şu kadar süre geçince çalış” gibi senaryolara uygundur.

`RTC` türleri duvar saatini temel alır. Kullanıcının belirlediği “bugün saat 07.30’da” gibi alarmlarda bu zaman kaynağı daha uygundur. Saat veya tarih değişiklikleri, gerçek saat değerine göre planlanan alarmın zamanını etkileyebilir.

> “Cihaz uykudayken uyandırma” ile “cihaz tamamen kapalıyken çalıştırma” aynı şey değildir. Telefon tamamen kapalıyken uygulama kodu çalışamaz. Ayrıca cihaz kapatıldığında planlanmış alarmlar sistem tarafından silinir. Yeniden başlatma sonrasında alarmın tekrar kurulması isteniyorsa `BOOT_COMPLETED` akışı gerekir. [Cihaz yeniden başlatıldığında alarmı tekrar kurma](https://developer.android.com/develop/background-work/services/alarms#boot)

## Kesin ve Kesin Olmayan Alarmlar

Alarm türü, alarmın hangi saat kaynağını kullanacağını ve uyuyan cihazı uyandırıp uyandırmayacağını belirler. Alarmın tam zamanında çalışıp çalışmayacağını ise kullanılan AlarmManager metodu belirler.

Projede `AlarmManager.set()` kullanılır:

```kotlin
alarmManager.set(
    AlarmManager.RTC_WAKEUP,
    scheduledAlarm.triggerAtMillis,
    pendingIntent
)
```

`set()` alarmı belirtilen zamandan önce tetiklemez; ancak sistem alarmı pil tasarrufu ve kaynak yönetimi nedeniyle geciktirebilir. Android 12 ve üzeri sürümlerde kesin olmayan alarmlar daha da ertelenebilir. Bu nedenle projedeki alarm saati kesin çalışma garantisi vermez.

Dakikasında çalması gereken bir alarm saati gibi kullanım alanlarında `setExact()` veya uygun olduğunda `setAlarmClock()` değerlendirilebilir. Android 12 ve üzeri sürümlerde kesin alarm API’lerini kullanmak için uygulamanın kullanım amacına uygun “Alarmlar ve hatırlatıcılar” özel erişimi gerekir. Kesin alarmlar cihazın pil kullanımını etkileyebileceği için yalnızca gerçekten gerekli olduğunda tercih edilmelidir. [Kesin alarm izinleri](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)

Android 4.4 (API 19) ve üzeri sürümlerde tekrarlanan alarmlar da kesin değildir. Zamanlamanın kesin olması gereken yinelenen bir alarm için genellikle bir defalık kesin alarm kurulur ve çalıştıktan sonra sonraki alarm yeniden planlanır. [AlarmManager tekrarlanan alarmlar](https://developer.android.com/develop/background-work/services/alarms#repeating)

## Alarm Kurulumunda Kullanılan Yapılar

Alarm planlanırken genellikle şu bilgiler belirlenir:

1. **Zaman türü:** `RTC_WAKEUP` gibi alarmın hangi saat kaynağını kullanacağı.
2. **Tetiklenme zamanı:** Alarmın hangi anda çalışmasının istendiği.
3. **İşlem:** Zaman geldiğinde sistemin çalıştıracağı `PendingIntent`.

`PendingIntent`, Android sisteminin uygulama adına daha sonra çalıştırabileceği bir işlemi temsil eder. Alarm geldiğinde sistem bir Activity, Service veya BroadcastReceiver başlatabilir. Uygulama içindeki alarm olayını karşılamak için bu projede BroadcastReceiver kullanılmıştır.

`FLAG_IMMUTABLE`, PendingIntent’i alan başka bir tarafın Intent’i değiştirmesini engeller. `FLAG_UPDATE_CURRENT`, aynı PendingIntent yeniden oluşturulurken ek verilerin güncellenmesini sağlar. [PendingIntent API referansı](https://developer.android.com/reference/android/app/PendingIntent)

## BroadcastReceiver’ın Rolü

`BroadcastReceiver`, alarm tetiklendiğinde sistemin uygulamaya ilettiği olayı karşılar. Receiver içinde kısa süren işlemler yapılmalıdır. Örneğin:

- Alarm zamanı gibi verileri okumak
- Kayıtlı alarm durumunu temizlemek
- Kullanıcıya gösterilecek alarm akışını başlatmak
- Daha uzun sürecek bir işi WorkManager’a devretmek

Ağ isteği veya uzun süren bir işlem doğrudan `onReceive()` içinde yürütülmemelidir. Kullanıcıya bağlı olmayan, ertelenebilir veya yinelenen işler için WorkManager genellikle daha uygun bir seçenektir. Örneğin WorkManager periyodik işlerde en az 15 dakikalık tekrar aralığını destekler; çalıştırma anı sistem koşullarına göre esneyebilir. [Kalıcı arka plan işleri için WorkManager](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)

Bu nedenle örneğin “her yarım saatte bir kullanıcı verisini sunucuya gönder” işi için AlarmManager yerine WorkManager değerlendirilmelidir. Kullanıcının seçtiği saatte çalması gereken alarm ise farklı bir kullanım senaryosudur ve AlarmManager için uygundur.

## Projedeki Alarm Akışı

1. Kullanıcı **Alarm Kur** düğmesine dokunur.
2. `MaterialTimePicker` ile 24 saat biçiminde saat seçer.
3. `AlarmScheduler`, seçilen saati mevcut yerel tarih ve saatle birleştirir.
4. Seçilen saat geçmişse veya içinde bulunulan dakikaya gelinmişse, alarm bir sonraki güne planlanır.
5. `AlarmManager.set()` ile `RTC_WAKEUP` alarmı ve `PendingIntent` kaydedilir.
6. Alarm zamanı geldiğinde PendingIntent, `AlarmReceiver` bileşenini tetikler.
7. `AlarmReceiver`, kayıtlı alarm bilgisini temizler ve `AlarmActivity` ekranını açar.
8. `AlarmActivity`, cihazın varsayılan alarm sesini çalar; bulunamazsa bildirim sesini kullanmayı dener.
9. Kullanıcı **Alarmı Kapat** düğmesine dokununca ses durur ve ekran kapanır.

## Alarm Zamanını Hesaplama

Projede `Calendar` ile seçilen saat bugünün tarihiyle birleştirilir. Seçilen zaman şu anki zamana eşit veya daha erkense bir gün eklenir:

```kotlin
val isTomorrow = selected.timeInMillis <= now.timeInMillis

if (isTomorrow) {
    selected.add(Calendar.DAY_OF_YEAR, 1)
}
```

Böylece kullanıcı mevcut dakikayı seçerse alarm geçmiş bir zaman için planlanmaz; ertesi günün aynı saatine kurulur.

## Alarm Durumunu Saklama

`AlarmScheduler`, seçilen alarm zamanını SharedPreferences içinde saklar. Böylece uygulama yeniden açıldığında veya ana Activity tekrar ön plana geldiğinde alarmın etkin durumu ekranda gösterilebilir.

Alarm çalıştığında veya kullanıcı alarmı iptal ettiğinde saklanan zaman temizlenir. Ancak bu kayıt, cihaz yeniden başlatıldığında AlarmManager alarmını otomatik olarak tekrar kurmaz. Bu proje yeniden başlatma sonrasında alarmı kurmak için `BOOT_COMPLETED` receiver akışı içermez.

## Alarmı İptal Etme

Kullanıcı **Alarmı İptal Et** düğmesine dokunduğunda `AlarmManager.cancel()` aynı PendingIntent ile planlanmış alarmı kaldırır. PendingIntent iptal edilir ve SharedPreferences içindeki alarm zamanı temizlenir.

```kotlin
val pendingIntent = createPendingIntent(alarmTime = null)
alarmManager.cancel(pendingIntent)
pendingIntent.cancel()
clearSavedAlarm()
```

## AlarmReceiver ve AlarmActivity

### AlarmReceiver

`AlarmReceiver`, alarm zamanı geldiğinde sistem tarafından çağrılır. Alarm bilgisini saklanan durumdan temizler, alarm saatini Intent’e ekler ve `AlarmActivity` ekranını başlatır.

`BroadcastReceiver.onReceive()` kısa süren işlemler için tasarlanmıştır. Uzun süren işler bu metotta yürütülmemelidir. [BroadcastReceiver API referansı](https://developer.android.com/reference/android/content/BroadcastReceiver)

### AlarmActivity

`AlarmActivity`, alarmın çaldığı ekranı gösterir. Alarm sesini `RingtoneManager` üzerinden cihazın varsayılan alarm sesinden alır; bu ses bulunamazsa varsayılan bildirim sesini dener. Kullanıcı ekranı kapattığında veya Activity sonlandığında ses durdurulur.

## Güncel Android Notları

- Bu proje alarm ekranını `AlarmReceiver` içinden doğrudan başlatıyor. Android 10 ve üzeri sürümlerde arka plandan Activity başlatma kısıtlamaları vardır. Android’in alarm saati gibi meşru kullanım senaryoları için bazı istisnaları bulunsa da bu davranış sürüme ve başlatma koşullarına bağlıdır. Üretim uygulamalarında alarmı kullanıcıya duyurmak için bildirim; gerçekten gerekli olduğunda alarm senaryolarına uygun tam ekran bildirim akışı değerlendirilmelidir. [Arka plandan Activity başlatma kısıtlamaları](https://developer.android.com/guide/components/activities/secure-bal)
- AlarmManager alarmları cihaz tamamen kapalıyken çalışmaz ve cihaz kapatıldığında silinir. Yeniden başlatma sonrasında alarmın yeniden kurulması istenirse alarm bilgisi saklanmalı ve `BOOT_COMPLETED` sonrasında alarm tekrar planlanmalıdır.
- Projede `set()` kullanıldığı için alarm belirtilen zamanda veya hemen sonrasında çalacak şekilde garanti edilmez. Tam zamanlı alarm gerekiyorsa kesin alarm API’leri ve bunların izin/özel erişim gereksinimleri ele alınmalıdır.
- Bu örnekte alarm sesi ve ekranı doğrudan uygulama içinde açılır; Android bildirim izni veya bildirim kanalı kullanılmaz.

## Proje Yapısı

| Dosya | Açıklama |
| --- | --- |
| `MainActivity.kt` | Saat seçiciyi açar, alarm kurma ve iptal etme etkileşimlerini yönetir, alarm durumunu ekranda gösterir. |
| `AlarmScheduler.kt` | AlarmManager ile alarm kurma ve iptal etme işlemlerini yürütür; alarm zamanını SharedPreferences içinde saklar. |
| `AlarmReceiver.kt` | Alarm tetiklendiğinde çalışır ve alarm ekranını açar. |
| `AlarmActivity.kt` | Alarm çalma ekranını gösterir, sesi başlatır ve kullanıcı kapattığında durdurur. |
| `activity_main.xml` | Alarmın etkinlik durumunu ve kurma/iptal düğmelerini gösteren ana arayüzü tanımlar. |
| `activity_alarm.xml` | Alarm çalışırken gösterilen ekranı tanımlar. |
| `AndroidManifest.xml` | Activity ve BroadcastReceiver bileşenlerini tanımlar. |

## Kullanılan Teknolojiler

- Kotlin
- Android SDK `AlarmManager`
- `PendingIntent`
- `BroadcastReceiver`
- Material Components `MaterialTimePicker`
- SharedPreferences
- View Binding
- Material Components ve ConstraintLayout

## Öğrenme Kazanımları

- AlarmManager ile belirli bir zamanda işlem planlama
- RTC ve geçen zaman temelli alarm türlerini ayırt etme
- Wakeup ve non-wakeup alarm davranışlarını anlama
- Kesin ve kesin olmayan alarm farkını anlama
- PendingIntent ile daha sonra çalışacak işlemi tanımlama
- Alarm tetiklenmesini BroadcastReceiver ile karşılama
- Saat seçmek için MaterialTimePicker kullanma
- Seçilen zamanın bugün mü yarın mı olacağını belirleme
- Alarm durumunu SharedPreferences içinde saklama
- AlarmManager ile WorkManager’ın farklı kullanım alanlarını ayırt etme
- Cihaz yeniden başlatıldığında alarmı tekrar kurma gereksinimini anlama

## Kaynaklar

- [AlarmManager ile alarm planlama](https://developer.android.com/develop/background-work/services/alarms)
- [`AlarmManager` API referansı](https://developer.android.com/reference/android/app/AlarmManager)
- [`PendingIntent` API referansı](https://developer.android.com/reference/android/app/PendingIntent)
- [BroadcastReceiver API referansı](https://developer.android.com/reference/android/content/BroadcastReceiver)
- [WorkManager ile periyodik işler](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)
- [Arka plandan Activity başlatma kısıtlamaları](https://developer.android.com/guide/components/activities/secure-bal)
- [Android 14 ve kesin alarm izinleri](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- [`MaterialTimePicker` API referansı](https://developer.android.com/reference/com/google/android/material/timepicker/MaterialTimePicker)