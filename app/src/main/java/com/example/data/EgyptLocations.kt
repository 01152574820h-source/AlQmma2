package com.example.data

import android.content.Context
import org.json.JSONObject

/**
 * Complete directory of ALL 27 Egyptian Governorates and their major centers/districts
 * (المراكز والأقسام الإدارية) — including الواسطى in بني سويف and centers nationwide.
 *
 * Powers cascading location selection (محافظة ← مركز/قسم ← مدرسة) and automatically
 * connects every student to their Governorate, District, and School study groups.
 */
data class EgyptianGovernorate(
    val id: String,
    val nameAr: String,
    val districts: List<String>,
)

data class StudentLocation(
    val governorate: String = "",
    val district: String = "",
    val schoolName: String = "",
) {
    val isComplete: Boolean
        get() = governorate.isNotBlank() && district.isNotBlank()

    val displaySummary: String
        get() = buildList {
            if (schoolName.isNotBlank()) add(schoolName.trim())
            if (district.isNotBlank()) add("مركز $district")
            if (governorate.isNotBlank()) add(governorate)
        }.joinToString(" • ")

    fun toSchoolStorageString(): String = displaySummary
}

object EgyptLocations {
    val GOVERNORATES: List<EgyptianGovernorate> = listOf(
        EgyptianGovernorate(
            id = "cairo",
            nameAr = "القاهرة",
            districts = listOf(
                "مدينة نصر", "مصر الجديدة", "المعادي", "حلوان", "شبرا", "عين شمس",
                "المطرية", "المرج", "الزيتون", "حدائق القبة", "وسط البلد", "السيدة زينب",
                "مصر القديمة", "دار السلام", "البساتين", "التجمع الخامس", "الشروق", "بدر",
                "العاصمة الإدارية", "مدينة السلام", "النزهة", "الوايلي", "المقطم", "العباسية",
                "الخليفة", "بولاق أبو العلا", "الزاوية الحمراء", "الشرابية", "التبين", "15 مايو",
            ),
        ),
        EgyptianGovernorate(
            id = "giza",
            nameAr = "الجيزة",
            districts = listOf(
                "الدقي", "العجوزة", "المهندسين", "إمبابة", "الوراق", "بولاق الدكرور",
                "الهرم", "فيصل", "العمرانية", "الجيزة", "6 أكتوبر", "الشيخ زايد",
                "حدائق الأهرام", "البدرشين", "الحوامدية", "العياط", "الصف", "أطفيح",
                "أوسيم", "كرداسة", "منشأة القناطر", "الواحات البحرية", "أبو النمرس",
            ),
        ),
        EgyptianGovernorate(
            id = "alex",
            nameAr = "الإسكندرية",
            districts = listOf(
                "المنتزه أول", "المنتزه ثان", "شرق الإسكندرية", "وسط الإسكندرية", "غرب الإسكندرية",
                "الجمرك", "سيدي جابر", "سموحة", "العجمي", "العامرية أول", "العامرية ثان",
                "برج العرب", "مينا البصل", "كرموز", "محرم بك", "الرمل أول", "الرمل ثان",
                "الدخيلة", "باب شرقي", "اللبان",
            ),
        ),
        EgyptianGovernorate(
            id = "beni_suef",
            nameAr = "بني سويف",
            districts = listOf(
                "الواسطى", "بني سويف", "بني سويف الجديدة", "ناصر", "إهناسيا",
                "ببا", "سمسطا", "الفشن",
            ),
        ),
        EgyptianGovernorate(
            id = "qalyubia",
            nameAr = "القليوبية",
            districts = listOf(
                "بنها", "شبرا الخيمة", "قليوب", "القناطر الخيرية", "الخانكة",
                "شبين القناطر", "طوخ", "كفر شكر", "قها", "العبور", "الخصوص",
            ),
        ),
        EgyptianGovernorate(
            id = "dakahlia",
            nameAr = "الدقهلية",
            districts = listOf(
                "المنصورة", "طلخا", "ميت غمر", "السنبلاوين", "أجا", "دكرنس",
                "بلقاس", "شربين", "المنزلة", "المطرية", "الجمالية", "منية النصر",
                "نبروه", "تمي الأمديد", "بني عبيد", "ميت سلسيل", "الكردي", "جمصة",
            ),
        ),
        EgyptianGovernorate(
            id = "sharqia",
            nameAr = "الشرقية",
            districts = listOf(
                "الزقازيق", "العاشر من رمضان", "بلبيس", "منيا القمح", "فاقوس",
                "أبو حماد", "أبو كبير", "ههيا", "الحسينية", "ديرب نجم", "كفر صقر",
                "أولاد صقر", "الإبراهيمية", "مشتول السوق", "القنايات", "القرين",
                "صان الحجر", "الصالحية الجديدة",
            ),
        ),
        EgyptianGovernorate(
            id = "gharbia",
            nameAr = "الغربية",
            districts = listOf(
                "طنطا", "المحلة الكبرى", "كفر الزيات", "زفتى", "السنطة",
                "بسيون", "قطور", "سمنود",
            ),
        ),
        EgyptianGovernorate(
            id = "monufia",
            nameAr = "المنوفية",
            districts = listOf(
                "شبين الكوم", "منوف", "أشمون", "الباجور", "قويسنا",
                "بركة السبع", "تلا", "الشهداء", "السادات", "سرس الليان",
            ),
        ),
        EgyptianGovernorate(
            id = "beheira",
            nameAr = "البحيرة",
            districts = listOf(
                "دمنهور", "كفر الدوار", "إدكو", "رشيد", "أبو حمص", "أبو المطامير",
                "حوش عيسى", "الدلنجات", "كوم حمادة", "إيتاي البارود", "شبراخيت",
                "الرحمانية", "المحمودية", "وادي النطرون", "بدر", "النوبارية الجديدة",
            ),
        ),
        EgyptianGovernorate(
            id = "kafr_el_sheikh",
            nameAr = "كفر الشيخ",
            districts = listOf(
                "كفر الشيخ", "دسوق", "فوه", "مطوبس", "قلين", "سيدي سالم",
                "الحامول", "بيلا", "الرياض", "بلطيم",
            ),
        ),
        EgyptianGovernorate(
            id = "damietta",
            nameAr = "دمياط",
            districts = listOf(
                "دمياط", "دمياط الجديدة", "فارسكور", "الزرقا", "كفر سعد",
                "كفر البطيخ", "رأس البر", "عزبة البرج", "السرو", "ميت أبو غالب",
            ),
        ),
        EgyptianGovernorate(
            id = "port_said",
            nameAr = "بورسعيد",
            districts = listOf(
                "حي الشرق", "حي العرب", "حي المناخ", "حي الضواحي", "حي الزهور",
                "حي الجنوب", "حي الغرب", "بورفؤاد",
            ),
        ),
        EgyptianGovernorate(
            id = "ismailia",
            nameAr = "الإسماعيلية",
            districts = listOf(
                "الإسماعيلية", "القنطرة شرق", "القنطرة غرب", "التل الكبير",
                "أبو صوير", "القصاصين", "فايد",
            ),
        ),
        EgyptianGovernorate(
            id = "suez",
            nameAr = "السويس",
            districts = listOf(
                "السويس", "الأربعين", "فيصل", "عتاقة", "الجناين", "العين السخنة",
            ),
        ),
        EgyptianGovernorate(
            id = "faiyum",
            nameAr = "الفيوم",
            districts = listOf(
                "الفيوم", "الفيوم الجديدة", "سنورس", "طامية", "إطسا", "أبشواي", "يوسف الصديق",
            ),
        ),
        EgyptianGovernorate(
            id = "minya",
            nameAr = "المنيا",
            districts = listOf(
                "المنيا", "المنيا الجديدة", "مغاغة", "العدوة", "بني مزار",
                "مطاي", "سمالوط", "أبو قرقاص", "ملوي", "دير مواس",
            ),
        ),
        EgyptianGovernorate(
            id = "assiut",
            nameAr = "أسيوط",
            districts = listOf(
                "أسيوط", "أسيوط الجديدة", "ديروط", "القوصية", "منفلوط", "أبنوب",
                "الفتح", "أبو تيج", "الغنايم", "ساحل سليم", "البداري", "صدفا",
            ),
        ),
        EgyptianGovernorate(
            id = "sohag",
            nameAr = "سوهاج",
            districts = listOf(
                "سوهاج", "سوهاج الجديدة", "أخميم", "دار السلام", "المراغة",
                "طهطا", "طما", "جهينة", "ساقلتة", "جرجا", "المنشأة", "البلينا",
            ),
        ),
        EgyptianGovernorate(
            id = "qena",
            nameAr = "قنا",
            districts = listOf(
                "قنا", "قنا الجديدة", "أبو تشت", "فرشوط", "نجع حمادي",
                "الوقف", "دشنا", "قفط", "قوص", "نقادة",
            ),
        ),
        EgyptianGovernorate(
            id = "luxor",
            nameAr = "الأقصر",
            districts = listOf(
                "الأقصر", "طيبة الجديدة", "إسنا", "أرمنت", "القرنة", "الزينية", "الطود", "البياضية",
            ),
        ),
        EgyptianGovernorate(
            id = "aswan",
            nameAr = "أسوان",
            districts = listOf(
                "أسوان", "أسوان الجديدة", "دراو", "كوم أمبو", "نصر النوبة", "إدفو", "أبو سمبل",
            ),
        ),
        EgyptianGovernorate(
            id = "red_sea",
            nameAr = "البحر الأحمر",
            districts = listOf(
                "الغردقة", "رأس غارب", "سفاجا", "القصير", "مرسى علم", "شلاتين", "حلايب",
            ),
        ),
        EgyptianGovernorate(
            id = "new_valley",
            nameAr = "الوادي الجديد",
            districts = listOf(
                "الخارجة", "الداخلة", "الفرافرة", "باريس", "بلاط",
            ),
        ),
        EgyptianGovernorate(
            id = "matrouh",
            nameAr = "مطروح",
            districts = listOf(
                "مرسى مطروح", "الحمام", "العلمين", "الضبعة", "النجيلة",
                "سيدي براني", "السلوم", "سيوة",
            ),
        ),
        EgyptianGovernorate(
            id = "north_sinai",
            nameAr = "شمال سيناء",
            districts = listOf(
                "العريش", "الشيخ زويد", "رفح", "بئر العبد", "الحسنة", "نخل",
            ),
        ),
        EgyptianGovernorate(
            id = "south_sinai",
            nameAr = "جنوب سيناء",
            districts = listOf(
                "طور سيناء", "شرم الشيخ", "دهب", "نويبع", "طابا", "أبو رديس", "أبو زنيمة", "سانت كاترين", "رأس سدر",
            ),
        ),
    )

