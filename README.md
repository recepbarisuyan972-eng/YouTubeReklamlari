# FIREX Emoji Klavye

OPPO Android 12+ için Türkçe Q düzenli, siyah-kırmızı neon temalı özel klavye. Üst şeritte 6 özel FIREX sticker'ı bulunur. Harf tuşları normal metin girişi yapar; sticker tuşları Android `InputConnection.commitContent` ile görsel içerik gönderir.

GitHub Actions, main dalına push yapıldığında debug APK üretir ve Actions artifact olarak saklar.

Kurulum: APK'yı kur, uygulamayı aç, önce **Klavyeyi etkinleştir**, sonra **FIREX'i seç**. Android ayarlarında klavyeyi etkinleştirme ve seçme onayı gerekir.

Sticker gönderimi, hedef uygulamanın `image/png` MIME türüyle içerik eklemeyi desteklemesine bağlıdır; her uygulama bunu desteklemeyebilir.