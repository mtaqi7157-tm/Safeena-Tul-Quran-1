package com.example.data.local

import com.example.security.PasswordHasher

object DuaCategories {
    const val MORNING_AZKAR = "Morning Azkar"
    const val EVENING_AZKAR = "Evening Azkar"
    const val DAILY_DUAS = "Daily Duas"
    const val MASNOON_DUAS = "Masnoon Duas"
    const val QURANIC_DUAS = "Quranic Duas"
    const val PROTECTION_DUAS = "Protection Duas"
    const val PRAYER_DUAS = "Prayer-related Duas"
    const val GENERAL_DUAS = "General Islamic Supplications"

    val allCategories = listOf(
        MORNING_AZKAR,
        EVENING_AZKAR,
        DAILY_DUAS,
        MASNOON_DUAS,
        QURANIC_DUAS,
        PROTECTION_DUAS,
        PRAYER_DUAS,
        GENERAL_DUAS
    )
}

object InitialSeedData {
    fun defaultReciters(): List<AudioReciterEntity> = listOf(
        AudioReciterEntity(
            id = "ar.alafasy",
            nameEn = "Mishary Rashid Alafasy",
            nameUr = "مشاري راشد العفاسی",
            style = "Murattal (128 kbps)",
            ayahBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy",
            surahBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy",
            isEnabled = true
        ),
        AudioReciterEntity(
            id = "ar.husary",
            nameEn = "Mahmoud Khalil Al-Husary",
            nameUr = "محمود خلیل الحصری",
            style = "Murattal Tajweed (128 kbps)",
            ayahBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.husary",
            surahBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.husary",
            isEnabled = true
        ),
        AudioReciterEntity(
            id = "ar.abdulbasitmurattal",
            nameEn = "Abdul Basit 'Abd us-Samad",
            nameUr = "عبدالباسط عبدالصمد",
            style = "Murattal (192 kbps)",
            ayahBaseUrl = "https://cdn.islamic.network/quran/audio/192/ar.abdulbasitmurattal",
            surahBaseUrl = "https://cdn.islamic.network/quran/audio-surah/192/ar.abdulbasitmurattal",
            isEnabled = true
        ),
        AudioReciterEntity(
            id = "ar.minshawi",
            nameEn = "Muhammad Siddiq Al-Minshawi",
            nameUr = "محمد صدیق المنشاوی",
            style = "Murattal (128 kbps)",
            ayahBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.minshawi",
            surahBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi",
            isEnabled = true
        )
    )

