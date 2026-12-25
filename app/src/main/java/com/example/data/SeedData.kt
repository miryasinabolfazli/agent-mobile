package com.example.data

object SeedData {
    fun defaultMarketItems(): List<MarketItem> = listOf(
        MarketItem("usd", "دلار آزاد", "USD", "ارز", "تومان", 291700L, 1.24, listOf(286000, 287500, 288900, 290100, 291000, 291700)),
        MarketItem("usdt", "تتر (USDT)", "USDT", "ارز", "تومان", 291200L, 1.15, listOf(285800, 287100, 288200, 289600, 290500, 291200)),
        MarketItem("eur", "یورو", "EUR", "ارز", "تومان", 318400L, 0.92, listOf(314000, 315200, 316100, 317000, 317800, 318400)),
        MarketItem("gbp", "پوند انگلیس", "GBP", "ارز", "تومان", 374500L, 1.05, listOf(369000, 370500, 371800, 372900, 373800, 374500)),
        MarketItem("aed", "درهم امارات", "AED", "ارز", "تومان", 79450L, 1.18, listOf(78100, 78400, 78700, 79000, 79250, 79450)),
        MarketItem("try", "لیر ترکیه", "TRY", "ارز", "تومان", 8250L, -0.35, listOf(8310, 8300, 8290, 8280, 8265, 8250)),
        MarketItem("gold18", "طلای ۱۸ عیار", "G18", "طلا", "تومان", 25680000L, 1.86, listOf(25050000, 25180000, 25300000, 25420000, 25550000, 25680000)),
        MarketItem("gold24", "طلای ۲۴ عیار", "G24", "طلا", "تومان", 34240000L, 1.86, listOf(33400000, 33600000, 33780000, 33950000, 34100000, 34240000)),
        MarketItem("abshode", "مثقال آبشده", "ABSH", "طلا", "تومان", 111250000L, 1.79, listOf(108800000, 109400000, 109900000, 110400000, 110850000, 111250000)),
        MarketItem("emami", "سکه امامی", "EMAMI", "سکه", "تومان", 274500000L, 2.12, listOf(267000000, 268500000, 270100000, 271800000, 273200000, 274500000)),
        MarketItem("bahar", "سکه بهار آزادی", "BAHAR", "سکه", "تومان", 261000000L, 1.65, listOf(255500000, 256800000, 257900000, 259100000, 260200000, 261000000)),
        MarketItem("nim", "نیم‌سکه", "NIM", "سکه", "تومان", 148500000L, 1.45, listOf(145500000, 146200000, 146900000, 147500000, 148000000, 148500000)),
        MarketItem("rob", "ربع‌سکه", "ROB", "سکه", "تومان", 89500000L, 1.32, listOf(87800000, 88200000, 88600000, 88900000, 89200000, 89500000)),
        MarketItem("gerami", "سکه گرمی", "GRM", "سکه", "تومان", 44800000L, 0.95, listOf(44100000, 44250000, 44400000, 44550000, 44700000, 44800000)),
        MarketItem("silver", "نقره ۹۹۹ (گرم)", "XAG", "نقره", "تومان", 365000L, 1.42, listOf(357000, 359000, 360500, 362000, 363800, 365000)),
        MarketItem("ounce", "انس جهانی طلا", "XAU", "جهانی", "دلار", 3637L, 0.94, listOf(3588, 3598, 3609, 3618, 3628, 3637)),
        MarketItem("btc", "بیت‌کوین", "BTC", "کریپتو", "دلار", 96450L, 2.15, listOf(93800, 94400, 95000, 95500, 96000, 96450)),
    )

    fun defaultAlerts(): List<PriceAlert> = listOf(
        PriceAlert("pa1", "usd", "above", 300000L),
        PriceAlert("pa2", "gold18", "above", 26500000L),
    )

    fun defaultTransactions(): List<TransactionItem> = listOf(
        TransactionItem("tx1", "واریز حقوق و پروژه", 45_000_000L, "income", "درآمد", "۱۴۰۵/۱۰/۰۱"),
        TransactionItem("tx2", "خرید خواربار و منزل", 6_800_000L, "expense", "خوراک", "۱۴۰۵/۱۰/۰۳"),
        TransactionItem("tx3", "قبض و اینترنت", 1_450_000L, "expense", "قبوض", "۱۴۰۵/۱۰/۰۴"),
    )