    fun governorateNames(): List<String> = GOVERNORATES.map { it.nameAr }

    fun districtsFor(governorateName: String): List<String> =
        GOVERNORATES.firstOrNull { it.nameAr == governorateName }?.districts.orEmpty()

    private const val PREFS_NAME = "alqimma_student_locations_v1"

    private fun keyFor(accountKey: String): String =
        "loc_${accountKey.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")}"

    fun saveLocation(context: Context, accountKey: String, location: StudentLocation) {
        val obj = JSONObject().apply {
            put("gov", location.governorate.trim())
            put("dist", location.district.trim())
            put("school", location.schoolName.trim())
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(keyFor(accountKey), obj.toString())
            .apply()
    }

    fun loadLocation(context: Context, accountKey: String): StudentLocation {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(keyFor(accountKey), null) ?: return StudentLocation()
        return runCatching {
            val obj = JSONObject(raw)
            StudentLocation(
                governorate = obj.optString("gov", ""),
                district = obj.optString("dist", ""),
                schoolName = obj.optString("school", ""),
            )
        }.getOrDefault(StudentLocation())
    }

    private fun slug(raw: String): String =
        raw.trim().lowercase()
            .replace(Regex("\\s+"), "_")
            .replace(Regex("[^\\p{L}\\p{N}_]"), "")
            .take(32)
            .ifBlank { "egypt" }

    /**
     * Automatically builds personalized study groups for the student's Governorate,
     * District/Center (e.g. الواسطى - بني سويف), and exact School.
     */
    fun buildLocalGroups(location: StudentLocation, userGrade: Grade): List<Community> {
        if (!location.isComplete) return emptyList()
        val gov = location.governorate.trim()
        val dist = location.district.trim()
        val school = location.schoolName.trim()
        val govSlug = slug(gov)
        val distSlug = slug(dist)

        return buildList {
            if (school.isNotBlank()) {
                val schoolSlug = slug(school)
                add(
                    Community(
                        id = "loc_school_${govSlug}_${distSlug}_$schoolSlug",
                        name = "جروب مدرستي: $school",
                        description = "تجمع طلاب $school — مركز $dist، محافظة $gov. شارك ملخصاتك ومواعيد امتحانات المدرسة.",
                        communityType = CommunityType.GROUP.name,
                        grade = GradeScope.ALL.name,
                        subject = "مدرستي",
                        pinnedNotice = "مجموعة تلقائية لطلاب $school ($dist - $gov). الالتزام بالاحترام والمحتوى الدراسي فقط.",
                        accessLevel = AccessLevel.FREE.name,
                        visibility = "PUBLIC",
                        memberCount = 48L,
                    )
                )
            }
            add(
                Community(
                    id = "loc_dist_${govSlug}_$distSlug",
                    name = "طلاب مركز $dist — $gov",
                    description = "مناقشات وأهم أخبار المدرسين والمراجعات في مركز $dist، محافظة $gov.",
                    communityType = CommunityType.GROUP.name,
                    grade = userGrade.name,
                    subject = "مركزي",
                    pinnedNotice = "أهلاً بكل طلاب مركز $dist! اسأل عن مدرستك أو شارك مذكرة تفيد دفعتك.",
                    accessLevel = AccessLevel.FREE.name,
                    visibility = "PUBLIC",
                    memberCount = 185L,
                )
            )
            add(
                Community(
                    id = "loc_gov_$govSlug",
                    name = "تجمّع طلاب محافظة $gov",
                    description = "الملتقى الرسمي لطلاب الثانوية العامة والبكالوريا المصرية في محافظة $gov.",
                    communityType = CommunityType.GROUP.name,
                    grade = GradeScope.ALL.name,
                    subject = "محافظتي",
                    pinnedNotice = "مرحباً بطلاب $gov! تابعوا مسابقات وتحديات المحافظة أسبوعياً.",
                    accessLevel = AccessLevel.FREE.name,
                    visibility = "PUBLIC",
                    memberCount = 640L,
                )
            )
        }
    }
}