    fun defaultDuas(): List<DuaEntity> = listOf(
        DuaEntity(
            id = 1,
            category = DuaCategories.MORNING_AZKAR,
            titleEn = "Sayyidul Istighfar (Chief Prayer for Forgiveness)",
            titleUr = "سید الاستغفار (صبح و شام کی دعا)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            urduTranslation = "اے اللہ! تو میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے مجھے پیدا کیا اور میں تیرا بندہ ہوں، میں اپنی طاقت کے مطابق تیرے عہد اور وعدے پر قائم ہوں۔ میں اپنے کیے ہوئے برے کاموں کے شر سے تیری پناہ مانگتا ہوں، مجھ پر تیری نعمتوں کا اقرار کرتا ہوں اور اپنے گناہوں کا اعتراف کرتا ہوں، پس مجھے بخش دے کیونکہ تیرے سوا کوئی گناہ بخشنے والا نہیں۔",
            englishTranslation = "O Allah, You are my Lord, there is no deity worthy of worship except You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I confess my sin, so forgive me, for verily none can forgive sins except You.",
            reference = "Sahih al-Bukhari 6306",
            audioUrl = null
        ),
        DuaEntity(
            id = 2,
            category = DuaCategories.MORNING_AZKAR,
            titleEn = "Morning Remembrance of Sovereignty",
            titleUr = "صبح کا مسنون ذکر",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            urduTranslation = "ہم نے صبح کی اور تمام بادشاہت اللہ ہی کے لیے ہے، اور تمام تعریفیں اللہ ہی کے لیے ہیں۔ اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں، اسی کی بادشاہت ہے اور اسی کے لیے تمام تعریفیں ہیں، اور وہ ہر چیز پر قادر ہے۔",
            englishTranslation = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without any partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            reference = "Sahih Muslim 2723",
            audioUrl = null
        ),
        DuaEntity(
            id = 3,
            category = DuaCategories.EVENING_AZKAR,
            titleEn = "Evening Protection & Gratitude",
            titleUr = "شام کا مسنون ذکر",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            urduTranslation = "ہم نے شام کی اور تمام بادشاہت اللہ ہی کے لیے ہے، اور تمام تعریفیں اللہ ہی کے لیے ہیں۔ اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں، اسی کی بادشاہت ہے اور اسی کے لیے تمام تعریفیں ہیں، اور وہ ہر چیز پر قادر ہے۔",
            englishTranslation = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without any partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            reference = "Sahih Muslim 2723",
            audioUrl = null
        ),
        DuaEntity(
            id = 4,
            category = DuaCategories.EVENING_AZKAR,
            titleEn = "Seeking Refuge in Allah's Perfect Words",
            titleUr = "ہر شر سے حفاظت کی شام کی دعا",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            urduTranslation = "میں اللہ کے کامل کلمات کی پناہ مانگتا ہوں ہر اس چیز کے شر سے جو اس نے پیدا کی ہے۔",
            englishTranslation = "I seek refuge in the perfect words of Allah from the evil of that which He has created.",
            reference = "Sahih Muslim 2708",
            audioUrl = null
        ),
        DuaEntity(
            id = 5,
            category = DuaCategories.DAILY_DUAS,
            titleEn = "Before Sleeping",
            titleUr = "سونے سے پہلے کی دعا",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            urduTranslation = "اے اللہ! تیرے ہی نام کے ساتھ میں مرتا ہوں (سوتا ہوں) اور زندہ ہوتا ہوں (جاگتا ہوں)۔",
            englishTranslation = "In Your name, O Allah, I die and I live.",
            reference = "Sahih al-Bukhari 6324",
            audioUrl = null
        ),
        DuaEntity(
            id = 6,
            category = DuaCategories.DAILY_DUAS,
            titleEn = "Upon Waking Up",
            titleUr = "نیند سے بیدار ہونے کی دعا",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            urduTranslation = "تمام تعریفیں اس اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندگی عطا کی اور اسی کی طرف لوٹ کر جانا ہے۔",
            englishTranslation = "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            reference = "Sahih al-Bukhari 6312",
            audioUrl = null
        ),
        DuaEntity(
            id = 7,
            category = DuaCategories.MASNOON_DUAS,
            titleEn = "Leaving the Home",
            titleUr = "گھر سے نکلتے وقت کی دعا",
            arabicText = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            urduTranslation = "اللہ کے نام سے (نکلتا ہوں)، میں نے اللہ پر بھروسہ کیا، اور نیکی کرنے کی طاقت اور برائی سے بچنے کی قوت صرف اللہ ہی کی توفیق سے ہے۔",
            englishTranslation = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            reference = "Sunan Abi Dawud 5095; Jami' at-Tirmidhi 3426",
            audioUrl = null
        ),
        DuaEntity(
            id = 8,
            category = DuaCategories.MASNOON_DUAS,
            titleEn = "Entering the Masjid",
            titleUr = "مسجد میں داخل ہونے کی دعا",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            urduTranslation = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            englishTranslation = "O Allah, open the gates of Your mercy for me.",
            reference = "Sahih Muslim 713",
            audioUrl = null
        ),
        DuaEntity(
            id = 9,
            category = DuaCategories.QURANIC_DUAS,
            titleEn = "Good in This World and the Hereafter",
            titleUr = "دنیا اور آخرت کی بھلائی کی قرآنی دعا",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            urduTranslation = "اے ہمارے رب! ہمیں دنیا میں بھی بھلائی عطا فرما اور آخرت میں بھی بھلائی عطا فرما اور ہمیں دوزخ کے عذاب سے بچا۔",
            englishTranslation = "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",
            reference = "Quran 2:201 (Al-Baqarah)",
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/208.mp3"
        ),
        DuaEntity(
            id = 10,
            category = DuaCategories.QURANIC_DUAS,
            titleEn = "Steadfastness of Heart",
            titleUr = "ہدایت پر ثابت قدمی کی دعا",
            arabicText = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            urduTranslation = "اے ہمارے رب! جب تو نے ہمیں ہدایت دے دی تو اس کے بعد ہمارے دلوں کو ٹیڑھا نہ کر اور ہمیں اپنے ہاں سے رحمت عطا فرما، بے شک تو ہی بڑا عطا فرمانے والا ہے۔",
            englishTranslation = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            reference = "Quran 3:8 (Ali 'Imran)",
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/301.mp3"
        ),
        DuaEntity(
            id = 11,
            category = DuaCategories.QURANIC_DUAS,
            titleEn = "Increase in Knowledge",
            titleUr = "علم میں اضافے کی دعا",
            arabicText = "رَّبِّ زِدْنِي عِلْمًا",
            urduTranslation = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            englishTranslation = "My Lord, increase me in knowledge.",
            reference = "Quran 20:114 (Ta-Ha)",
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2462.mp3"
        ),
        DuaEntity(
            id = 12,
            category = DuaCategories.PROTECTION_DUAS,
            titleEn = "Protection by Allah Who Suffices",
            titleUr = "ہر پریشانی اور شر سے حفاظت کی دعا",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            urduTranslation = "اس اللہ کے نام سے جس کے نام کے ساتھ زمین اور آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی اور وہ خوب سننے والا، سب کچھ جاننے والا ہے۔",
            englishTranslation = "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            reference = "Sunan Abi Dawud 5088; Jami' at-Tirmidhi 3388",
            audioUrl = null
        ),
        DuaEntity(
            id = 13,
            category = DuaCategories.PROTECTION_DUAS,
            titleEn = "Ayat al-Kursi (Verse of the Throne)",
            titleUr = "آیۃ الکرسی (حفاظت کی عظیم آیت)",
            arabicText = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌۭ وَلَا نَوْمٌۭ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍۢ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ",
            urduTranslation = "اللہ (وہ معبود برحق ہے کہ) اس کے سوا کوئی عبادت کے لائق نہیں، زندہ ہمیشہ رہنے والا، اسے نہ اونگھ آتی ہے نہ نیند، جو کچھ آسمانوں میں اور جو کچھ زمین میں ہے سب اسی کا ہے۔ کون ہے جو اس کی اجازت کے بغیر اس سے (کسی کی) سفارش کر سکے، جو کچھ لوگوں کے روبرو ہو رہا ہے اور جو کچھ ان کے پیچھے ہو چکا ہے اسے سب معلوم ہے اور وہ اس کی معلومات میں سے کسی چیز پر دسترس حاصل نہیں کر سکتے ہاں جس قدر وہ چاہتا ہے (اسی قدر معلوم کرا دیتا ہے)۔ اس کی بادشاہی (اور علم) آسمان اور زمین سب پر حاوی ہے اور اسے ان کی حفاظت کچھ بھی دشوار نہیں، وہ بڑا عالی رتبہ اور جلیل القدر ہے۔",
            englishTranslation = "Allah - there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            reference = "Quran 2:255 (Al-Baqarah) — Sahih al-Bukhari 2311",
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/262.mp3"
        ),
        DuaEntity(
            id = 14,
            category = DuaCategories.PRAYER_DUAS,
            titleEn = "Opening Supplication in Prayer (Sana)",
            titleUr = "نماز کی ابتدائی دعا (ثناء)",
            arabicText = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَى جَدُّكَ، وَلَا إِلَهَ غَيْرُكَ",
            urduTranslation = "اے اللہ! تو پاک ہے اور تیری ہی تعریف ہے، تیرا نام بابرکت ہے، تیری شان بلند ہے، اور تیرے سوا کوئی معبود نہیں۔",
            englishTranslation = "Glory be to You, O Allah, and praise be to You. Blessed is Your name and exalted is Your majesty, and there is no deity besides You.",
            reference = "Sunan Abi Dawud 775; Jami' at-Tirmidhi 243",
            audioUrl = null
        ),
        DuaEntity(
            id = 15,
            category = DuaCategories.PRAYER_DUAS,
            titleEn = "Between the Two Prostrations",
            titleUr = "دونوں سجدوں کے درمیان کی دعا",
            arabicText = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي",
            urduTranslation = "اے میرے رب مجھے بخش دے، اے میرے رب مجھے بخش دے۔",
            englishTranslation = "My Lord, forgive me. My Lord, forgive me.",
            reference = "Sunan Abi Dawud 874; Sunan Ibn Majah 897",
            audioUrl = null
        ),
        DuaEntity(
            id = 16,
            category = DuaCategories.GENERAL_DUAS,
            titleEn = "Asking for Beneficial Knowledge & Pure Provision",
            titleUr = "علم نافع، رزق حلال اور مقبول عمل کی دعا",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            urduTranslation = "اے اللہ! بے شک میں تجھ سے نفع بخش علم، پاکیزہ رزق اور مقبول عمل کا سوال کرتا ہوں۔",
            englishTranslation = "O Allah, indeed I ask You for beneficial knowledge, goodly provision, and acceptable deeds.",
            reference = "Sunan Ibn Majah 925",
            audioUrl = null
        ),
        DuaEntity(
            id = 17,
            category = DuaCategories.GENERAL_DUAS,
            titleEn = "Seeking Guidance, Piety, Chastity & Contentment",
            titleUr = "ہدایت، تقویٰ، عفت اور استغناء کی دعا",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            urduTranslation = "اے اللہ! میں تجھ سے ہدایت، تقویٰ، پاکدامنی اور بے نیازی مانگتا ہوں۔",
            englishTranslation = "O Allah, indeed I ask You for guidance, piety, chastity, and self-sufficiency.",
            reference = "Sahih Muslim 2721",
            audioUrl = null
        )
    )

