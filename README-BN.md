# Event Calender M — সম্পূর্ণ Android WebView Project

## অ্যাপের তথ্য
- App name: `Event Calender M`
- Package name: `com.eventcalenderm.webviewapp`
- Application ID: `com.eventcalenderm.webviewapp`
- Minimum Android: Android 6.0 (API 23)
- Compile / Target SDK: 35
- Java: 17
- Gradle: 8.9
- Web App URL: `https://script.google.com/macros/s/AKfycbx10qxP0XUh3Yke0J2pU2mmDeHxSpeC4UbhluBQv6OJeOeeDXTZDrGEjOkrD_QzdhDq/exec`

## GitHub-এ আপলোড
1. ZIP Extract করুন।
2. GitHub-এ নতুন repository তৈরি করুন। উদাহরণ: `Event-Calender-M`।
3. Extract করা ফোল্ডারের ভেতরের সব ফাইল ও ফোল্ডার repository-র root-এ Upload করুন।
4. `.github/workflows/android-apk.yml` ফাইলটি অবশ্যই ঠিক এই path-এ থাকতে হবে।
5. Commit changes করুন।

Repository root-এ `settings.gradle`, `build.gradle`, `gradle.properties`, `app/` এবং `.github/` দেখা যাবে। ভুল করে পুরো `Event_Calender_M_Full_Project` ফোল্ডারটিকে আরেকটি outer folder হিসেবে upload করবেন না।

## APK Build
1. Repository-র Actions ট্যাব খুলুন।
2. বাম পাশ থেকে `Build Event Calender M APK` নির্বাচন করুন।
3. `Run workflow` চাপুন। `main` বা `master` branch-এ commit করলেও স্বয়ংক্রিয়ভাবে build শুরু হবে।
4. Build job সবুজ হলে workflow run খুলুন।
5. Artifacts থেকে `Event-Calender-M-APK` ডাউনলোড করুন।
6. ZIP Extract করে `app-debug.apk` Android ফোনে Install করুন।

## অন্তর্ভুক্ত ফিচার
- Google Apps Script WebView
- JavaScript ও DOM Storage
- Android System File Picker দিয়ে file upload
- DownloadManager দিয়ে file download
- Android Share Sheet দিয়ে share
- ফোন নম্বরে tap করলে Call permission; অনুমতি না দিলে Dialer fallback
- WebView-তে camera / microphone চাইলে runtime permission
- Android Back navigation
- Home ও Reload buttons
- SSL certificate error হলে নিরাপত্তার জন্য সংযোগ বাতিল

## গুরুত্বপূর্ণ সীমাবদ্ধতা ও নিরাপত্তা
- Android-এ Share Intent কোনো runtime permission নয়; Android Share Sheet ব্যবহার করা হয়েছে।
- File picker-এর জন্য সম্পূর্ণ storage permission প্রয়োজন হয় না।
- Wi-Fi/network state permission আছে। Android-এর আধুনিক সংস্করণে অ্যাপ নিজে থেকে Wi-Fi চালু/বন্ধ করতে পারে না; ব্যবহারকারীকে Settings-এ যেতে হয়।
- WebView-তে Google OAuth/Google account sign-in কিছু ক্ষেত্রে Google-এর embedded-browser policy-তে বাধাপ্রাপ্ত হতে পারে। Apps Script deployment যদি Google login চায়, তখন deployment access settings বা Chrome-এ sign-in flow যাচাই করতে হবে।
- Google Apps Script URL এবং deployment access এই প্রজেক্টে দেওয়া URL অনুযায়ী সেট করা আছে; URL চালু থাকা বা server-side app ঠিক থাকা এই Android project দিয়ে নিশ্চিত করা যায় না।
- এই workflow Debug APK তৈরি করে; Play Store release-এর জন্য signed release configuration আলাদা।
