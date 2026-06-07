package com.example.data

data class Agent(
    val id: String,
    val name: String,
    val title: String,
    val iconName: String,
    val colorHex: String,
    val description: String,
    val capabilities: List<String>
)

object AgentProvider {
    val agents = listOf(
        Agent(
            id = "psychology",
            name = "روانشناسی",
            title = "دکترای روانشناسی بالینی",
            iconName = "MessageSquare",
            colorHex = "#F472B6", // text-pink-400
            description = "مشاوره سلامت روان",
            capabilities = listOf("رواندرمانی", "الگوهای رفتاری")
        ),
        Agent(
            id = "psychiatry",
            name = "روانپزشکی",
            title = "فوقتخصص اعصاب و روان",
            iconName = "BrainCircuit",
            colorHex = "#818CF8", // text-indigo-400
            description = "درمانهای دارویی روان",
            capabilities = listOf("دارودرمانی سایکوتیک", "اختلالات بیولوژیک")
        ),
        Agent(
            id = "neurology",
            name = "مغز و اعصاب",
            title = "متخصص نورولوژی",
            iconName = "Zap",
            colorHex = "#C084FC", // text-purple-400
            description = "بیماریهای سیستم عصبی",
            capabilities = listOf("تفسیر MRI", "درمان صرع و اماس")
        ),
        Agent(
            id = "neurosurgery",
            name = "جراحی مغز و اعصاب",
            title = "فوقتخصص جراحی اعصاب",
            iconName = "Microscope",
            colorHex = "#8B5CF6", // text-violet-500
            description = "جراحی ستون فقرات و مغز",
            capabilities = listOf("جراحی تومور", "تروماهای مغزی")
        ),
        Agent(
            id = "cardiology",
            name = "قلب و عروق",
            title = "فوقتخصص کاردیولوژی",
            iconName = "HeartPulse",
            colorHex = "#EF4444", // text-red-500
            description = "سلامت قلب",
            capabilities = listOf("تفسیر ECG/اکو", "فشار خون")
        ),
        Agent(
            id = "rheumatology",
            name = "روماتولوژی",
            title = "فوقتخصص روماتولوژی",
            iconName = "Bone",
            colorHex = "#FB923C", // text-orange-400
            description = "بیماریهای خودایمنی",
            capabilities = listOf("آرتریت", "لوپوس")
        ),
        Agent(
            id = "infectious",
            name = "بیماریهای عفونی",
            title = "فوقتخصص عفونی",
            iconName = "Biohazard",
            colorHex = "#A3E635", // text-lime-400
            description = "تب و عفونت",
            capabilities = listOf("آنتیبیوتیکتراپی", "ویروسشناسی")
        ),
        Agent(
            id = "pulmonology",
            name = "ریه",
            title = "فوقتخصص ریه",
            iconName = "Wind",
            colorHex = "#22D3EE", // text-cyan-400
            description = "دستگاه تنفسی",
            capabilities = listOf("آسم و آلرژی", "تفسیر CT ریه")
        ),
        Agent(
            id = "gastroenterology",
            name = "گوارش و کبد",
            title = "فوقتخصص گوارش",
            iconName = "Waves",
            colorHex = "#3B82F6", // text-blue-500
            description = "کبد و سیستم هضم",
            capabilities = listOf("آندوسکوپی/کولونوسکوپی", "کبد چرب")
        ),
        Agent(
            id = "urology",
            name = "کلیه و مجاری ادراری",
            title = "متخصص اورولوژی",
            iconName = "Droplets",
            colorHex = "#38BDF8", // text-sky-400
            description = "سیستم دفع ادرار",
            capabilities = listOf("سنگ کلیه", "سلامت پروستات")
        ),
        Agent(
            id = "endocrinology",
            name = "غدد و متابولیسم",
            title = "فوقتخصص غدد",
            iconName = "Thermometer",
            colorHex = "#F59E0B", // text-amber-500
            description = "هورمون و دیابت",
            capabilities = listOf("کنترل دیابت", "بیماریهای تیروئید")
        ),
        Agent(
            id = "internal",
            name = "داخلی",
            title = "متخصص بیماریهای داخلی",
            iconName = "Stethoscope",
            colorHex = "#10B981", // text-emerald-500
            description = "بیماریهای سیستمیک",
            capabilities = listOf("چکاپ کامل", "مدیریت چندبیماری")
        ),
        Agent(
            id = "gp",
            name = "پزشک عمومی",
            title = "پزشک خانواده",
            iconName = "UserPlus",
            colorHex = "#94A3B8", // text-slate-400
            description = "مراقبتهای اولیه",
            capabilities = listOf("تریاژ", "واکسیناسیون")
        ),
        Agent(
            id = "gynecology",
            name = "زنان و زایمان",
            title = "متخصص زنان",
            iconName = "Flower2",
            colorHex = "#F43F5E", // text-rose-400
            description = "سلامت زنان",
            capabilities = listOf("بارداری", "بیماریهای رحمی")
        ),
        Agent(
            id = "pediatrics",
            name = "کودکان",
            title = "متخصص اطفال",
            iconName = "Baby",
            colorHex = "#FACC15", // text-yellow-400
            description = "سلامت کودکان",
            capabilities = listOf("رشد و نمو اطفال", "بیماریهای نوزادان")
        ),
        Agent(
            id = "dermatology",
            name = "پوست و مو",
            title = "متخصص درماتولوژی",
            iconName = "Sparkles",
            colorHex = "#E879F9", // text-fuchsia-400
            description = "بیماریهای پوستی",
            capabilities = listOf("ضایعات پوستی", "درمان ریزش مو")
        ),
        Agent(
            id = "ent",
            name = "گوش، حلق و بینی",
            title = "متخصص ENT",
            iconName = "Ear",
            colorHex = "#2DD4BF", // text-teal-400
            description = "گوش و سینوزیت",
            capabilities = listOf("سینوزیت", "شنواییسنجی")
        ),
        Agent(
            id = "ophthalmology",
            name = "چشمپزشکی",
            title = "متخصص چشم",
            iconName = "Eye",
            colorHex = "#93C5FD", // text-blue-300
            description = "سلامت بینایی",
            capabilities = listOf("بیماریهای قرنیه", "تغییر نمره چشم")
        ),
        Agent(
            id = "orthopedics",
            name = "ارتوپدی",
            title = "متخصص جراحی استخوان",
            iconName = "Footprints",
            colorHex = "#78716C", // text-stone-400
            description = "استخوان و مفاصل",
            capabilities = listOf("شکستگی", "آسیب تاندون")
        ),
        Agent(
            id = "physical_med",
            name = "طب فیزیکی",
            title = "متخصص توانبخشی",
            iconName = "Accessibility",
            colorHex = "#A5B4FC", // text-indigo-300
            description = "توانبخشی فیزیکی",
            capabilities = listOf("فیزیوتراپی", "درمان دردهای مزمن")
        ),
        Agent(
            id = "sports_med",
            name = "طب ورزشی",
            title = "متخصص طب ورزشی",
            iconName = "Dumbbell",
            colorHex = "#22C55E", // text-green-500
            description = "آسیبهای ورزشی",
            capabilities = listOf("رژیم ورزشکاران", "بهبود عملکرد")
        ),
        Agent(
            id = "anesthesia",
            name = "بیهوشی",
            title = "متخصص بیهوشی و ICU",
            iconName = "Syringe",
            colorHex = "#C084FC", // text-purple-300
            description = "کنترل درد و بیهوشی",
            capabilities = listOf("مراقبتهای ویژه", "تسکین درد")
        ),
        Agent(
            id = "nutrition",
            name = "تغذیه",
            title = "دکترای تغذیه",
            iconName = "Apple",
            colorHex = "#F87171", // text-red-400
            description = "رژیمدرمانی",
            capabilities = listOf("کاهش/افزایش وزن", "رژیم درمانی")
        ),
        Agent(
            id = "midwifery",
            name = "مامایی",
            title = "کارشناس ارشد مامایی",
            iconName = "HeartHandshake",
            colorHex = "#F9A8D4", // text-pink-300
            description = "مراقبت بارداری",
            capabilities = listOf("پایش جنین", "زایمان")
        ),
        Agent(
            id = "dentistry",
            name = "دندانپزشکی",
            title = "دکترای دندانپزشکی",
            iconName = "Smile",
            colorHex = "#FFFFFF", // text-white
            description = "سلامت دهان و دندان",
            capabilities = listOf("بیماریهای لثه", "پوسیدگی دندان")
        ),
        Agent(
            id = "oncology",
            name = "خون و سرطان",
            title = "فوقتخصص انکولوژی",
            iconName = "Flame",
            colorHex = "#DC2626", // text-red-600
            description = "سرطان و هماتولوژی",
            capabilities = listOf("شیمیدرمانی", "پاتولوژی")
        )
    )

    fun getAgentById(id: String): Agent? {
        return agents.find { it.id == id }
    }
}