    fun defaultHadiths(): List<HadithEntity> = listOf(
        HadithEntity(
            id = 1,
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            urduTranslation = "تم میں سے بہترین شخص وہ ہے جو قرآن سیکھے اور سکھائے۔",
            englishTranslation = "The best among you are those who learn the Quran and teach it.",
            reference = "Sahih al-Bukhari 5027",
            narrator = "Uthman ibn Affan (RA)"
        ),
        HadithEntity(
            id = 2,
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            urduTranslation = "تمام اعمال کا دارومدار نیتوں پر ہے، اور ہر شخص کو وہی ملتا ہے جس کی اس نے نیت کی۔",
            englishTranslation = "Actions are judged by intentions, and every person will get what they intended.",
            reference = "Sahih al-Bukhari 1; Sahih Muslim 1907",
            narrator = "Umar ibn al-Khattab (RA)"
        ),
        HadithEntity(
            id = 3,
            arabicText = "الْمَاهِرُ بِالْقُرْآنِ مَعَ السَّفَرَةِ الْكِرَامِ الْبَرَرَةِ، وَالَّذِي يَقْرَأُ الْقُرْآنَ وَيَتَتَعْتَعُ فِيهِ وَهُوَ عَلَيْهِ شَاقٌّ لَهُ أَجْرَانِ",
            urduTranslation = "قرآن کا ماہر (قاری) معزز و مکرم فرشتوں کے ساتھ ہوگا، اور جو شخص قرآن پڑھتے ہوئے اٹکتا ہے اور اسے پڑھنے میں مشقت ہوتی ہے اس کے لیے دوہرا اجر ہے۔",
            englishTranslation = "The one who is proficient in the recitation of the Quran will be with the honorable and obedient scribes (angels), and the one who recites it with difficulty, stammering over it, will have two rewards.",
            reference = "Sahih Muslim 798",
            narrator = "Aishah (RA)"
        ),
        HadithEntity(
            id = 4,
            arabicText = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            urduTranslation = "دعا ہی عین عبادت ہے۔",
            englishTranslation = "Supplication (Dua) is the essence of worship.",
            reference = "Jami' at-Tirmidhi 3372; Sunan Abi Dawud 1479",
            narrator = "An-Nu'man ibn Bashir (RA)"
        )
    )

