package com.agrimarket.notification.service;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Pre-prepared multilingual notification templates across India's 22 scheduled languages + English.
 * Deterministic template lookup (no Translation AI Agent).
 */
@Component
public class NotificationTemplateRegistry {

    private static final Map<String, Map<String, String>> TEMPLATES = Map.ofEntries(
            Map.entry("ORDER_CONFIRMED", Map.ofEntries(
                    Map.entry("en", "Order #{order} confirmed! Payment of ₹{amount} verified and transport booked."),
                    Map.entry("hi", "ऑर्डर #{order} की पुष्टि हो गई है! ₹{amount} का भुगतान सत्यापित और परिवहन बुक किया गया।"),
                    Map.entry("te", "ఆర్డర్ #{order} నిర్ధారించబడింది! ₹{amount} చెల్లింపు ధృవీకరించబడింది మరియు రవాణా బుక్ చేయబడింది."),
                    Map.entry("ta", "ஆர்டர் #{order} உறுதி செய்யப்பட்டது! ₹{amount} கட்டணம் சரிபார்க்கப்பட்டு போக்குவரத்து பதிவு செய்யப்பட்டது."),
                    Map.entry("kn", "ಆರ್ಡರ್ #{order} ದೃಢೀಕರಿಸಲಾಗಿದೆ! ₹{amount} ಪಾವತಿ ಪರಿಶೀಲಿಸಲಾಗಿದೆ ಮತ್ತು ಸಾರಿಗೆ ಬುಕ್ ಮಾಡಲಾಗಿದೆ."),
                    Map.entry("ml", "ഓർഡർ #{order} സ്ഥിരീകരിച്ചു! ₹{amount} പേയ്‌മെന്റ് പരിശോധിച്ചു, ഗതാഗതം ബുക്ക് ചെയ്തു."),
                    Map.entry("mr", "ऑर्डर #{order} निश्चित झाली! ₹{amount} पेमेंट पडताळले गेले आणि वाहतूक बुक झाली."),
                    Map.entry("gu", "ઓર્ડર #{order} કન્ફર્મ થયો! ₹{amount} ની ચુકવણી ચકાસાયેલ અને પરિવહન બુક થયું."),
                    Map.entry("pa", "ਆਰਡਰ #{order} ਦੀ ਪੁਸ਼ਟੀ ਹੋ ਗਈ ਹੈ! ₹{amount} ਦਾ ਭੁਗਤਾਨ ਪ੍ਰਮਾਣਿਤ ਅਤੇ ਟਰਾਂਸਪੋਰਟ ਬੁੱਕ ਹੋ ਗਿਆ।"),
                    Map.entry("bn", "অর্ডার #{order} নিশ্চিত হয়েছে! ₹{amount} পেমেন্ট যাচাই করা হয়েছে এবং পরিবহন বুক হয়েছে।"),
                    Map.entry("or", "ଅର୍ଡର #{order} ନିଶ୍ଚିତ ହୋଇଛି! ₹{amount} ପେମେଣ୍ଟ ଯାଞ୍ଚ ହୋଇଛି ଏବଂ ପରିବହନ ବୁକ୍ ହୋଇଛି।"),
                    Map.entry("as", "অৰ্ডাৰ #{order} নিশ্চিত হৈছে! ₹{amount} পৰিশোধ সত্যাপিত আৰু পৰিবহণ বুক কৰা হৈছে।"),
                    Map.entry("ur", "آرڈر #{order} کی تصدیق ہو گئی! ₹{amount} کی ادائیگی کی تصدیق اور ٹرانسپورٹ بک ہو گیا۔"),
                    Map.entry("ne", "अर्डर #{order} पुष्टि भयो! ₹{amount} भुक्तानी प्रमाणित र ढुवानी बुक गरियो।"),
                    Map.entry("sa", "आदेशः #{order} निश्चितः! ₹{amount} धनदानं सत्यापितं परिवहनं च आरक्षितम्।"),
                    Map.entry("kok", "ऑर्डर #{order} निश्चित जाली! ₹{amount} पेमेंट पडताळून वाहतूक बुक जाली।"),
                    Map.entry("mai", "ऑर्डर #{order} कन्फर्म भेल! ₹{amount} भुगतान सत्यापित आ परिवहन बुक भेल।"),
                    Map.entry("doi", "आर्डर #{order} कन्फर्म होई गेआ! ₹{amount} भुगतान सत्यापित ते ट्रांसपोर्ट बुक होआ।"),
                    Map.entry("brx", "अर्डार #{order} थि खालामबाय! ₹{amount} रां होनायखौ नायफिनबाय।"),
                    Map.entry("mni", "ꯑꯣꯔꯗꯔ #{order} ꯀꯟꯐꯥꯔꯝ ꯇꯧꯔꯦ! ₹{amount} ꯄꯦꯃꯦꯟꯠ ꯁꯣꯏꯗꯅꯥ ꯆꯦꯛ ꯇꯧꯔꯦ꯫"),
                    Map.entry("sat", "ᱚᱨᱰᱟᱨ #{order} ᱴᱷᱤᱠ ᱮᱱᱟ! ₹{amount} ᱴᱟᱠᱟ ᱮᱢ ᱥᱟᱹᱛ ᱮᱱᱟ᱾"),
                    Map.entry("ks", "آرڈر #{order} پکٕہ گوٚو! ₹{amount} ادائیگی تصدیق تہٕ ٹرانسپورٹ بُک گوٚو۔"),
                    Map.entry("sd", "آرڊر #{order} جي تصديق ٿي وئي! ₹{amount} ادائيگي تصديق ٿي وئي.")
            )),
            Map.entry("PAYMENT_FAILED", Map.ofEntries(
                    Map.entry("en", "Payment failed for Order #{order}. Reserved stock has been released."),
                    Map.entry("hi", "ऑर्डर #{order} के लिए भुगतान विफल रहा। आरक्षित स्टॉक जारी कर दिया गया है।"),
                    Map.entry("te", "ఆర్డర్ #{order} కోసం చెల్లింపు విఫలమైంది. రిజర్వ్ చేసిన స్టాక్ విడుదల చేయబడింది."),
                    Map.entry("ta", "ஆர்டர் #{order} க்கான கட்டணம் தோல்வியடைந்தது. முன்பதிவு செய்த பங்கு விடுவிக்கப்பட்டது."),
                    Map.entry("kn", "ಆರ್ಡರ್ #{order} ಗೆ ಪಾವತಿ ವಿಫಲವಾಗಿದೆ. ಮೀಸಲಿಟ್ಟ ಸ್ಟಾಕ್ ಅನ್ನು ಬಿಡುಗಡೆ ಮಾಡಲಾಗಿದೆ."),
                    Map.entry("ml", "ഓർഡർ #{order} നായുള്ള പേയ്‌മെന്റ് പരാജയപ്പെട്ടു. മാറ്റിവെച്ച സ്റ്റോക്ക് വിട്ടുനൽകി."),
                    Map.entry("mr", "ऑर्डर #{order} साठी पेमेंट अयशस्वी झाले. राखीव साठा रिकामा करण्यात आला आहे."),
                    Map.entry("gu", "ઓર્ડર #{order} માટે ચુકવણી નિષ્ફળ ગઈ. અનામત સ્ટોક મુક્ત કરવામાં આવ્યો છે."),
                    Map.entry("pa", "ਆਰਡਰ #{order} ਲਈ ਭੁਗਤਾਨ ਅਸਫਲ ਰਿਹਾ। ਰਾਖਵਾਂ ਸਟਾਕ ਛੱਡ ਦਿੱਤਾ ਗਿਆ ਹੈ।"),
                    Map.entry("bn", "অর্ডার #{order} এর পেমেন্ট ব্যর্থ হয়েছে। সংরক্ষিত স্টক ছেড়ে দেওয়া হয়েছে।"),
                    Map.entry("or", "ଅର୍ଡର #{order} ପାଇଁ ପେମେଣ୍ଟ ବିଫଳ ହେଲା। ସଂରକ୍ଷିତ ଷ୍ଟକ୍ ମୁକ୍ତ କରାଯାଇଛି।"),
                    Map.entry("as", "অৰ্ডাৰ #{order} ৰ বাবে পৰিশোধ বিফল হৈছে। সংৰক্ষিত ষ্টক মুকলি কৰা হৈছে।"),
                    Map.entry("ur", "آرڈر #{order} کی ادائیگی ناکام ہو گئی۔ محفوظ اسٹاک جاری کر دیا گیا ہے۔"),
                    Map.entry("ne", "अर्डर #{order} को भुक्तानी असफल भयो। आरक्षित स्टक फुकुवा गरिएको छ।"),
                    Map.entry("sa", "आदेशः #{order} कृते धनदानं विफलम् अभवत्। आरक्षितः सङ्ग्रहः मुक्तः कृतः।"),
                    Map.entry("kok", "ऑर्डर #{order} खातीर पेमेंट अपेशी जालें. राखीव स्टॉक मुक्त केला."),
                    Map.entry("mai", "ऑर्डर #{order} लेल भुगतान विफल भेल। आरक्षित स्टॉक छोड़ि देल गेल अछि।"),
                    Map.entry("doi", "आर्डर #{order} आस्तै भुगतान असफल रेहा। राखीव स्टाक छड्डी दित्ता गेआ ऐ।"),
                    Map.entry("brx", "अर्डार #{order} नि थाखाय रां होनाया फेल जाबाय। राखिनाय स्टकखौ हगारनाय जाबाय।"),
                    Map.entry("mni", "ꯑꯣꯔꯗꯔ #{order} ꯒꯤ ꯄꯦꯃꯦꯟꯠ ꯐꯦꯜ ꯑꯣꯏꯔꯦ꯫ ꯊꯝꯂꯝꯕ ꯁ꯭ꯇꯣꯛ ꯊꯥꯗꯣꯛꯂꯦ꯫"),
                    Map.entry("sat", "ᱚᱨᱰᱟᱨ #{order} ᱞᱟᱹᱜᱤᱫ ᱴᱟᱠᱟ ᱮᱢ ᱵᱟᱭ ᱦᱩᱭ ᱞᱮᱱᱟ᱾ ᱫᱚᱦᱚ ᱟᱠᱟᱱ ᱥᱴᱚᱠ ᱟᱲᱟᱜ ᱮᱱᱟ᱾"),
                    Map.entry("ks", "آرڈر #{order} خٲطرٕ ادائیگی ناکام گٔیہِ۔ محفوظ سٹاک آو آزاد کرنہٕ۔"),
                    Map.entry("sd", "آرڊر #{order} لاءِ ادائيگي ناڪام ٿي وئي. محفوظ اسٽاڪ آزاد ڪيو ويو آهي.")
            )),
            Map.entry("SHIPMENT_UPDATE", Map.ofEntries(
                    Map.entry("en", "Shipment {tracking} is now {status} at {location}."),
                    Map.entry("hi", "शिपमेंट {tracking} अब {location} पर {status} स्थिति में है।"),
                    Map.entry("te", "షిప్‌మెంట్ {tracking} ప్రస్తుతం {location} వద్ద {status} స్థితిలో ఉంది."),
                    Map.entry("ta", "சரக்கு {tracking} தற்போது {location} இடத்தில் {status} நிலையில் உள்ளது."),
                    Map.entry("kn", "ಶಿಪ್‌ಮೆಂಟ್ {tracking} ಈಗ {location} ನಲ್ಲಿ {status} ಸ್ಥಿತಿಯಲ್ಲಿದೆ."),
                    Map.entry("ml", "ഷിപ്പ്‌മെന്റ് {tracking} ഇപ്പോൾ {location} എന്ന സ്ഥലത്ത് {status} നിലയിലാണ്."),
                    Map.entry("mr", "शिपमेंट {tracking} आता {location} येथे {status} स्थितीत आहे."),
                    Map.entry("gu", "શિપમેન્ટ {tracking} હવે {location} ખાતે {status} સ્થિતિમાં છે."),
                    Map.entry("pa", "ਸ਼ਿਪਮੈਂਟ {tracking} ਹੁਣ {location} ਵਿਖੇ {status} ਸਥਿਤੀ ਵਿੱਚ ਹੈ।"),
                    Map.entry("bn", "শিপমেন্ট {tracking} এখন {location} এ {status} অবস্থায় আছে।"),
                    Map.entry("or", "ଶିପମେଣ୍ଟ {tracking} ବର୍ତ୍ତମାନ {location} ଠାରେ {status} ଅବସ୍ଥାରେ ଅଛି।"),
                    Map.entry("as", "শ্বিপমেণ্ট {tracking} এতিয়া {location} ত {status} অৱস্থাত আছে।"),
                    Map.entry("ur", "شپمنٹ {tracking} اب {location} پر {status} حالت میں ہے۔"),
                    Map.entry("ne", "ढुवानी {tracking} अहिले {location} मा {status} अवस्थामा छ।"),
                    Map.entry("sa", "प्रवाहः {tracking} इदानीं {location} स्थाने {status} अवस्थायां अस्ति।"),
                    Map.entry("kok", "शिपमेंट {tracking} आतां {location} हांगा {status} स्थितींत आसा."),
                    Map.entry("mai", "शिपमेंट {tracking} आब {location} पर {status} स्थिति मे अछि।"),
                    Map.entry("doi", "शिपमेंट {tracking} हुन {location} पर {status} हालत च ऐ।"),
                    Map.entry("brx", "सिपमेन्ट {tracking} आथिखालाव {location} आव {status} थासारियाव दं।"),
                    Map.entry("mni", "ꯁꯤꯞꯃꯦꯟꯠ {tracking} ꯍꯧꯖꯤꯛ {location} ꯗꯥ {status} ꯑꯣꯏꯔꯤ꯫"),
                    Map.entry("sat", "ᱥᱤᱯᱢᱮᱱᱴ {tracking} ᱱᱤᱛᱚᱜ {location} ᱨᱮ {status} ᱚᱵᱚᱥᱛᱟ ᱨᱮ ᱢᱮᱱᱟᱜᱼᱟ᱾"),
                    Map.entry("ks", "شپمنٹ {tracking} چھُ وۄنۍ {location} منز {status} حالتس منز۔"),
                    Map.entry("sd", "شپمينٽ {tracking} هاڻي {location} تي {status} حالت ۾ آهي.")
            )),
            Map.entry("LISTING_CORRECTION", Map.ofEntries(
                    Map.entry("en", "Listing review notice for '{product}': {details}"),
                    Map.entry("hi", "उत्पाद '{product}' की समीक्षा सूचना: {details}"),
                    Map.entry("te", "ఉత్పత్తి '{product}' సమీక్ష గమనిక: {details}"),
                    Map.entry("ta", "பொருள் '{product}' மதிப்பாய்வு அறிவிப்பு: {details}"),
                    Map.entry("kn", "ಉತ್ಪನ್ನ '{product}' ಪರಿಶೀಲನಾ ಸೂಚನೆ: {details}"),
                    Map.entry("ml", "ഉൽപ്പന്നം '{product}' അവലോകന അറിയിപ്പ്: {details}"),
                    Map.entry("mr", "उत्पादन '{product}' साठी पुनरावलोकन सूचना: {details}"),
                    Map.entry("gu", "ઉત્પાદન '{product}' માટે સમીક્ષા સૂચના: {details}"),
                    Map.entry("pa", "ਉਤਪਾਦ '{product}' ਦੀ ਸਮੀਖਿਆ ਸੂਚਨਾ: {details}"),
                    Map.entry("bn", "পণ্য '{product}' এর পর্যালোচনা বিজ্ঞপ্তি: {details}"),
                    Map.entry("or", "ଉତ୍ପାଦ '{product}' ପାଇଁ ସମୀକ୍ଷା ସୂଚନା: {details}"),
                    Map.entry("as", "সামগ্ৰী '{product}' ৰ পৰ্যালোচনা জাননী: {details}"),
                    Map.entry("ur", "مصنوعات '{product}' کے جائزے کا نوٹس: {details}"),
                    Map.entry("ne", "उत्पादन '{product}' को समीक्षा सूचना: {details}"),
                    Map.entry("sa", "उत्पादः '{product}' समीक्षा सूचना: {details}"),
                    Map.entry("kok", "उत्पादन '{product}' खातीर नियाळ सुचोवणी: {details}"),
                    Map.entry("mai", "उत्पाद '{product}' के समीक्षा सूचना: {details}"),
                    Map.entry("doi", "उत्पाद '{product}' दी समीक्षा सूचना: {details}"),
                    Map.entry("brx", "दिहुनथाय '{product}' नि नायबिजिरनाय मिथिसारहोनाय: {details}"),
                    Map.entry("mni", "ꯄꯣꯠꯊꯣꯛ '{product}' ꯒꯤ ꯔꯤꯚꯤꯎ ꯅꯣꯇꯤꯁ: {details}"),
                    Map.entry("sat", "ᱡᱤᱱᱤᱥ '{product}' ᱨᱮᱱᱟᱜ ᱧᱮᱞ ᱵᱤᱰᱟᱹᱣ ᱠᱷᱚᱵᱚᱨ: {details}"),
                    Map.entry("ks", "پروڈکٹ '{product}' خٲطرٕ جائزٕ نوٹس: {details}"),
                    Map.entry("sd", "پراڊڪٽ '{product}' لاءِ جائزي جو نوٽيس: {details}")
            ))
    );

    public boolean hasTemplate(String templateKey, String languageCode) {
        return TEMPLATES.getOrDefault(templateKey, Map.of()).containsKey(languageCode);
    }

    public String render(String templateKey, String languageCode, Map<String, String> params) {
        Map<String, String> bundle = TEMPLATES.getOrDefault(templateKey, Map.of());
        String template = bundle.getOrDefault(languageCode, bundle.getOrDefault("en", templateKey));
        if (params != null) {
            for (var entry : params.entrySet()) {
                template = template.replace("{" + entry.getKey() + "}", String.valueOf(entry.getValue()));
            }
        }
        return template;
    }
}
