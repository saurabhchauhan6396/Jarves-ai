# JARVIS Android Prototype

यह Android Studio के लिए एक शुरुआती Kotlin + Jetpack Compose प्रोजेक्ट है।

## अभी क्या काम करता है
- हिंदी में टेक्स्ट चैट UI
- Android Speech Recognizer से आवाज़ इनपुट (माइक्रोफोन अनुमति के साथ)
- Android Text-to-Speech से जवाब पढ़ना
- समय और तारीख के quick actions
- Demo replies (यह अभी असली ऑनलाइन AI नहीं है)

## चलाने का तरीका
1. Android Studio में `JarvisAndroidPrototype` फ़ोल्डर खोलें।
2. Gradle sync पूरा होने दें।
3. Android फोन/एमुलेटर कनेक्ट करें और Run दबाएँ।
4. पहली बार माइक्रोफोन बटन दबाने पर अनुमति दें।

## असली AI जोड़ने से पहले
इस प्रोटोटाइप में कोई API key शामिल नहीं है। Production ऐप में API key को APK में hardcode न करें।
एक सुरक्षित backend बनाकर उससे AI provider को call करें, rate limits और authentication लगाएँ, और ऐप से केवल अपने backend को request भेजें।
Voice recognition Android की उपलब्ध speech service पर निर्भर है; कुछ डिवाइसों में भाषा पैक/इंटरनेट की ज़रूरत हो सकती है।

## Build
Android Studio में Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।