    fun defaultCalendarEvents(): List<CalendarEventEntity> = listOf(
        CalendarEventEntity(
            id = 1,
            hijriDay = 1,
            hijriMonth = 1,
            hijriMonthName = "Muharram",
            titleEn = "Islamic New Year (1 Muharram)",
            titleUr = "یکم محرم الحرام — نیا ہجری سال",
            description = "Commencement of the Hijri lunar calendar year marking the migration (Hijrah) to Madinah."
        ),
        CalendarEventEntity(
            id = 2,
            hijriDay = 10,
            hijriMonth = 1,
            hijriMonthName = "Muharram",
            titleEn = "Day of Ashura (10 Muharram)",
            titleUr = "یومِ عاشوراء (10 محرم الحرام)",
            description = "Sacred day of remembrance, fasting, and reflection on the sacrifice of Imam Hussain (AS) at Karbala."
        ),
        CalendarEventEntity(
            id = 3,
            hijriDay = 12,
            hijriMonth = 3,
            hijriMonthName = "Rabi' al-Awwal",
            titleEn = "Milad-un-Nabi (SAW) / Unity Week",
            titleUr = "ولادتِ باسعادت حضرت محمد مصطفیٰ ﷺ",
            description = "Celebration of the birth of the Final Messenger, Prophet Muhammad (SAW), mercy to all worlds."
        ),
        CalendarEventEntity(
            id = 4,
            hijriDay = 27,
            hijriMonth = 7,
            hijriMonthName = "Rajab",
            titleEn = "Shab-e-Miraj (Isra and Mi'raj)",
            titleUr = "شبِ معراج النبی ﷺ",
            description = "Commemoration of the Night Journey and Ascension, during which the five daily prayers were gifted."
        ),
        CalendarEventEntity(
            id = 5,
            hijriDay = 15,
            hijriMonth = 8,
            hijriMonthName = "Sha'ban",
            titleEn = "Shab-e-Barat (15 Sha'ban)",
            titleUr = "شبِ برات (15 شعبان المعظم)",
            description = "Night of seeking forgiveness, prayer, and spiritual preparation for the blessed month of Ramadan."
        ),
        CalendarEventEntity(
            id = 6,
            hijriDay = 1,
            hijriMonth = 9,
            hijriMonthName = "Ramadan",
            titleEn = "Beginning of Ramadan",
            titleUr = "آغازِ ماہِ رمضان المبارک",
            description = "The blessed month in which the Noble Quran was revealed as a guidance for mankind."
        ),
        CalendarEventEntity(
            id = 7,
            hijriDay = 27,
            hijriMonth = 9,
            hijriMonthName = "Ramadan",
            titleEn = "Laylatul Qadr Observance",
            titleUr = "شبِ قدر (نزولِ قرآن)",
            description = "The Night of Decree, better than a thousand months, sought in the odd nights of the last ten days."
        ),
        CalendarEventEntity(
            id = 8,
            hijriDay = 1,
            hijriMonth = 10,
            hijriMonthName = "Shawwal",
            titleEn = "Eid al-Fitr",
            titleUr = "عید الفطر المبارک",
            description = "Festival of gratitude and charity celebrating the completion of Ramadan fasting."
        ),
        CalendarEventEntity(
            id = 9,
            hijriDay = 9,
            hijriMonth = 12,
            hijriMonthName = "Dhu al-Hijjah",
            titleEn = "Day of Arafah (9 Dhu al-Hijjah)",
            titleUr = "یومِ عرفہ (9 ذوالحجہ)",
            description = "Pinnacle day of the Hajj pilgrimage and recommended day of fasting for non-pilgrims."
        ),
        CalendarEventEntity(
            id = 10,
            hijriDay = 10,
            hijriMonth = 12,
            hijriMonthName = "Dhu al-Hijjah",
            titleEn = "Eid al-Adha",
            titleUr = "عید الاضحیٰ المبارک",
            description = "Festival of sacrifice commemorating the devotion and submission of Prophet Ibrahim (AS)."
        )
    )

    fun defaultAnnouncements(): List<AnnouncementEntity> = listOf(
        AnnouncementEntity(
            id = 1,
            title = "Welcome to Safeenat-ul-Quran",
            message = "Complete 114-Surah Uthmani Quran Majeed with authentic Urdu translation by Maulana Fateh Muhammad Jalandhry, brought to you by Idara Safeena Hussaini.",
            isPublished = true
        ),
        AnnouncementEntity(
            id = 2,
            title = "Daily Tilawat Goal",
            message = "Make a daily habit of reciting even a few Ayahs with reflection. Use Bookmarks and Continue Reading to stay consistent.",
            isPublished = true
        )
    )

    fun defaultAdminAccount(): AdminAccountEntity {
        val hashed = PasswordHasher.hashPassword("Safeena@114".toCharArray())
        return AdminAccountEntity(
            username = "admin",
            displayName = "Idara Safeena Hussaini Admin",
            role = "SUPER_ADMIN",
            passwordHash = hashed.hashBase64,
            salt = hashed.saltBase64
        )
    }
}
