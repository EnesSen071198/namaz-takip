#!/bin/bash
set -x
mkdir -p shots
P=com.enessen.salahly
A=$P/app.namaztakip.ui.MainActivity
adb install -r app/build/outputs/apk/qa/app-qa.apk
adb shell pm grant $P android.permission.POST_NOTIFICATIONS
adb shell pm grant $P android.permission.ACCESS_COARSE_LOCATION
adb shell appops set $P SCHEDULE_EXACT_ALARM allow
adb shell settings put system time_12_24 24
# Emülatördeki "yanıt vermiyor" pencerelerini gizle (ekran görüntülerini kapatıyor).
adb shell settings put global hide_error_dialogs 1
adb shell svc power stayon true
adb shell settings put system screen_off_timeout 1800000
shot() { sleep "${2:-4}"; adb exec-out screencap -p > "shots/$1.png"; }
# Ekrandaki bir yazıyı bulup ortasına dokun (uiautomator dökümünden).
tap_text() {
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  adb pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
  c=$(python3 - "$1" <<'PY'
import re, sys
t = sys.argv[1]
x = open('/tmp/u.xml', encoding='utf-8').read()
for m in re.finditer(r'<node [^>]*>', x):
    n = m.group(0)
    if ('text="%s' % t) in n or ('content-desc="%s' % t) in n:
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if b:
            a = list(map(int, b.groups()))
            print((a[0] + a[2]) // 2, (a[1] + a[3]) // 2)
            break
PY
)
  echo "tap_text $1 -> $c"
  [ -n "$c" ] && adb shell input tap $c
}
# İlk açılış: konum ekranı
adb shell am start -W -n $A
shot 0-location 5
adb shell input tap 540 821
adb shell input text istanbul
sleep 2
adb shell input tap 540 1090
shot 0b-district 4
adb shell am force-stop $P
adb shell am start -W -n $A --es demo_city 539 --es demo_district 9541
sleep 15
adb shell am force-stop $P
adb shell am start -W -n $A
shot 1-home 6
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled 2
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled2 2
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled3 2
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled4 2
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled5 2
adb shell input swipe 540 1800 540 600 400
shot 2-home-scrolled6 2
for i in 1 2 3 4 5; do adb shell input swipe 540 1800 540 400 300; sleep 1; done
tap_text "Wait"
shot 2-home-bottom 2
adb logcat -c
tap_text "Devamını oku"
shot 2-home-tap-sahabe 3
adb shell am force-stop $P
adb shell am start -W -n $A
sleep 5
for i in $(seq 1 25); do adb shell input swipe 540 1800 540 400 200; done; sleep 2
tap_text "Wait"
cp /tmp/u.xml shots/home-bottom-ui.xml
adb logcat -c
tap_text "Sıradaki vakit"
shot 2-home-tap-widget 2
tap_text "Ana ekrana ekle"
shot 2-home-tap-widget2 3
adb shell input keyevent KEYCODE_BACK
sleep 1
tap_text "Günün esması"
shot 2-home-tap-widget3 2
adb logcat -d > shots/tap-log.txt
for t in TRACK QURAN RAMAZAN GUNLER EXPLORE SETTINGS; do
  adb shell am force-stop $P
  adb shell am start -W -n $A --es tab $t
  shot "3-$t" 4
done
adb shell am force-stop $P
adb shell am start -W -n $A --es tab TRACK
sleep 4
adb shell input swipe 540 1700 540 1100 400
shot 3-TRACK-cal 2
adb shell input swipe 540 1700 540 900 400
shot 3-TRACK-stats 2
adb shell input swipe 540 1700 540 900 400
shot 3-TRACK-stats2 2
adb shell input swipe 540 900 540 1700 400
adb shell input swipe 540 900 540 1700 400
adb shell input tap 540 1300
shot 3-TRACK-day 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab RAMAZAN
sleep 4
adb shell input swipe 540 1700 540 600 400
shot 3-RAMAZAN-2 2
adb shell input swipe 540 1700 540 600 400
shot 3-RAMAZAN-3 2
adb shell input swipe 540 1700 540 600 400
shot 3-RAMAZAN-4 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab SETTINGS
sleep 4
tap_text "Vakit bildirimleri ve alarm"
shot 3-SETTINGS-vakit 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab GUNLER
sleep 4
adb shell input tap 540 640
shot 3-GUNLER-detail 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section KERAHAT
sleep 4
adb shell input swipe 540 1700 540 800 400
shot 8-KERAHAT-2 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section DUVAR
sleep 5
adb shell input tap 540 900
shot 8-DUVAR-detail 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE
sleep 4
adb shell input swipe 540 1700 540 700 400
shot 3-EXPLORE-2 2
adb shell input swipe 540 1700 540 700 400
shot 3-EXPLORE-3 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section COCUK
sleep 4
adb shell input tap 800 900
shot 8-COCUK-elifcuzu 3
adb shell input tap 540 1000
shot 8-COCUK-ders 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 4
adb shell input swipe 540 1800 540 300 300
adb shell input swipe 540 1800 540 300 300
adb shell input swipe 540 1800 540 300 300
shot 3-QURAN-dualar 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab SETTINGS
sleep 4
tap_text "Bildirim çubuğu"
shot 3-SETTINGS-2 3
adb shell input keyevent KEYCODE_BACK
sleep 1
tap_text "Tema ve renkler"
shot 3-SETTINGS-3 3
for s in COCUK ZEKAT ORUC SAHABE TARIH KERAHAT RADYO DUVAR ZIKIR ESMA NAFILE DAILY MOSQUE QUIZ FIKIH DUALAR GUNLER PEYGAMBER HADIS; do
  adb shell am force-stop $P
  adb shell am start -W -n $A --es tab EXPLORE --es section $s
  shot "8-$s" 5
done
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section FIKIH
sleep 4
tap_text "Abdest nasıl alınır"
shot 8-FIKIH-detay 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section SAHABE
sleep 4
tap_text "Hz. Ömer"
shot 8-SAHABE-detay 3
adb shell input tap 270 1500
shot 9-detail 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section ZIKIR
sleep 4
for i in 1 2 3 4 5 6 7; do adb shell input tap 540 1300; done
shot 9-zikir-tapped 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 3
adb shell input tap 270 700
shot 9-sure 4
adb shell input swipe 540 1700 540 900 300
shot 9-sure-scrolled 2
adb shell am force-stop $P
adb shell am start -W -n $A
sleep 3
adb shell cmd statusbar expand-notifications
shot 4-notification 3
adb shell input swipe 540 1100 540 1700 300
shot 5-notification-expanded 2
adb shell cmd statusbar collapse
adb shell input keyevent KEYCODE_HOME
shot 6-launcher 2
adb shell cmd uimode night yes
adb shell am force-stop $P
adb shell am start -W -n $A
shot 7-home-dark 5
adb logcat -d -s AndroidRuntime:E > shots/crash.txt
ls -la shots
# --- 1.8.0 yeni ekranlar ---
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 5
shot 10-QURAN-top 1
adb shell input swipe 540 1700 540 500 400
shot 10-QURAN-favs 2
for i in 1 2 3; do adb shell input swipe 540 1700 540 400 300; sleep 1; done
shot 10-QURAN-list 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 5
tap_text "Yâsîn-i Şerîf"
shot 10-QURAN-yasin 6
adb shell input swipe 540 1700 540 600 300
shot 10-QURAN-yasin-2 2
adb shell input tap 540 1200
shot 10-QURAN-yasin-play 8
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 5
tap_text "Kur'an Öğreniyorum"
shot 10-KURS-map 3
adb shell am force-stop $P
adb shell am start -W -n $A --es tab QURAN
sleep 5
tap_text "Hatim planı"
shot 10-QURAN-plan 2
adb shell am force-stop $P
adb shell am start -W -n $A --es tab SETTINGS
sleep 4
tap_text "Yazı boyutu ve sade ekran"
shot 10-SETTINGS-yazi 3
tap_text "En büyük"
shot 10-SETTINGS-yazi-big 3
adb shell am force-stop $P
adb shell am start -W -n $A
shot 10-HOME-big 5
adb shell am force-stop $P
adb shell am start -W -n $A --es tab SETTINGS
sleep 4
tap_text "Yazı boyutu ve sade ekran"
sleep 2
tap_text "Normal"
sleep 1
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section YAKIN
shot 10-YAKIN 12
adb shell am force-stop $P
adb shell am start -W -n $A --es tab EXPLORE --es section DUVAR
sleep 5
adb shell input swipe 540 1700 540 400 300
shot 10-DUVAR-2 3
# --- Tablet görüntüleri (Play Store için) ---
adb shell wm size 1600x2560
adb shell wm density 320
sleep 3
tshot() { adb shell am force-stop $P; adb shell am start -W -n $A "$@"; }
tshot; shot T-1-home 6
tshot --es tab RAMAZAN; shot T-2-ramazan 5
tshot --es tab EXPLORE --es section COCUK; shot T-3-cocuk 5
tap_text "Elif Cüzü"; shot T-3b-elifcuzu 3
tshot --es tab SETTINGS; shot T-4-settings 5
tap_text "Tema ve renkler"; shot T-4b-tema 3
tshot --es tab EXPLORE; shot T-5-explore 5
tshot --es tab TRACK; shot T-6-track 5
tshot --es tab QURAN; shot T-7-quran 5
tshot --es tab EXPLORE --es section ZIKIR; shot T-8-zikir 5
tshot --es tab EXPLORE --es section KERAHAT; shot T-9-kerahat 5
tshot --es tab GUNLER; shot T-10-gunler 5
adb shell wm size reset
adb shell wm density reset
