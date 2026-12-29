package com.agrimarket.common.enums;

import lombok.Getter;

@Getter
public enum IndianLanguage {
    ASSAMESE("as", "Assamese", "অসমীয়া", false),
    BENGALI("bn", "Bengali", "বাংলা", false),
    BODO("brx", "Bodo", "बर'", false),
    DOGRI("doi", "Dogri", "डोगरी", false),
    GUJARATI("gu", "Gujarati", "ગુજરાતી", false),
    HINDI("hi", "Hindi", "हिन्दी", false),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ", false),
    KASHMIRI("ks", "Kashmiri", "کٲشُر", true),
    KONKANI("kok", "Konkani", "कोंकणी", false),
    MAITHILI("mai", "Maithili", "मैथिली", false),
    MALAYALAM("ml", "Malayalam", "മലയാളം", false),
    MANIPURI("mni", "Manipuri (Meitei)", "ꯃꯩꯇꯩꯂꯣꯟ", false),
    MARATHI("mr", "Marathi", "मराठी", false),
    NEPALI("ne", "Nepali", "नेपाली", false),
    ODIA("or", "Odia", "ଓଡ଼ିଆ", false),
    PUNJABI("pa", "Punjabi", "ਪੰਜਾਬੀ", false),
    SANSKRIT("sa", "Sanskrit", "संस्कृतम्", false),
    SANTALI("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", false),
    SINDHI("sd", "Sindhi", "سنڌي", true),
    TAMIL("ta", "Tamil", "தமிழ்", false),
    TELUGU("te", "Telugu", "తెలుగు", false),
    URDU("ur", "Urdu", "اردو", true),
    ENGLISH("en", "English", "English", false);

    private final String code;
    private final String englishName;
    private final String nativeName;
    private final boolean rtl;

    IndianLanguage(String code, String englishName, String nativeName, boolean rtl) {
        this.code = code;
        this.englishName = englishName;
        this.nativeName = nativeName;
        this.rtl = rtl;
    }

    public static IndianLanguage fromCode(String code) {
        if (code == null || code.isBlank()) {
            return ENGLISH;
        }
        for (IndianLanguage lang : values()) {
            if (lang.code.equalsIgnoreCase(code) || lang.name().equalsIgnoreCase(code)) {
                return lang;
            }
        }
        return ENGLISH;
    }
}