    fun defaultPortfolio(): List<PortfolioItem> = listOf(
        PortfolioItem("pf1", "usd", 350.0),
        PortfolioItem("pf2", "gold18", 6.5),
        PortfolioItem("pf3", "emami", 1.0),
    )

    fun defaultSplitGroups(): List<SplitGroup> = listOf(
        SplitGroup(
            id = "sg1",
            name = "سفر شمال",
            members = listOf("علی", "سارا", "مهدی"),
            expenses = listOf(
                SplitExpense("se1", "اجاره ویلا", 9_000_000L, "علی"),
                SplitExpense("se2", "شام و خرید", 3_000_000L, "سارا"),
            ),
        )
    )

    fun defaultChecks(): List<CheckItem> = listOf(
        CheckItem("ch1", "4051928374651029", "اجاره دفتر", 18_000_000L, "payable", "۱۴۰۵/۱۰/۱۵", "pending", "ملت"),
        CheckItem("ch2", "4059812736459901", "تسویه پروژه وب", 32_000_000L, "receivable", "۱۴۰۵/۱۰/۲۰", "pending", "سامان"),
    )

    fun defaultInstallments(): List<InstallmentItem> = listOf(
        InstallmentItem("in1", "وام خرید کالا", 4_200_000L, 12, 5, "۱۴۰۵/۱۰/۱۸"),
        InstallmentItem("in2", "قسط گوشی موبایل", 3_100_000L, 10, 7, "۱۴۰۵/۱۰/۲۵"),
    )

    fun defaultReminders(): List<ReminderItem> = listOf(
        ReminderItem("rm1", "تمدید بیمه شخص ثالث", "۱۴۰۵/۱۰/۱۲", "۱۰:۰۰", "سالانه", false),
        ReminderItem("rm2", "ارسال گزارش ماهانه", "۱۴۰۵/۱۰/۱۰", "۱۸:۰۰", "ماهانه", false),
    )

    fun defaultInvoices(): List<InvoiceItem> = listOf(
        InvoiceItem(
            id = "inv1",
            number = "۱۴۰۵-۱۰۱",
            customer = "شرکت نوین‌پرداز",
            date = "۱۴۰۵/۱۰/۰۴",
            total = 18_500_000L,
            status = "پرداخت‌شده",
            items = listOf(InvoiceLine("طراحی رابط کاربری", 1, 18_500_000L)),
        )
    )

    fun defaultContacts(): List<ContactItem> = listOf(
        ContactItem("c1", "مهدی کریمی", "کاری", "09123456789", "mahdi@example.com", "@mahdi_k"),
        ContactItem("c2", "سارا احمدی", "شخصی", "09351112233", "sara@example.com", "@sara_a"),
    )

    fun defaultTemplates(): List<MessageTemplate> = listOf(
        MessageTemplate("tpl1", "هماهنگی جلسه", "سلام وقت بخیر، جهت هماهنگی جلسه فردا ساعت ۱۰ صبح پیام دادم."),
        MessageTemplate("tpl2", "ارسال شماره کارت", "سلام و احترام، لطفاً مبلغ را به کارت بلوبانک منتهی به ۴۸۲۱ واریز بفرمایید."),
    )

    fun defaultTasks(): List<TaskItem> = listOf(
        TaskItem("t1", "بررسی نرخ طلا و دلار صبح", "مالی", "بالا", false),
        TaskItem("t2", "مرور اقساط و چک‌های پیش‌رو", "مالی", "متوسط", false),
        TaskItem("t3", "مطالعه ۲۰ دقیقه کتاب", "مطالعه", "پایین", true),
    )

    fun defaultNotes(): List<NoteItem> = listOf(
        NoteItem("n1", "برنامه مالی دی‌ماه", "بخشی از درآمد را به طلای ۱۸ عیار و پس‌انداز اضطراری اختصاص دهم.", true),
    )

    fun defaultHabits(): List<HabitItem> = listOf(
        HabitItem("hb1", "ورزش روزانه (۲۰ دقیقه)", 6, true),
        HabitItem("hb2", "ثبت هزینه‌های روزانه", 12, false),
    )
}
