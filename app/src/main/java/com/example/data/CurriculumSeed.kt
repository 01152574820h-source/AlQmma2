package com.example.data

object CurriculumSeed {
    fun sampleLessons(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        // ==================== الصف الثالث الثانوي — الفيزياء (أ. محمد عبد المعبود) ====================
        "lesson_phys_ohm" to mapOf(
            "title" to "قانون أوم للدوائر المغلقة وحساب المقاومة المكافئة",
            "subject" to "الفيزياء",
            "unitName" to "الفصل الأول: التيار الكهربي",
            "teacherName" to "أ. محمد عبد المعبود",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 64L,
            "videoUrl" to "https://www.youtube.com/watch?v=l6K3A0ieuWY",
            "summary" to "شرح تطبيقي شامل لقانون أوم للدائرة المغلقة (I = VB / (R + r)) وكفاءة البطارية وفرق الجهد المفقود وأفكار امتحانات الثانوية العامة.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 1L,
            "createdByUid" to ownerUid,
        ),
        "lesson_phys_meters" to mapOf(
            "title" to "قراءة الأميتر والفولتميتر وتوصيل المقاومات",
            "subject" to "الفيزياء",
            "unitName" to "الفصل الأول: التيار الكهربي",
            "teacherName" to "أ. محمد عبد المعبود",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 58L,
            "videoUrl" to "https://www.youtube.com/watch?v=JRftoUR2vXc",
            "summary" to "تطبيقات متقدمة على قراءة الأميتر والفولتميتر عند تغيير قيمة الريوستات أو غلق وفتح المفاتيح مع مسائل النظام الحديث.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 2L,
            "createdByUid" to ownerUid,
        ),
        "lesson_phys_kirchhoff" to mapOf(
            "title" to "قانونا كيرشوف وحل الدوائر الكهربية المعقدة",
            "subject" to "الفيزياء",
            "unitName" to "الفصل الأول: التيار الكهربي",
            "teacherName" to "أ. محمد عبد المعبود",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 72L,
            "videoUrl" to "https://www.youtube.com/watch?v=O8ArI9oXpqw",
            "summary" to "طريقة مضمونة لتطبيق قانوني كيرشوف الأول والثاني وتجنب أخطاء الإشارات تماماً مع حل دوائر متعددة الحلقات.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 3L,
            "createdByUid" to ownerUid,
        ),
        "lesson_phys_kirchhoff_adv" to mapOf(
            "title" to "محاضرة كيرشوف الإضافية وأفكار المتفوقين",
            "subject" to "الفيزياء",
            "unitName" to "مسار الهندسة وعلوم الحاسب — مستوى متقدم",
            "teacherName" to "أ. محمد عبد المعبود",
            "grade" to Grade.THIRD.name,
            "track" to Track.MATH.name,
            "durationMinutes" to 54L,
            "videoUrl" to "https://www.youtube.com/watch?v=B-N5cz7Zv5c",
            "summary" to "حل أصعب مسائل كيرشوف والجهد الكهربي بين نقطتين لطلاب علمي رياضة ومسار الهندسة وعلوم الحاسب بالبكالوريا المصرية.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 4L,
            "createdByUid" to ownerUid,
        ),

        // ==================== الصف الثالث الثانوي — الكيمياء (أ. خالد صقر) ====================
        "lesson_chem_trans" to mapOf(
            "title" to "مراجعة الباب الأول: العناصر الانتقالية كاملة",
            "subject" to "الكيمياء",
            "unitName" to "الباب الأول: العناصر الانتقالية",
            "teacherName" to "أ. خالد صقر",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 85L,
            "videoUrl" to "https://www.youtube.com/watch?v=kcT8vM9_7zg",
            "summary" to "مراجعة شاملة للسلسلة الانتقالية الأولى، حالات التأكسد، المواد البارامغناطيسية والديامغناطيسية، الألوان، والحديد وأكاسيده.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 5L,
            "createdByUid" to ownerUid,
        ),
        "lesson_chem_bac_med" to mapOf(
            "title" to "الكيمياء المتقدمة — العناصر الانتقالية والسبائك (بكالوريا طب)",
            "subject" to "الكيمياء",
            "unitName" to "مسار الطب وعلوم الحياة — مستوى متقدم",
            "teacherName" to "أ. خالد صقر",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 62L,
            "videoUrl" to "https://www.youtube.com/watch?v=kcT8vM9_7zg",
            "summary" to "محتوى المستوى المتقدم للبكالوريا المصرية في الكيمياء الانتقالية والتطبيقات الطبية والصناعية.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 6L,
            "createdByUid" to ownerUid,
        ),

        // ==================== الصف الثالث الثانوي — الأحياء (د. محمد أيمن) ====================
        "lesson_bio_support" to mapOf(
            "title" to "الدعامة في النبات كاملة (فسيولوجية وتركيبية)",
            "subject" to "الأحياء",
            "unitName" to "الفصل الأول: الدعامة والحركة",
            "teacherName" to "د. محمد أيمن",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 78L,
            "videoUrl" to "https://www.youtube.com/watch?v=oI-9B_D4f24",
            "summary" to "شرح تفصيلي للدعامة الفسيولوجية المؤقتة والخاصية الأسموزية، والدعامة التركيبية الدائمة ودور السليلوز واللجنين والكيوتين والسوبرين.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 7L,
            "createdByUid" to ownerUid,
        ),
        "lesson_bac_med_bio" to mapOf(
            "title" to "أسرار الدعامة والحركة — مسار الطب وعلوم الحياة",
            "subject" to "الأحياء",
            "unitName" to "مسار الطب وعلوم الحياة — بكالوريا متقدم",
            "teacherName" to "د. محمد أيمن",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 52L,
            "videoUrl" to "https://www.youtube.com/watch?v=oI-9B_D4f24",
            "summary" to "تطبيقات طبية وحيوية على الدعامة النباتية والضغط الأسموزي لطلاب ثالثة ثانوي وثالثة بكالوريا مسار الطب وعلوم الحياة.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 8L,
            "createdByUid" to ownerUid,
        ),

        // ==================== الصف الثالث الثانوي — اللغة العربية (أ. رضا الفاروق & أ. محمد صلاح) ====================
        "lesson_ar_nahw_summary" to mapOf(
            "title" to "ملخص النحو كاملاً للثانوية العامة والبكالوريا",
            "subject" to "اللغة العربية",
            "unitName" to "مراجعة النحو الشاملة",
            "teacherName" to "أ. رضا الفاروق",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 96L,
            "videoUrl" to "https://www.youtube.com/watch?v=CQq_Rnzp0wQ",
            "summary" to "مراجعة ذهبية تجمع كل قواعد النحو، الوحدات السبع، المشتقات، المصادر، وأشهر تريكات امتحانات الوزارة.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 9L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_foundation_1" to mapOf(
            "title" to "المحاضرة التأسيسية الأولى في النحو من الصفر",
            "subject" to "اللغة العربية",
            "unitName" to "الوحدة الأولى: تأسيس النحو",
            "teacherName" to "أ. رضا الفاروق",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 65L,
            "videoUrl" to "https://www.youtube.com/watch?v=iHOoIbvnf24",
            "summary" to "بناء أساس إعرابي متين يشمل أقسام الكلمة، الجملة الاسمية والفعلية، وعلامات الإعراب الأصلية والفرعية.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 10L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_mubtada" to mapOf(
            "title" to "المبتدأ والخبر وتقديم الخبر في 18 دقيقة",
            "subject" to "اللغة العربية",
            "unitName" to "الوحدة الثالثة: النواسخ والجملة الاسمية",
            "teacherName" to "أ. رضا الفاروق",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 18L,
            "videoUrl" to "https://www.youtube.com/watch?v=Wl9sRyFEeIs",
            "summary" to "مراجعة خاطفة لأحوال المبتدأ والخبر وحالات الحذف والتقديم الواجب والجائز في أسئلة الاختيار من متعدد.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 11L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_salah_review" to mapOf(
            "title" to "مراجعة النحو كاملة — بسطتهالك",
            "subject" to "اللغة العربية",
            "unitName" to "الوحدة الثانية: المشتقات والإعراب",
            "teacherName" to "أ. محمد صلاح",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 88L,
            "videoUrl" to "https://www.youtube.com/watch?v=pQeVeMqe9uU",
            "summary" to "أسلوب مبسط ومنظم لربط جميع دروس النحو واستخراج الإجابة الصحيحة بثقة في امتحان آخر العام.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 12L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_salah_part1" to mapOf(
            "title" to "منهج النحو الجزء الأول — بسطتهالك",
            "subject" to "اللغة العربية",
            "unitName" to "الوحدة الأولى والثانية",
            "teacherName" to "أ. محمد صلاح",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 70L,
            "videoUrl" to "https://www.youtube.com/watch?v=kepWBvfN5_o",
            "summary" to "شرح تفاعلي للنطق والإملاء وهمزتي القطع والوصل والأبنية والمشتقات العاملة بأمثلة امتحانات.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 13L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_comprehensive" to mapOf(
            "title" to "المحاضرة التأسيسية الشاملة في النحو",
            "subject" to "اللغة العربية",
            "unitName" to "أساسيات الإعراب",
            "teacherName" to "أ. رضا الفاروق",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 75L,
            "videoUrl" to "https://www.youtube.com/watch?v=SBGNh58o58g",
            "summary" to "مدخل قوي جداً لطلاب ثانية ثانوي وثانية بكالوريا لضبط الإعراب قبل الدخول على المنهج الجديد.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 14L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_first_zero" to mapOf(
            "title" to "دورة تأسيس النحو من الصفر — أولى ثانوي وبكالوريا",
            "subject" to "اللغة العربية",
            "unitName" to "السنة التأسيسية — النحو",
            "teacherName" to "أ. محمد صلاح",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 60L,
            "videoUrl" to "https://www.youtube.com/watch?v=MAZVKjydHhs",
            "summary" to "تأسيس كامل في النحو يناسب طلاب الصف الأول الثانوي وأولى بكالوريا لبدء السنة بثقة وتفوق.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 15L,
            "createdByUid" to ownerUid,
        ),
        "lesson_ar_first_found" to mapOf(
            "title" to "المحاضرة التأسيسية نحو — خطوة بخطوة",
            "subject" to "اللغة العربية",
            "unitName" to "تأسيس اللغة العربية",
            "teacherName" to "أ. محمد صلاح",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 48L,
            "videoUrl" to "https://www.youtube.com/watch?v=nNh_Jq7mPbM",
            "summary" to "شرح تطبيقي لقواعد الإعراب الأساسية وكيفية التعامل مع أسئلة الفهم بالنظام الحديث.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 16L,
            "createdByUid" to ownerUid,
        ),

        // ==================== اللغة الإنجليزية (انجلشاوي محمود رضوان & مستر محمد الديب) ====================
        "lesson_eng_grammar3" to mapOf(
            "title" to "شرح وحل جرامر الترم الأول كامل — تالتة ثانوي",
            "subject" to "اللغة الإنجليزية",
            "unitName" to "Term 1 Grammar Mastery",
            "teacherName" to "أ. محمود رضوان (انجلشاوي)",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 92L,
            "videoUrl" to "https://www.youtube.com/watch?v=YjZbYEYWvxc",
            "summary" to "تغطية كاملة لقواعد الأزمنة والمبني للمجهول والروابط الزمنية مع حل عشرات الجمل بأفكار الامتحانات.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 17L,
            "createdByUid" to ownerUid,
        ),
        "lesson_eng_unit1" to mapOf(
            "title" to "مراجعة Unit 1 كاملة (كلمات + جرامر + تريكات)",
            "subject" to "اللغة الإنجليزية",
            "unitName" to "Unit 1: Read All About It",
            "teacherName" to "أ. محمود رضوان (انجلشاوي)",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 55L,
            "videoUrl" to "https://www.youtube.com/watch?v=Rf2J38GSLaI",
            "summary" to "مراجعة شاملة لمفردات الوحدة الأولى، Past Simple / Past Continuous / Present Perfect وأهم الفروق.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 18L,
            "createdByUid" to ownerUid,
        ),
        "lesson_eng_unit1_rev" to mapOf(
            "title" to "Unit 1 Final Review & Exam Tricks",
            "subject" to "اللغة الإنجليزية",
            "unitName" to "Unit 1 Review",
            "teacherName" to "أ. محمود رضوان (انجلشاوي)",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 48L,
            "videoUrl" to "https://www.youtube.com/watch?v=Cc4_XNLOcUE",
            "summary" to "تلخيص وتدريبات متدرجة على كلمات وقواعد الوحدة الأولى لطلاب ثانية ثانوي وثانية بكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 19L,
            "createdByUid" to ownerUid,
        ),
        "lesson_eng_first" to mapOf(
            "title" to "تأسيس الجرامر وحل أسئلة الاختيار — مستر محمد الديب",
            "subject" to "اللغة الإنجليزية",
            "unitName" to "Unit 1: Getting Away",
            "teacherName" to "أ. محمد الديب",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 42L,
            "videoUrl" to "https://www.youtube.com/@Mr.MohamedEldeeb",
            "summary" to "أساسيات القواعد والترجمة والقطعة لطلاب الصف الأول الثانوي وأولى بكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 20L,
            "createdByUid" to ownerUid,
        ),

        // ==================== الصف الثاني الثانوي وبكالوريا — الكيمياء (خالد صقر & محمد عبد الجواد) ====================
        "lesson_chem_2nd_atom_dev" to mapOf(
            "title" to "تطور مفهوم بنية الذرة (دالتون - طومسون - رذرفورد)",
            "subject" to "الكيمياء",
            "unitName" to "الباب الأول: بنية الذرة",
            "teacherName" to "أ. خالد صقر",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 58L,
            "videoUrl" to "https://www.youtube.com/watch?v=VuVNcydU3Ns",
            "summary" to "شرح شيق ومفصل لتجربة أشعة المهبط وتجربة رذرفورد وتطور النظريات الذرية لطلاب ثانية ثانوي وبكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 21L,
            "createdByUid" to ownerUid,
        ),
        "lesson_chem_2nd_atom_full" to mapOf(
            "title" to "الباب الأول بنية الذرة كامل — ثانية ثانوي وبكالوريا",
            "subject" to "الكيمياء",
            "unitName" to "الباب الأول: بنية الذرة",
            "teacherName" to "أ. خالد صقر",
            "grade" to Grade.SECOND.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 90L,
            "videoUrl" to "https://www.youtube.com/watch?v=jsnl7EpAcj4",
            "summary" to "شرح ومراجعة شاملة لنموذج بور، أعداد الكم الأربعة، ومبادئ التوزيع الإلكتروني.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 22L,
            "createdByUid" to ownerUid,
        ),
        "lesson_chem_2nd_gawad" to mapOf(
            "title" to "بنية الذرة وأسرار الامتحانات — أ. محمد عبد الجواد",
            "subject" to "الكيمياء",
            "unitName" to "مسار الهندسة والطب — كيمياء",
            "teacherName" to "أ. محمد عبد الجواد",
            "grade" to Grade.SECOND.name,
            "track" to Track.MATH.name,
            "durationMinutes" to 64L,
            "videoUrl" to "https://www.youtube.com/watch?v=dtoYCuAs4rk",
            "summary" to "طريقة مبسطة لفهم مستويات الطاقة وأعداد الكم مع تدريبات عليا لطلاب ثانية ثانوي وثانية بكالوريا.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 23L,
            "createdByUid" to ownerUid,
        ),
        "lesson_chem_2nd_summary" to mapOf(
            "title" to "ملخص وتطبيقات بنية الذرة في النظام الحديث",
            "subject" to "الكيمياء",
            "unitName" to "تطبيقات الباب الأول",
            "teacherName" to "أ. خالد صقر",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 44L,
            "videoUrl" to "https://www.youtube.com/watch?v=pyAyPL_YNWA",
            "summary" to "حل أسئلة مستويات عليا على الطيف الخطي لذرة الهيدروجين والانتقال بين مستويات الطاقة.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 24L,
            "createdByUid" to ownerUid,
        ),

        // ==================== التاريخ (أدبي + بكالوريا) ====================
        "lesson_history_fr" to mapOf(
            "title" to "الحملة الفرنسية والمجتمع المصري — تحليل نواتج التعلم",
            "subject" to "التاريخ",
            "unitName" to "الفصل الأول: الحملة الفرنسية",
            "teacherName" to "أ. محمد سعد",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 62L,
            "videoUrl" to "https://www.youtube.com/watch?v=sSjvhX85nQs",
            "summary" to "تحليل دقيق لأحوال المجتمع المصري قبل قدوم الحملة الفرنسية وأسباب الصراع الأوروبي على مصر.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 25L,
            "createdByUid" to ownerUid,
        ),
        "lesson_history_ch1_b" to mapOf(
            "title" to "الفصل الأول تاريخ كامل — أ. محمد أبو بكر",
            "subject" to "التاريخ",
            "unitName" to "الفصل الأول: الحملة الفرنسية",
            "teacherName" to "أ. محمد أبو بكر",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 56L,
            "videoUrl" to "https://www.youtube.com/watch?v=YhN81qp3Ekc",
            "summary" to "شرح شيق يربط الأحداث التاريخية بالخرائط وأسئلة الفهم الاستنتاجي لطلاب ثانية ثانوي وبكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 26L,
            "createdByUid" to ownerUid,
        ),
        "lesson_history_rev1" to mapOf(
            "title" to "مراجعة الفصل الأول تاريخ وأهم التركات",
            "subject" to "التاريخ",
            "unitName" to "مراجعة التاريخ المصري",
            "teacherName" to "أ. أشرف جابر",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 49L,
            "videoUrl" to "https://www.youtube.com/watch?v=1XHo2cYcObc",
            "summary" to "مراجعة مركزة على قراءة النصوص التاريخية واستخراج الإجابات الصحيحة لطلاب أولى ثانوي وبكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 27L,
            "createdByUid" to ownerUid,
        ),

        // ==================== الجغرافيا السياسية (أدبي + بكالوريا الآداب والفنون) ====================
        "lesson_geo_state" to mapOf(
            "title" to "درس الدولة كامل — الجغرافيا السياسية",
            "subject" to "الجغرافيا",
            "unitName" to "مسار الآداب والفنون — جغرافيا متقدم",
            "teacherName" to "أ. محمد ناصر",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 68L,
            "videoUrl" to "https://www.youtube.com/watch?v=mIINvDEu5Gk",
            "summary" to "مفهوم الدولة والأمة، الدولة الوحدوية والفيدرالية والكونفيدرالية، والعواصم وقلب الدولة مع تطبيقات الخرائط.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 28L,
            "createdByUid" to ownerUid,
        ),
        "lesson_geo_state_p2" to mapOf(
            "title" to "الدولة: تعريفها وأنواعها (الجزء الثاني)",
            "subject" to "الجغرافيا",
            "unitName" to "الوحدة الأولى: الدولة",
            "teacherName" to "أ. إسلام الصعيدي",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 52L,
            "videoUrl" to "https://www.youtube.com/watch?v=JMHB7Y08ZJU",
            "summary" to "مقارنات واضحة بين أنظمة الحكم وأمثلة الدول على خريطة العالم السياسية.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 29L,
            "createdByUid" to ownerUid,
        ),
        "lesson_geo_intro" to mapOf(
            "title" to "تأسيس الجغرافيا السياسية: الدولة وأنواعها",
            "subject" to "الجغرافيا",
            "unitName" to "الوحدة الأولى — آداب وفنون",
            "teacherName" to "أ. محمد فتحي",
            "grade" to Grade.SECOND.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 46L,
            "videoUrl" to "https://www.youtube.com/watch?v=kzgKC02ycPY",
            "summary" to "شرح تفاعلي لأنواع الدول وتصنيفاتها لمسار الآداب والفنون والأدبي.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 30L,
            "createdByUid" to ownerUid,
        ),

        // ==================== العلوم المتكاملة (أولى ثانوي + أولى بكالوريا — د. أحمد الجوهري) ====================
        "lesson_intsci_review" to mapOf(
            "title" to "مراجعة الغلاف المائي كامل — العلوم المتكاملة",
            "subject" to "علوم متكاملة",
            "unitName" to "الفصل الأول: النظام البيئي المائي",
            "teacherName" to "د. أحمد الجوهري",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 74L,
            "videoUrl" to "https://www.youtube.com/watch?v=B9zDWv2c7bs",
            "summary" to "مراجعة متكاملة تربط الفيزياء والكيمياء والأحياء في دراسة الغلاف المائي ودورة الماء والخواص الكيميائية للماء.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 31L,
            "createdByUid" to ownerUid,
        ),
        "lesson_intsci_lec1" to mapOf(
            "title" to "المحاضرة الأولى: الغلاف المائي ودورة الماء في الطبيعة",
            "subject" to "علوم متكاملة",
            "unitName" to "الفصل الأول: النظام البيئي المائي",
            "teacherName" to "د. أحمد الجوهري",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 58L,
            "videoUrl" to "https://www.youtube.com/watch?v=Zih5RUdgY2o",
            "summary" to "شرح تأسيسي ممتع للنظام البيئي المائي والروابط الهيدروجينية وأهمية الماء للكائنات الحية.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 32L,
            "createdByUid" to ownerUid,
        ),
        "lesson_intsci_workshop" to mapOf(
            "title" to "ورشة حل وتطبيقات الجزء الأول — الغلاف المائي",
            "subject" to "علوم متكاملة",
            "unitName" to "ورش الحل — أولى بكالوريا وثانوي",
            "teacherName" to "د. أحمد الجوهري",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 51L,
            "videoUrl" to "https://www.youtube.com/watch?v=pfBmyIvxWoI",
            "summary" to "حل أسئلة النظام الحديث والتدريب على ربط المفاهيم العلمية المتكاملة.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 33L,
            "createdByUid" to ownerUid,
        ),

        // ==================== علم النفس (ثانية ثانوي + مسار الآداب والفنون) ====================
        "lesson_psych_2nd" to mapOf(
            "title" to "نشأة علم النفس وتطوره ومدارسه — أ. طه رمضان",
            "subject" to "علم النفس",
            "unitName" to "مسار الآداب والفنون — اختياري",
            "teacherName" to "أ. طه رمضان",
            "grade" to Grade.SECOND.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 47L,
            "videoUrl" to "https://www.youtube.com/watch?v=QRB6KFVDBks",
            "summary" to "مدارس علم النفس (البنائية، السلوكية، الجشطالت، التحليل النفسي) بأمثلة حياتية ممتعة لطلاب ثانية ثانوي وبكالوريا.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 34L,
            "createdByUid" to ownerUid,
        ),

        // ==================== البرمجة والذكاء الاصطناعي (بكالوريا الهندسة وعلوم الحاسب + أولى بكالوريا) ====================
        "lesson_bac_ai_1st" to mapOf(
            "title" to "أساسيات البرمجة ببايثون — Syntax وأول تطبيق",
            "subject" to "البرمجة والذكاء الاصطناعي",
            "unitName" to "أولى بكالوريا — علوم الحاسب",
            "teacherName" to "م. أسامة الزيرو",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 35L,
            "videoUrl" to "https://www.youtube.com/watch?v=4YolrVX6f1Q",
            "summary" to "مدخل عملي ممتع للغة بايثون وقواعد كتابة الكود لطلاب أولى بكالوريا (خارج المجموع التأسيسي).",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 35L,
            "createdByUid" to ownerUid,
        ),
        "lesson_bac_ai_2nd" to mapOf(
            "title" to "البرمجة والذكاء الاصطناعي — ثانية بكالوريا (هندسة وحاسب)",
            "subject" to "البرمجة والذكاء الاصطناعي",
            "unitName" to "مسار الهندسة وعلوم الحاسب — اختياري",
            "teacherName" to "م. أسامة الزيرو",
            "grade" to Grade.SECOND.name,
            "track" to Track.MATH.name,
            "durationMinutes" to 38L,
            "videoUrl" to "https://www.youtube.com/watch?v=4YolrVX6f1Q",
            "summary" to "التفكير المنطقي، بناء المتغيرات، والخوارزميات الأساسية لطلاب مسار الهندسة وعلوم الحاسب بالبكالوريا المصرية.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 36L,
            "createdByUid" to ownerUid,
        ),

        // ==================== مسار الأعمال (بكالوريا) ====================
        "lesson_bac_business_2nd" to mapOf(
            "title" to "مقدمة المحاسبة وإدارة الأعمال — ثانية بكالوريا (الأعمال)",
            "subject" to "المحاسبة",
            "unitName" to "مسار الأعمال — اختياري",
            "teacherName" to "أ. كريم حسن",
            "grade" to Grade.SECOND.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 42L,
            "videoUrl" to "https://www.youtube.com/watch?v=4YolrVX6f1Q",
            "summary" to "مبادئ القيد المزدوج، قائمة الدخل، وتنظيم المشروعات لطلاب ثانية بكالوريا مسار الأعمال.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 37L,
            "createdByUid" to ownerUid,
        ),
        "lesson_bac_econ_3rd" to mapOf(
            "title" to "العرض والطلب واقتصاديات السوق — ثالثة بكالوريا (الأعمال)",
            "subject" to "الاقتصاد",
            "unitName" to "مسار الأعمال — مستوى متقدم",
            "teacherName" to "أ. كريم حسن",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 46L,
            "videoUrl" to "https://www.youtube.com/watch?v=mIINvDEu5Gk",
            "summary" to "تحليل مرونة الطلب والعرض وتوازن الأسواق ودور السياسات المالية لطلاب مسار الأعمال بالبكالوريا المصرية.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "orderIndex" to 38L,
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleExams(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "exam_phys_ch1" to mapOf(
            "title" to "اختبار سريع: التيار الكهربي وقانون أوم",
            "subject" to "الفيزياء",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 12L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 4L,
            "questions" to listOf(
                mapOf(
                    "text" to "عند زيادة طول سلك موصل إلى الضعف ونقصان نصف قطره إلى النصف، فإن مقاومته:",
                    "options" to listOf("تزداد 8 مرات", "تزداد 4 مرات", "تقل إلى النصف", "تبقى ثابتة"),
                    "correctIndex" to 0L,
                    "explanation" to "R = ρL/A، مضاعفة الطول (×2) ونقص نصف القطر للنصف يقلل المساحة للربع (×1/4)، فالمقاومة تصبح 2 ÷ (1/4) = 8 أمثال."
                ),
                mapOf(
                    "text" to "تكون قراءة الفولتميتر المتصل بين طرفي بطارية مساوية للقوة الدافعة الكهربية VB عندما:",
                    "options" to listOf("تكون الدائرة مغلقة وتيار كبير", "تكون الدائرة مفتوحة (I = 0)", "تكون المقاومة الخارجية صغيرة جداً", "يُضاف أميتر على التوازي"),
                    "correctIndex" to 1L,
                    "explanation" to "V = VB - Ir، فعندما تكون الدائرة مفتوحة فإن I = 0 وبالتالي V = VB."
                ),
                mapOf(
                    "text" to "وحدة قياس التوصيلية الكهربية σ في النظام الدولي هي:",
                    "options" to listOf("أوم . متر", "أوم⁻¹ . متر⁻¹", "فولت . أمبير", "كولوم / ثانية"),
                    "correctIndex" to 1L,
                    "explanation" to "التوصيلية الكهربية مقلوب المقاومة النوعية، ووحدتها Ω⁻¹·m⁻¹ أو سيمنز/متر."
                ),
                mapOf(
                    "text" to "ثلاث مقاومات متساوية قيمة كل منها 6Ω وصلت على التوازي، فتكون المقاومة المكافئة:",
                    "options" to listOf("18 Ω", "6 Ω", "2 Ω", "3 Ω"),
                    "correctIndex" to 2L,
                    "explanation" to "في التوازي للمقاومات المتساوية: R_eq = R / n = 6 / 3 = 2 Ω."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_chem_ch1" to mapOf(
            "title" to "اختبار العناصر الانتقالية (نظام حديث)",
            "subject" to "الكيمياء",
            "grade" to Grade.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 15L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "أي من الأيونات التالية يعتبر غير ملون وديامغناطيسي في محاليله المائية؟",
                    "options" to listOf("Fe²⁺", "Ti⁴⁺", "Cr³⁺", "Cu²⁺"),
                    "correctIndex" to 1L,
                    "explanation" to "أيون Ti⁴⁺ فارغ من الإلكترونات في المستوى الفرعي 3d (3d⁰)، لذلك فهو ديامغناطيسي وغير ملون."
                ),
                mapOf(
                    "text" to "أعلى حالة تأكسد لعناصر السلسلة الانتقالية الأولى توجد في عنصر:",
                    "options" to listOf("الكروم Cr", "المنجنيز Mn", "الحديد Fe", "الفاناديوم V"),
                    "correctIndex" to 1L,
                    "explanation" to "المنجنيز يصل إلى حالة تأكسد +7 بفقد إلكتروني 4s و5 إلكترونات من 3d."
                ),
                mapOf(
                    "text" to "يُستخدم عنصر الكوبالت-60 المشع بشكل رئيسي في:",
                    "options" to listOf("حفظ الأغذية والكشف عن الأورام", "طلاء السيارات", "صناعة الكابلات", "جلفنة الحديد"),
                    "correctIndex" to 0L,
                    "explanation" to "يُصدر الكوبالت-60 أشعة جاما التي تمتاز بقدرة عالية على النفاذ فتُستخدم في حفظ الأغذية وتشخيص وعلاج الأورام."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_ar_nahw" to mapOf(
            "title" to "تقييم النحو: المشتقات العاملة",
            "subject" to "اللغة العربية",
            "grade" to Grade.THIRD.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 10L,
            "passPercent" to 65L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "في جملة: (أفاهمٌ أخوك الدرسَ؟)، يُعرب (الدرسَ):",
                    "options" to listOf("فاعلاً مرفوعاً", "مفعولاً به منصوباً", "مضافاً إليه مجروراً", "خبراً مرفوعاً"),
                    "correctIndex" to 1L,
                    "explanation" to "اسم الفاعل (فاهم) اعتمد على استفهام فهو عامل، وأخوك فاعل سد مسد الخبر، والدرس مفعول به منصوب."
                ),
                mapOf(
                    "text" to "أي من الصيغ التالية على وزن (فَعُول)؟",
                    "options" to listOf("غفّار", "شكور", "حذِر", "عليم"),
                    "correctIndex" to 1L,
                    "explanation" to "شكور على وزن فَعُول، وهي من أوزان صيغ المبالغة القياسية."
                ),
                mapOf(
                    "text" to "اسم المفعول من الفعل الثلاثي المعتل الأجوف (قال) هو:",
                    "options" to listOf("مقول", "مُقال", "قائل", "مقيل"),
                    "correctIndex" to 0L,
                    "explanation" to "المضارع (يقول) ونبدل حرف المضارعة ميماً مفتوحة فتصبح (مَقول)."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_intsci_1st" to mapOf(
            "title" to "اختبار العلوم المتكاملة: الغلاف المائي",
            "subject" to "علوم متكاملة",
            "grade" to Grade.FIRST.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 10L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "أي نوع من الروابط يُكسب الماء خصائصه الفيزيائية الفريدة مثل ارتفاع درجة الغليان؟",
                    "options" to listOf("الروابط الأيونية", "الروابط الهيدروجينية", "الروابط الفلزية", "قوى التشتت"),
                    "correctIndex" to 1L,
                    "explanation" to "الروابط الهيدروجينية بين جزيئات الماء القطبية ترفع درجة غليانه وتمنحه حرارة نوعية عالية."
                ),
                mapOf(
                    "text" to "معظم المياه الموجودة على سطح الأرض هي:",
                    "options" to listOf("مياه عذبة في الأنهار", "مياه مالحة في البحار والمحيطات", "مياه جوفية", "جليد القطبين"),
                    "correctIndex" to 1L,
                    "explanation" to "نحو 97% من مياه الأرض مالحة في البحار والمحيطات و3% فقط عذبة."
                ),
                mapOf(
                    "text" to "العملية التي يتحول فيها بخار الماء إلى قطرات سائل في طبقات الجو العليا تسمى:",
                    "options" to listOf("التبخر", "النتح", "التكثف", "التسامي"),
                    "correctIndex" to 2L,
                    "explanation" to "التكثف هو تحول البخار إلى سائل عند التبريد مكوناً السحب."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_chem_2nd" to mapOf(
            "title" to "اختبار بنية الذرة — ثانية ثانوي وبكالوريا",
            "subject" to "الكيمياء",
            "grade" to Grade.SECOND.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 12L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "مكتشف النواة الموجبة داخل الذرة من خلال تجربة صفيحة الذهب هو:",
                    "options" to listOf("دالتون", "طومسون", "رذرفورد", "بور"),
                    "correctIndex" to 2L,
                    "explanation" to "أثبت رذرفورد وجود نواة صغيرة كثيفة موجبة الشحنة يتمركز فيها معظم كتلة الذرة."
                ),
                mapOf(
                    "text" to "عدد الأوربيتالات في المستوى الفرعي (d) يساوي:",
                    "options" to listOf("1", "3", "5", "7"),
                    "correctIndex" to 2L,
                    "explanation" to "المستوى الفرعي d (l = 2) يحتوي على 2l+1 = 5 أوربيتالات تتسع لـ 10 إلكترونات."
                ),
                mapOf(
                    "text" to "إذا عاد إلكترون ذرة الهيدروجين من مستوى طاقة أعلى إلى المستوى الثاني (n = 2)، يصدر:",
                    "options" to listOf("طيفاً مرئياً (بالمر)", "أشعة فوق بنفسجية", "أشعة تحت حمراء", "أشعة سينية"),
                    "correctIndex" to 0L,
                    "explanation" to "سلسلة بالمر تقع في منطقة الضوء المرئي وتنتج من العودة للمستوى الثاني."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_bac_econ" to mapOf(
            "title" to "تقييم مسار الأعمال: العرض والطلب",
            "subject" to "الاقتصاد",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 10L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "وفق قانون الطلب، عند ارتفاع سعر سلعة مع ثبات العوامل الأخرى فإن الكمية المطلوبة:",
                    "options" to listOf("تزداد", "تقل", "تبقى ثابتة", "تتضاعف"),
                    "correctIndex" to 1L,
                    "explanation" to "توجد علاقة عكسية بين السعر والكمية المطلوبة مع ثبات العوامل الأخرى."
                ),
                mapOf(
                    "text" to "نقطة توازن السوق تتحقق عندما:",
                    "options" to listOf("الكمية المطلوبة أكبر من المعروضة", "تتساوى الكمية المطلوبة مع المعروضة", "يرتفع السعر لأقصى حد", "ينخفض العرض للصفر"),
                    "correctIndex" to 1L,
                    "explanation" to "عند سعر التوازن تتعادل قوى العرض والطلب ولا يوجد فائض أو عجز."
                ),
                mapOf(
                    "text" to "سلع أساسية مثل الخبز والدواء يكون طلبها عادة:",
                    "options" to listOf("مرناً جداً", "غير مرن", "لانهائي المرونة", "عشوائياً"),
                    "correctIndex" to 1L,
                    "explanation" to "السلع الضرورية لا تتغير كميتها المطلوبة كثيراً بتغير السعر لذا فطلبها غير مرن."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_bac_ai_2nd" to mapOf(
            "title" to "تحدي البرمجة والذكاء الاصطناعي (Python)",
            "subject" to "البرمجة والذكاء الاصطناعي",
            "grade" to Grade.SECOND.name,
            "track" to Track.MATH.name,
            "durationMinutes" to 8L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "الدالة المسؤولة عن طباعة نص على الشاشة في لغة Python هي:",
                    "options" to listOf("echo()", "print()", "write()", "show()"),
                    "correctIndex" to 1L,
                    "explanation" to "الدالة print() تُستخدم لإخراج النصوص والقيم على الشاشة في بايثون."
                ),
                mapOf(
                    "text" to "ما نوع البيانات للناتج التالي: 3.14 في بايثون؟",
                    "options" to listOf("int", "str", "float", "bool"),
                    "correctIndex" to 2L,
                    "explanation" to "الأرقام العشرية في بايثون نوعها float."
                ),
                mapOf(
                    "text" to "أي رمز يُستخدم لكتابة تعليق (Comment) من سطر واحد في Python؟",
                    "options" to listOf("//", "#", "<!--", "**"),
                    "correctIndex" to 1L,
                    "explanation" to "يبدأ التعليق في Python بالرمز # ويتجاهله المفسر عند التنفيذ."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
        "exam_geo_3rd" to mapOf(
            "title" to "اختبار الجغرافيا السياسية: الدولة",
            "subject" to "الجغرافيا",
            "grade" to Grade.THIRD.name,
            "track" to Track.LITERARY.name,
            "durationMinutes" to 10L,
            "passPercent" to 60L,
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "questionCount" to 3L,
            "questions" to listOf(
                mapOf(
                    "text" to "أي من الدول التالية تُعد نموذجاً مثالياً للدولة الوحدوية (المركزية)؟",
                    "options" to listOf("فرنسا", "الهند", "الولايات المتحدة", "سويسرا"),
                    "correctIndex" to 0L,
                    "explanation" to "فرنسا نموذج مثالي للدولة الوحدوية لوجود حكومة مركزية واحدة وتجانس سكاني."
                ),
                mapOf(
                    "text" to "مدينة القاهرة اختيرت عاصمة لمصر استناداً إلى عامل:",
                    "options" to listOf("الحماية والدفاع", "العامل التاريخي", "سهولة الوصول", "السيادة القومية"),
                    "correctIndex" to 1L,
                    "explanation" to "القاهرة من العواصم التاريخية القديمة التي اكتسبت أهميتها عبر القرون."
                ),
                mapOf(
                    "text" to "الاتحاد الأوروبي يُعد مثالاً واضحاً على:",
                    "options" to listOf("الدولة الفيدرالية", "الاتحاد الكونفيدرالي", "الدولة الوحدوية", "الأمة الواحدة"),
                    "correctIndex" to 1L,
                    "explanation" to "الاتحاد الكونفيدرالي هو انضمام دولتين أو أكثر بموجب معاهدة لتحقيق غايات مشتركة مع احتفاظ كل دولة بسيادتها."
                ),
            ),
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleCommunities(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "ch_alqimma_official" to mapOf(
            "name" to "قناة القمة الرسمية",
            "description" to "إعلانات المالك، جداول البث المباشر، التحديثات الهامة وأكواد الخصم.",
            "communityType" to CommunityType.CHANNEL.name,
            "grade" to GradeScope.ALL.name,
            "subject" to "عام",
            "pinnedNotice" to "تابعوا مراجعة الفصل الأول في الفيزياء يوم الجمعة الساعة 8 مساءً. النشر للمالك فقط.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLIC",
            "memberCount" to 1240L,
            "createdByUid" to ownerUid,
        ),
        "grp_phys_3" to mapOf(
            "name" to "مجموعة الفيزياء — تالتة ثانوي",
            "description" to "اسأل في المسائل الصعبة، شارك ملخصاتك، وحل مع أبطال الجمهورية.",
            "communityType" to CommunityType.GROUP.name,
            "grade" to GradeScope.THIRD.name,
            "subject" to "الفيزياء",
            "pinnedNotice" to "يرجى إرفاق نص السؤال كاملاً مع تحديد الاختيار الذي وصلت له.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLIC",
            "memberCount" to 486L,
            "createdByUid" to ownerUid,
        ),
        "grp_chem_3" to mapOf(
            "name" to "مجموعة الكيمياء والعضوية — دفعة التفوق",
            "description" to "مناقشة المعادلات وأسئلة كتاب الامتحان وبنك المعرفة.",
            "communityType" to CommunityType.GROUP.name,
            "grade" to GradeScope.THIRD.name,
            "subject" to "الكيمياء",
            "pinnedNotice" to "تحدي 10 أسئلة على العناصر الانتقالية يومياً الساعة 9 مساءً.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLIC",
            "memberCount" to 312L,
            "createdByUid" to ownerUid,
        ),
        "grp_baccalaureate" to mapOf(
            "name" to "ملتقى البكالوريا المصرية (كل المسارات)",
            "description" to "مناقشة مسارات الطب، الهندسة والحاسب، الأعمال، والآداب والفنون.",
            "communityType" to CommunityType.GROUP.name,
            "grade" to GradeScope.ALL.name,
            "subject" to "البكالوريا المصرية",
            "pinnedNotice" to "اذكر مسارك والمادة الاختيارية عند طرح أي سؤال.",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLIC",
            "memberCount" to 530L,
            "createdByUid" to ownerUid,
        ),
        "ch_exams_vip" to mapOf(
            "name" to "قناة المراجعات النهائية ونماذج الوزارة",
            "description" to "بنوك أسئلة منتقاة وروابط مذكرات PDF مركزة لليالي الامتحان.",
            "communityType" to CommunityType.CHANNEL.name,
            "grade" to GradeScope.THIRD.name,
            "subject" to "مراجعات",
            "pinnedNotice" to "تنزل ملفات المراجعة بصيغة مرتبة أسبوعياً.",
            "accessLevel" to AccessLevel.PRO.name,
            "visibility" to "PUBLIC",
            "memberCount" to 695L,
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleAnnouncements(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "ann_live_phys" to mapOf(
            "title" to "مراجعة الفصل الأول في الفيزياء (أوم وكيرشوف)",
            "body" to "أقوى شرح وتطبيقات عملية مع أ. محمد عبد المعبود — متوفرة الآن في قسم الفيديوهات!",
            "category" to AnnouncementCategory.LIVE.name,
            "grade" to GradeScope.THIRD.name,
            "linkUrl" to "https://www.youtube.com/watch?v=l6K3A0ieuWY",
            "status" to "ACTIVE",
            "visibility" to "PUBLIC",
            "createdByUid" to ownerUid,
        ),
        "ann_bac_guide" to mapOf(
            "title" to "تم تحديث المسارات الرسمية للبكالوريا المصرية",
            "body" to "يمكنك الآن اختيار مسارك التخصصي والمادة الاختيارية لتظهر لك دروس واختبارات سنتك فقط.",
            "category" to AnnouncementCategory.ANNOUNCEMENT.name,
            "grade" to GradeScope.ALL.name,
            "status" to "ACTIVE",
            "visibility" to "PUBLIC",
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleLibraryItems(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "lib_phys_ch1_pdf" to mapOf(
            "title" to "مذكرة الزيتونة في الفصل الأول فيزياء",
            "subject" to "الفيزياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد عبد المعبود",
            "description" to """
                【أولاً: القوانين الأساسية للتيار الكهربي】
                • شدة التيار: I = Q / t = (N × e) / t   (الوحدة: أمبير A)
                • فرق الجهد: V = W / Q   (الوحدة: فولت V)
                • قانون أوم: V = I × R   حيث R = ρe × (L / A)
                • المقاومة المكافئة توالي: Req = R1 + R2 + ... (التيار ثابت)
                • المقاومة المكافئة توازي: 1/Req = 1/R1 + 1/R2 (الجهد ثابت)

                【ثانياً: قانون أوم للدوائر المغلقة】
                • I = VB / (R + r)
                • فرق الجهد بين طرفي البطارية أثناء التفريغ: V = VB − I × r
                • كفاءة البطارية: η = (V / VB) × 100% = (R / (R + r)) × 100%
                • عندما يكون المفتاح مفتوحاً: I = 0 وبالتالي V = VB فوراً.

                【ثالثاً: قانونا كيرشوف】
                • الأول (حفظ الشحنة): Σ I(in) = Σ I(out) عند أي نقطة تفرّع.
                • الثاني (حفظ الطاقة): Σ VB = Σ I×R في أي مسار مغلق.
                • قاعدة الإشارة: إذا سار اتجاه المسار من السالب للموجب داخل البطارية نأخذ +VB.

                【رابعاً: فكرة امتحان مضمونة】
                إذا أُضيفت مقاومة على التوازي تقل Req ويزداد التيار الكلي I، فتقل قراءة الفولتميتر المتصل بين طرفي البطارية ذات المقاومة الداخلية r!
            """.trimIndent(),
            "pagesCount" to 42L,
            "pdfUrl" to "https://www.youtube.com/watch?v=l6K3A0ieuWY",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "lib_chem_trans_pdf" to mapOf(
            "title" to "ملخص معادلات الحديد والعناصر الانتقالية",
            "subject" to "الكيمياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. خالد صقر",
            "description" to """
                【أولاً: السلسلة الانتقالية الأولى】
                Sc(21) → Ti(22) → V(23) → Cr(24) → Mn(25) → Fe(26) → Co(27) → Ni(28) → Cu(29) → Zn(30)
                • شذوذ التوزيع الإلكتروني: Cr: [Ar] 4s¹ 3d⁵  |  Cu: [Ar] 4s¹ 3d¹⁰
                • أعلى حالة تأكسد: المنجنيز (+7).

                【ثانياً: الخواص المغناطيسية والألوان】
                • بارامغناطيسية وملونة: وجود إلكترونات مفردة في المستوى 3d (من d¹ إلى d⁹).
                • ديامغناطيسية وغير ملونة: 3d⁰ (مثل Sc³⁺, Ti⁴⁺) أو 3d¹⁰ (مثل Cu⁺, Zn²⁺).

                【ثالثاً: أهم معادلات الحديد】
                • تسخين الحديد في الهواء: 3Fe + 2O₂ → Fe₃O₄ (مغناطيسي أسود)
                • مع الكلور: 2Fe + 3Cl₂ → 2FeCl₃ (لأن Cl₂ عامل مؤكسد قوي)
                • مع حمض الهيدروكلوريك المخفف: Fe + 2HCl → FeCl₂ + H₂↑ (لأن H₂ عامل مختزل)

                【رابعاً: نصيحة ليلة الامتحان】
                تأكد دائماً من مقارنة عدد الإلكترونات المفردة لحساب العزم المغناطيسي: Mn²⁺ (3d⁵) هو الأعلى بعزم 5 إلكترونات مفردة.
            """.trimIndent(),
            "pagesCount" to 28L,
            "pdfUrl" to "https://www.youtube.com/watch?v=kcT8vM9_7zg",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "lib_ar_nahw_pdf" to mapOf(
            "title" to "بنك أسئلة وقواعد النحو والبلاغة — نظام حديث",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.ALL.name,
            "teacherName" to "أ. رضا الفاروق",
            "description" to """
                【الوحدة الأولى: النطق والإملاء】
                • همزة القطع: كل الحروف (عدا ال)، كل الأسماء (عدا التسعة)، ماضي الثلاثي والرباعي ومصدرهما.
                • ألف الوصل: أمر الثلاثي، الخماسي والسداسي وأمرهما ومصدرهما.

                【الوحدة الثانية: المشتقات العاملة】
                • اسم الفاعل (فاعل / مُـِ): يرفع فاعلاً وينصب مفعولاً به.
                • صيغ المبالغة: فعّال – مِفعال – فعول – فعيل – فَعِل.
                • اسم المفعول (مفعول / مُـَ): يرفع نائب فاعل دائماً.

                【الوحدة الثالثة: الجملة الاسمية وتقديم الخبر】
                • يتقدم الخبر وجوباً إذا كان شبه جملة والمبتدأ نكرة (في المدرسة طلابٌ).
                • يتقدم الخبر وجوباً إذا كان من الأسماء التي لها الصدارة (أينَ، متى، كيفَ).

                【قاعدة بلاغية ذهبية】
                • الاستعارة المكنية: حُذف المشبه به وبقيت صفة من صفاته (ابتسم الأمل).
                • الاستعارة التصريحية: صُرّح بالمشبه به وحُذف المشبه (رأيت أسداً يحارب).
            """.trimIndent(),
            "pagesCount" to 64L,
            "pdfUrl" to "https://www.youtube.com/watch?v=CQq_Rnzp0wQ",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "lib_intsci_1st_pdf" to mapOf(
            "title" to "ملخص الغلاف المائي — العلوم المتكاملة",
            "subject" to "علوم متكاملة",
            "grade" to GradeScope.FIRST.name,
            "teacherName" to "د. أحمد الجوهري",
            "description" to """
                【أولاً: الخواص الفريدة للماء】
                • يتكون جزيء الماء من ذرة أكسجين مرتبطة تساهمياً بذرتي هيدروجين بزاوية ≈ 104.5°.
                • الروابط الهيدروجينية بين جزيئات الماء هي السبب في ارتفاع درجة غليانه (100°C).

                【ثانياً: الكثافة الشاذة للماء】
                • تصل كثافة الماء لأقصى قيمة عند 4°C (1 g/cm³).
                • عندما يتجمد الماء يطفو الثلج فوق السطح ليحمي الكائنات البحرية أسفله من التجمد!

                【ثالثاً: المحاليل والأس الهيدروجيني pH】
                • pH < 7 وسط حمضي | pH = 7 وسط متعادل | pH > 7 وسط قاعدي.
                • ذوبان CO₂ في الماء يرفع الحموضة ويؤثر على الكائنات ذات الهياكل الكلسية.
            """.trimIndent(),
            "pagesCount" to 24L,
            "pdfUrl" to "https://www.youtube.com/watch?v=B9zDWv2c7bs",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "lib_bio_support_pdf" to mapOf(
            "title" to "خريطة ذهنية: الدعامة والحركة في الأحياء",
            "subject" to "الأحياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "د. محمد أيمن",
            "description" to """
                【الدعامة الفسيولوجية】
                • دعامة مؤقتة تعتمد على دخول الماء بالخاصية الأسموزية إلى الفجوة العصارية.
                • تزداد بزيادة حجم الماء وتزول عند فقد الماء (الذبول).

                【الدعامة التركيبية】
                • دعامة دائمة تعتمد على ترسيب مواد صلبة أو غير منفذة:
                  - السليلوز (مرونة وقوة – خلايا كولنشيمية)
                  - اللجنين (صلابة شديدة – خلايا إسكلرنشيمية)
                  - الكيوتين (يمنع فقد الماء من البشرة)
                  - السوبرين (خلايا فلينية غير منفذة للماء)
            """.trimIndent(),
            "pagesCount" to 32L,
            "pdfUrl" to "https://www.youtube.com/watch?v=oI-9B_D4f24",
            "accessLevel" to AccessLevel.FREE.name,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleShorts(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "short_phys_volt" to mapOf(
            "title" to "فكرة الفولتميتر في 60 ثانية!",
            "subject" to "الفيزياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد عبد المعبود",
            "durationSec" to 60L,
            "keyTakeaway" to "الفولتميتر المثالي مقاومته ما لا نهاية. لو متصل بين طرفي بطارية: V = VB - Ir، ولو الدائرة مفتوحة I = 0 تبقى V = VB فوراً!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=JRftoUR2vXc",
            "likesCount" to 184L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_chem_color" to mapOf(
            "title" to "إزاي تعرف الأيون ملون ولا لأ بسرعة؟",
            "subject" to "الكيمياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. خالد صقر",
            "durationSec" to 45L,
            "keyTakeaway" to "لو 3d فيه 1 إلى 9 إلكترونات مفردة يبقى ملون وبارامغناطيسي. لو 3d⁰ أو 3d¹⁰ يبقى غير ملون وديامغناطيسي!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=kcT8vM9_7zg",
            "likesCount" to 246L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_ar_fael" to mapOf(
            "title" to "تركة المبتدأ والخبر (الزتونة)",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.ALL.name,
            "teacherName" to "أ. رضا الفاروق",
            "durationSec" to 55L,
            "keyTakeaway" to "لما تشوف شبه جملة في أول الجملة الاسمية وبعده اسم نكرة، في الغالب شبه الجملة خبر مقدم والمبتدأ مؤخر وجوباً!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=Wl9sRyFEeIs",
            "likesCount" to 152L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_bio_turgor" to mapOf(
            "title" to "الفرق بين الدعامة الفسيولوجية والتركيبية",
            "subject" to "الأحياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "د. محمد أيمن",
            "durationSec" to 50L,
            "keyTakeaway" to "الفسيولوجية مؤقتة وتعتمد على الماء بالأسموزية. التركيبية دائمة وتعتمد على السليلوز واللجنين والكيوتين والسوبرين!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=oI-9B_D4f24",
            "likesCount" to 219L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_phys_ohm" to mapOf(
            "title" to "ميل الرسم البياني (V - I) في ثواني",
            "subject" to "الفيزياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد عبد المعبود",
            "durationSec" to 42L,
            "keyTakeaway" to "من V = VB - rI: الجزء المقطوع من محور V هو VB، وميل الخط المستقيم يساوي سالب المقاومة الداخلية (-r).",
            "youtubeUrl" to "https://www.youtube.com/watch?v=l6K3A0ieuWY",
            "likesCount" to 310L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_phys_kirch" to mapOf(
            "title" to "تجنّب غلطة الإشارات في كيرشوف",
            "subject" to "الفيزياء",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد عبد المعبود",
            "durationSec" to 58L,
            "keyTakeaway" to "اختار اتجاه مسار ثابت: لو المسار دخل المقاومة مع اتجاه التيار خد +IR، ولو عبر البطارية من السالب للموجب خد +VB.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=O8ArI9oXpqw",
            "likesCount" to 274L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_ar_hamza" to mapOf(
            "title" to "أسهل قاعدة للتمييز بين همزة القطع والوصل",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.ALL.name,
            "teacherName" to "أ. محمد صلاح",
            "durationSec" to 40L,
            "keyTakeaway" to "حط حرف (و) قبل الكلمة وانطقها: لو الهمزة اتنطقت تبقى قطع (وأخذ)، لو وقعت في النطق تبقى وصل (واستخرج)!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=kepWBvfN5_o",
            "likesCount" to 415L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_eng_past" to mapOf(
            "title" to "الفرق بين Past Simple و Present Perfect",
            "subject" to "اللغة الإنجليزية",
            "grade" to GradeScope.ALL.name,
            "teacherName" to "أ. محمود رضوان",
            "durationSec" to 48L,
            "keyTakeaway" to "الماضي البسيط مع وقت محدد (yesterday / in 2020). المضارع التام بدون وقت محدد أو مع (since / for / just / yet).",
            "youtubeUrl" to "https://www.youtube.com/watch?v=YjZbYEYWvxc",
            "likesCount" to 288L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_chem_bohr" to mapOf(
            "title" to "فروض نموذج بور وأعداد الكم الأربعة",
            "subject" to "الكيمياء",
            "grade" to GradeScope.SECOND.name,
            "teacherName" to "أ. خالد صقر",
            "durationSec" to 52L,
            "keyTakeaway" to "الإلكترون لا يشع طاقة في مستواه الأصلي؛ يشع طيفاً خطياً عند عودته من مستوى إثارة أعلى لمستوى أقل.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=jsnl7EpAcj4",
            "likesCount" to 196L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_chem_atom" to mapOf(
            "title" to "أشعة المهبط وتجربة رذرفورد بسرعة",
            "subject" to "الكيمياء",
            "grade" to GradeScope.SECOND.name,
            "teacherName" to "أ. خالد صقر",
            "durationSec" to 46L,
            "keyTakeaway" to "معظم الذرة فراغ (لأن أغلب جسيمات ألفا نفذت دون انحراف) وفي مركزها نواة موجبة صغيرة كثافتها عالية.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=VuVNcydU3Ns",
            "likesCount" to 171L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_intsci_ice" to mapOf(
            "title" to "ليه الثلج بيطفو فوق المياه؟",
            "subject" to "علوم متكاملة",
            "grade" to GradeScope.FIRST.name,
            "teacherName" to "د. أحمد الجوهري",
            "durationSec" to 44L,
            "keyTakeaway" to "الروابط الهيدروجينية تصنع فراغات سداسية عند التجمد فيزداد حجم الماء وتقل كثافته ويطفو الثلج ليحمي الحياة المائية.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=B9zDWv2c7bs",
            "likesCount" to 332L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_intsci_water" to mapOf(
            "title" to "ملخص دورة الماء في الطبيعة",
            "subject" to "علوم متكاملة",
            "grade" to GradeScope.FIRST.name,
            "teacherName" to "د. أحمد الجوهري",
            "durationSec" to 50L,
            "keyTakeaway" to "تبخر ← تكاثف ← هطول أمطار ← جريان سطحي وتسرب جوفي: نظام مغلق يضمن توازن الغلاف المائي.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=Zih5RUdgY2o",
            "likesCount" to 204L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_hist_fr" to mapOf(
            "title" to "السبب الحقيقي لمجيء الحملة الفرنسية",
            "subject" to "التاريخ",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد سعد",
            "durationSec" to 47L,
            "keyTakeaway" to "تأمين التجارة الفرنسية من تهديد المماليك وتسهيل ضرب إنجلترا وقطع طريقها إلى مستعمراتها في الهند.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=sSjvhX85nQs",
            "likesCount" to 165L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_geo_state" to mapOf(
            "title" to "الفرق بين الدولة والأمة في جملة واحدة",
            "subject" to "الجغرافيا",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمد ناصر",
            "durationSec" to 43L,
            "keyTakeaway" to "الدولة تحتاج لسلطة حاكمة وسيادة وحدود سياسية، أما الأمة فترتبط بلغة وتاريخ وعادات مشتركة بدون شرط السلطة.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=mIINvDEu5Gk",
            "likesCount" to 189L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_ar_nahw_all" to mapOf(
            "title" to "إزاي تعرب أي كلمة بسهولة في النظام الحديث",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.ALL.name,
            "teacherName" to "أ. رضا الفاروق",
            "durationSec" to 59L,
            "keyTakeaway" to "حدّد نوع الجملة أولاً (اسمية أم فعلية)، ثم اربط الكلمة بعاملها المعنوي قبل اختيار العلامة الإعرابية.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=iHOoIbvnf24",
            "likesCount" to 384L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_eng_unit1" to mapOf(
            "title" to "أهم 3 فخاخ في Unit 1 إنجليزي",
            "subject" to "اللغة الإنجليزية",
            "grade" to GradeScope.THIRD.name,
            "teacherName" to "أ. محمود رضوان",
            "durationSec" to 45L,
            "keyTakeaway" to "فرق كبير بين since (بداية مدة زمنية) و for (طول المدة الزمنية)، وانتبه لاستخدام been vs gone!",
            "youtubeUrl" to "https://www.youtube.com/watch?v=Rf2J38GSLaI",
            "likesCount" to 227L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_ar_2nd" to mapOf(
            "title" to "تأسيس الإعراب لثانية ثانوي وبكالوريا",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.SECOND.name,
            "teacherName" to "أ. رضا الفاروق",
            "durationSec" to 54L,
            "keyTakeaway" to "اعرف علامات الإعراب الفرعية: الألف للمثنى، الواو لجمع المذكر والأسماء الخمسة، والياء للجر والنصب.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=SBGNh58o58g",
            "likesCount" to 198L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_chem_gawad" to mapOf(
            "title" to "سر ترتيب طاقة المستويات الفرعية",
            "subject" to "الكيمياء",
            "grade" to GradeScope.SECOND.name,
            "teacherName" to "أ. محمد عبد الجواد",
            "durationSec" to 51L,
            "keyTakeaway" to "مبدأ البناء التصاعدي يعتمد على مجموع (n + l): كلما قلّ المجموع كان المستوى أقل طاقة ويُملأ أولاً.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=dtoYCuAs4rk",
            "likesCount" to 264L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_hist_1st" to mapOf(
            "title" to "إزاي تحل سؤال النص التاريخي بذكاء؟",
            "subject" to "التاريخ",
            "grade" to GradeScope.FIRST.name,
            "teacherName" to "أ. أشرف جابر",
            "durationSec" to 49L,
            "keyTakeaway" to "ابحث عن السبب والنتيجة في السطر الأول والأخير واستبعد الاختيارات المطلقة (دائماً / فقط).",
            "youtubeUrl" to "https://www.youtube.com/watch?v=1XHo2cYcObc",
            "likesCount" to 159L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
        "short_ar_1st" to mapOf(
            "title" to "خطة تفوق أولى ثانوي وبكالوريا من اليوم",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.FIRST.name,
            "teacherName" to "أ. محمد صلاح",
            "durationSec" to 53L,
            "keyTakeaway" to "30 دقيقة نحو يومياً + 10 أسئلة قراءة متحررة تضمن لك الدرجة النهائية بدون ضغط آخر الترم.",
            "youtubeUrl" to "https://www.youtube.com/watch?v=MAZVKjydHhs",
            "likesCount" to 341L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
        ),
    )

    fun sampleCompetitions(ownerUid: String): List<Pair<String, Map<String, Any?>>> = listOf(
        "comp_phys_cup" to mapOf(
            "title" to "بطولة أبطال الفيزياء — تحدي الكهرباء",
            "subject" to "الفيزياء",
            "grade" to GradeScope.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 6L,
            "prizeBadge" to "وسام عبقري الفيزياء ⚡ +250 XP",
            "status" to CompetitionStatus.ACTIVE.name,
            "participantCount" to 142L,
            "questionCount" to 5L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
            "questions" to listOf(
                mapOf(
                    "text" to "إذا قلّت مقاومة الريوستات المتصل على التوالي مع بطارية لها مقاومة داخلية r، فإن قراءة الفولتميتر بين طرفي البطارية:",
                    "options" to listOf("تزداد", "تقل", "تبقى ثابتة", "تنعدم"),
                    "correctIndex" to 1L,
                    "explanation" to "نقص المقاومة الكلية يزيد التيار I، ومن العلاقة V = VB - Ir تقل V."
                ),
                mapOf(
                    "text" to "مقاومتان 12Ω و 4Ω على التوازي، ثم وصلت معهما مقاومة 7Ω على التوالي. المقاومة المكافئة الكلية:",
                    "options" to listOf("10 Ω", "16 Ω", "23 Ω", "11 Ω"),
                    "correctIndex" to 0L,
                    "explanation" to "(12×4)/(12+4) = 3Ω ثم نجمع 3 + 7 = 10Ω."
                ),
                mapOf(
                    "text" to "ميل الخط البياني للعلاقة بين (V) على المحور الرأسي و(I) على المحور الأفقي لدائرة مغلقة يساوي:",
                    "options" to listOf("+r", "-r", "VB", "1/r"),
                    "correctIndex" to 1L,
                    "explanation" to "من V = -rI + VB، فإن الميل هو -r."
                ),
                mapOf(
                    "text" to "النسبة بين شدة التيار المار في فرعين على التوازي تساوي:",
                    "options" to listOf("النسبة الطردية بين مقاومتيهما", "النسبة العكسية بين مقاومتيهما", "حاصل ضرب مقاومتيهما", "فرق الجهد بينهما"),
                    "correctIndex" to 1L,
                    "explanation" to "لأن فرق الجهد ثابت في التوازي (V=IR)، فإن I تتناسب عكسياً مع R."
                ),
                mapOf(
                    "text" to "تزداد المقاومة النوعية لموصل فلزي عند:",
                    "options" to listOf("زيادة طوله", "نقص مساحته", "رفع درجة حرارته", "زيادة شدة التيار"),
                    "correctIndex" to 2L,
                    "explanation" to "المقاومة النوعية صفة مميزة للمادة تتغير بنوع المادة ودرجة الحرارة فقط."
                ),
            ),
        ),
        "comp_chem_league" to mapOf(
            "title" to "دوري الكيمياء — ملوك العناصر الانتقالية",
            "subject" to "الكيمياء",
            "grade" to GradeScope.THIRD.name,
            "track" to Track.SCIENCE.name,
            "durationMinutes" to 5L,
            "prizeBadge" to "كأس الكيمياء الذهبي 🧪 +220 XP",
            "status" to CompetitionStatus.ACTIVE.name,
            "participantCount" to 118L,
            "questionCount" to 4L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
            "questions" to listOf(
                mapOf(
                    "text" to "أكثر العناصر الانتقالية وجوداً في القشرة الأرضية هو:",
                    "options" to listOf("التيتانيوم", "الحديد", "المنجنيز", "السكانديوم"),
                    "correctIndex" to 1L,
                    "explanation" to "الحديد رابع أكثر العناصر وفرة في القشرة الأرضية وأكثر عناصر السلسلة الانتقالية الأولى."
                ),
                mapOf(
                    "text" to "أي الأيونات الآتية يكون عزمه المغناطيسي أكبر ما يمكن؟",
                    "options" to listOf("Fe²⁺", "Mn²⁺", "Cr³⁺", "Ni²⁺"),
                    "correctIndex" to 1L,
                    "explanation" to "Mn²⁺ توزيعه 3d⁵ يحتوي على 5 إلكترونات مفردة وهو أكبر عدد ممكن."
                ),
                mapOf(
                    "text" to "العنصر الذي يُضاف إلى الألمنيوم لصناعة طائرات الميج المقاتلة هو:",
                    "options" to listOf("السكانديوم", "الكوبالت", "الفاناديوم", "الزنك"),
                    "correctIndex" to 0L,
                    "explanation" to "سبيكة السكانديوم مع الألمنيوم تمتاز بخفتها وشدة صلابتها."
                ),
                mapOf(
                    "text" to "حالة التأكسد الشائعة لعنصر السكانديوم (Sc) هي:",
                    "options" to listOf("+2", "+3", "+4", "+5"),
                    "correctIndex" to 1L,
                    "explanation" to "السكانديوم له حالة تأكسد وحيدة هي +3 بفقد إلكتروني 4s وإلكترون 3d."
                ),
            ),
        ),
        "comp_ar_masters" to mapOf(
            "title" to "تحدي الفرسان — النحو والبلاغة",
            "subject" to "اللغة العربية",
            "grade" to GradeScope.ALL.name,
            "track" to Track.GENERAL.name,
            "durationMinutes" to 5L,
            "prizeBadge" to "درع الفصاحة 👑 +200 XP",
            "status" to CompetitionStatus.ACTIVE.name,
            "participantCount" to 205L,
            "questionCount" to 4L,
            "visibility" to "PUBLISHED",
            "createdByUid" to ownerUid,
            "questions" to listOf(
                mapOf(
                    "text" to "نوع الصورة البيانية في قوله تعالى: (واشتعل الرأس شيباً):",
                    "options" to listOf("تشبيه بليغ", "استعارة مكنية", "استعارة تصريحية", "مجاز مرسل"),
                    "correctIndex" to 1L,
                    "explanation" to "شُبّه الرأس بالوقود الذي يشتعل وحُذف المشبه به وأُتي بصفة من صفاته (اشتعل)."
                ),
                mapOf(
                    "text" to "في جملة: (الله غفورٌ ذنبَ التائب)، إعراب (ذنبَ):",
                    "options" to listOf("فاعل مرفوع", "مفعول به منصوب", "مضاف إليه", "تمييز منصوب"),
                    "correctIndex" to 1L,
                    "explanation" to "غفور صيغة مبالغة عاملة اعتمدت على مبتدأ، فمعمولها (ذنب) مفعول به منصوب."
                ),
                mapOf(
                    "text" to "المصدر الصريح من الفعل (علّم) على وزن:",
                    "options" to listOf("إفعال", "تفعيل", "مفاعلة", "تفاعل"),
                    "correctIndex" to 1L,
                    "explanation" to "(علّم) رباعي مضعف الوسط ومصدره (تعليم) على وزن تفعيل."
                ),
                mapOf(
                    "text" to "كلمة (مُكرَم) في جملة (المجتهدُ مُكرَمٌ أبوه) نوعها:",
                    "options" to listOf("اسم فاعل", "اسم مفعول", "صيغة مبالغة", "مصدر ميمي"),
                    "correctIndex" to 1L,
                    "explanation" to "ميم مضمومة وفتح ما قبل الآخر، فهي اسم مفعول من غير الثلاثي (أُكرِم)."
                ),
            ),
        ),
    )

    // --- Offline / Local-account typed converters (uses exact bundled curriculum above) ---
    fun localBundledLessons(): List<Lesson> = sampleLessons("local").map { (id, m) ->
        Lesson(
            id = id,
            title = m["title"] as? String ?: "",
            subject = m["subject"] as? String ?: "",
            unitName = m["unitName"] as? String ?: "",
            teacherName = m["teacherName"] as? String ?: "",
            grade = m["grade"] as? String ?: Grade.THIRD.name,
            track = m["track"] as? String ?: Track.GENERAL.name,
            durationMinutes = (m["durationMinutes"] as? Number)?.toLong() ?: 30L,
            videoUrl = m["videoUrl"] as? String ?: "",
            pdfUrl = m["pdfUrl"] as? String ?: "",
            summary = m["summary"] as? String ?: "",
            accessLevel = m["accessLevel"] as? String ?: AccessLevel.FREE.name,
            visibility = m["visibility"] as? String ?: "PUBLISHED",
            orderIndex = (m["orderIndex"] as? Number)?.toLong() ?: 0L,
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun localBundledExams(): List<Exam> = sampleExams("local").map { (id, m) ->
        val qs = (m["questions"] as? List<Map<String, Any?>>).orEmpty().map { q ->
            ExamQuestion(
                text = q["text"] as? String ?: "",
                options = (q["options"] as? List<String>).orEmpty(),
                correctIndex = (q["correctIndex"] as? Number)?.toLong() ?: 0L,
                explanation = q["explanation"] as? String ?: "",
            )
        }
        Exam(
            id = id,
            title = m["title"] as? String ?: "",
            subject = m["subject"] as? String ?: "",
            grade = m["grade"] as? String ?: Grade.THIRD.name,
            track = m["track"] as? String ?: Track.GENERAL.name,
            durationMinutes = (m["durationMinutes"] as? Number)?.toLong() ?: 15L,
            passPercent = (m["passPercent"] as? Number)?.toLong() ?: 60L,
            accessLevel = m["accessLevel"] as? String ?: AccessLevel.FREE.name,
            visibility = "PUBLISHED",
            questionCount = qs.size.toLong(),
            questions = qs,
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun localBundledCompetitions(): List<Competition> = sampleCompetitions("local").map { (id, m) ->
        val qs = (m["questions"] as? List<Map<String, Any?>>).orEmpty().map { q ->
            ExamQuestion(
                text = q["text"] as? String ?: "",
                options = (q["options"] as? List<String>).orEmpty(),
                correctIndex = (q["correctIndex"] as? Number)?.toLong() ?: 0L,
                explanation = q["explanation"] as? String ?: "",
            )
        }
        Competition(
            id = id,
            title = m["title"] as? String ?: "",
            subject = m["subject"] as? String ?: "",
            grade = m["grade"] as? String ?: GradeScope.ALL.name,
            track = m["track"] as? String ?: Track.GENERAL.name,
            durationMinutes = (m["durationMinutes"] as? Number)?.toLong() ?: 5L,
            prizeBadge = m["prizeBadge"] as? String ?: "",
            status = m["status"] as? String ?: CompetitionStatus.ACTIVE.name,
            participantCount = (m["participantCount"] as? Number)?.toLong() ?: 0L,
            questionCount = qs.size.toLong(),
            questions = qs,
        )
    }

    fun localBundledShorts(): List<StudyShort> = sampleShorts("local").map { (id, m) ->
        StudyShort(
            id = id,
            title = m["title"] as? String ?: "",
            subject = m["subject"] as? String ?: "",
            teacherName = m["teacherName"] as? String ?: "",
            keyTakeaway = m["keyTakeaway"] as? String ?: "",
            youtubeUrl = m["youtubeUrl"] as? String ?: "",
            grade = m["grade"] as? String ?: GradeScope.ALL.name,
            durationSec = (m["durationSec"] as? Number)?.toLong() ?: 60L,
            likesCount = (m["likesCount"] as? Number)?.toLong() ?: 0L,
        )
    }

    fun localBundledLibrary(): List<LibraryItem> = sampleLibraryItems("local").map { (id, m) ->
        LibraryItem(
            id = id,
            title = m["title"] as? String ?: "",
            subject = m["subject"] as? String ?: "",
            grade = m["grade"] as? String ?: GradeScope.ALL.name,
            description = m["description"] as? String ?: "",
            pdfUrl = m["pdfUrl"] as? String ?: "",
            pagesCount = (m["pagesCount"] as? Number)?.toLong() ?: 12L,
            accessLevel = m["accessLevel"] as? String ?: AccessLevel.FREE.name,
        )
    }

    fun localBundledAnnouncements(): List<Announcement> = sampleAnnouncements("local").map { (id, m) ->
        Announcement(
            id = id,
            title = m["title"] as? String ?: "",
            body = m["body"] as? String ?: "",
            category = m["category"] as? String ?: AnnouncementCategory.ANNOUNCEMENT.name,
            grade = m["grade"] as? String ?: GradeScope.ALL.name,
            linkUrl = m["linkUrl"] as? String ?: "",
        )
    }

    fun localBundledCommunities(): List<Community> = sampleCommunities("local").map { (id, m) ->
        Community(
            id = id,
            name = m["name"] as? String ?: "",
            description = m["description"] as? String ?: "",
            communityType = m["communityType"] as? String ?: CommunityType.GROUP.name,
            grade = m["grade"] as? String ?: GradeScope.ALL.name,
            subject = m["subject"] as? String ?: "عام",
            pinnedNotice = m["pinnedNotice"] as? String ?: "",
            accessLevel = m["accessLevel"] as? String ?: AccessLevel.FREE.name,
            visibility = m["visibility"] as? String ?: "PUBLIC",
            memberCount = (m["memberCount"] as? Number)?.toLong() ?: 1L,
        )
    }
}
