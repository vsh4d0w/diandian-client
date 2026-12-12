package com.diandian.bookkeeping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.CurrencyYen
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Subway
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.diandian.bookkeeping.core.ui.R
import java.util.Locale

data class IconOption(
    val name: String,
    val label: String,
)

data class IconGroup(
    val title: String,
    val subtitle: String? = null,
    val icons: List<IconOption>,
)

sealed interface ResolvedIcon {
    data class Vector(val imageVector: ImageVector) : ResolvedIcon

    data class Drawable(@DrawableRes val resId: Int) : ResolvedIcon
}

object IconMapper {

    private const val TEXT_ICON_PREFIX = "text:"

    private data class IconGroupSpec(
        val title: String,
        val subtitle: String? = null,
        val iconNames: List<String>,
    )

    // region — Material Icons fallback（兼容旧数据库记录）
    private val iconMap = mapOf(
        "home" to Icons.Filled.Home,
        "phone" to Icons.Filled.Phone,
        "block" to Icons.Filled.Block,
        "category" to Icons.Filled.Category,
        "redeem" to Icons.Filled.Redeem,
        "emoji_events" to Icons.Filled.EmojiEvents,
        "trending_up" to Icons.AutoMirrored.Filled.TrendingUp,
        "work" to Icons.Filled.Work,
        "payments" to Icons.Filled.Payments,
        "restaurant" to Icons.Filled.Restaurant,
        "fastfood" to Icons.Filled.Fastfood,
        "local_cafe" to Icons.Filled.LocalCafe,
        "local_bar" to Icons.Filled.LocalBar,
        "bakery_dining" to Icons.Filled.BakeryDining,
        "kitchen" to Icons.Filled.Kitchen,
        "directions_bus" to Icons.Filled.DirectionsBus,
        "flight" to Icons.Filled.Flight,
        "subway" to Icons.Filled.Subway,
        "local_taxi" to Icons.Filled.LocalTaxi,
        "directions_bike" to Icons.AutoMirrored.Filled.DirectionsBike,
        "local_gas_station" to Icons.Filled.LocalGasStation,
        "shopping_bag" to Icons.Filled.ShoppingBag,
        "shopping_cart" to Icons.Filled.ShoppingCart,
        "store" to Icons.Filled.Store,
        "card_giftcard" to Icons.Filled.CardGiftcard,
        "water" to Icons.Filled.Water,
        "wifi" to Icons.Filled.Wifi,
        "pets" to Icons.Filled.Pets,
        "child_care" to Icons.Filled.ChildCare,
        "local_hospital" to Icons.Filled.LocalHospital,
        "medication" to Icons.Filled.Medication,
        "vaccines" to Icons.Filled.Vaccines,
        "school" to Icons.Filled.School,
        "menu_book" to Icons.AutoMirrored.Filled.MenuBook,
        "science" to Icons.Filled.Science,
        "computer" to Icons.Filled.Computer,
        "print" to Icons.Filled.Print,
        "business_center" to Icons.Filled.BusinessCenter,
        "sports_esports" to Icons.Filled.SportsEsports,
        "movie" to Icons.Filled.Movie,
        "music_note" to Icons.Filled.MusicNote,
        "sports_basketball" to Icons.Filled.SportsBasketball,
        "fitness_center" to Icons.Filled.FitnessCenter,
        "savings" to Icons.Filled.Savings,
        "currency_exchange" to Icons.Filled.CurrencyExchange,
        "account_balance" to Icons.Filled.AccountBalance,
        "wallet" to Icons.Filled.Wallet,
        "credit_card" to Icons.Filled.CreditCard,
        "account_balance_wallet" to Icons.Filled.AccountBalanceWallet,
        "phone_android" to Icons.Filled.PhoneAndroid,
        "qr_code" to Icons.Filled.QrCode,
        "currency_yen" to Icons.Filled.CurrencyYen,
        "cash_account" to Icons.Filled.CurrencyYen,
        "bank_card" to Icons.Filled.CreditCard,
        "credit_account" to Icons.Filled.CreditCard,
        "medical_insurance" to Icons.Filled.LocalHospital,
        "bus_card" to Icons.Filled.DirectionsBus,
        "campus_card" to Icons.Filled.School,
        "shopping_card" to Icons.Filled.ShoppingCart,
        "stock_investment" to Icons.AutoMirrored.Filled.TrendingUp,
        "fund_investment" to Icons.Filled.Savings,
    )
    // endregion

    // region — 自定义 Drawable 图标（主要图标来源）
    private val drawableIconMap = mapOf(
        // 餐饮
        "chopsticks_fork" to R.drawable.ic_chopsticks_fork1,
        "bread" to R.drawable.ic_bread1,
        "rice" to R.drawable.ic_rice1,
        "noodles" to R.drawable.ic_noodles1,
        "cocktail" to R.drawable.ic_cocktail1,
        "candy" to R.drawable.ic_candy1,
        "croissant" to R.drawable.ic_croissant1,
        "cooking_pot" to R.drawable.ic_cooking_pot1,
        "bottle" to R.drawable.ic_bottle1,

        // 交通
        "bus" to R.drawable.ic_bus1,
        "airplane" to R.drawable.ic_airplane1,
        "subway_train" to R.drawable.ic_subway1,
        "taxi" to R.drawable.ic_taxi1,
        "bike" to R.drawable.ic_bike1,
        "gas_station" to R.drawable.ic_gas_station1,
        "parking" to R.drawable.ic_parking1,
        "car_repair" to R.drawable.ic_repair1,
        "traffic_violation" to R.drawable.ic_break_rules1,
        "road" to R.drawable.ic_road1,

        // 购物
        "shopping" to R.drawable.ic_shopping1,
        "cart" to R.drawable.ic_shopping_cart1,
        "taobao" to R.drawable.ic_taobao1,
        "jd" to R.drawable.ic_jd1,

        // 生活
        "house" to R.drawable.ic_home1,
        "utility_bill" to R.drawable.ic_water_electricity_charge1,
        "travel" to R.drawable.ic_journey1,
        "washing_machine" to R.drawable.ic_washing_machine1,
        "wristwatch" to R.drawable.ic_watch1,
        "baby_bottle" to R.drawable.ic_baby_bottle1,
        "vegetable_basket" to R.drawable.ic_vegetable_basket1,
        "watermelon" to R.drawable.ic_watermelon1,
        "tissue" to R.drawable.ic_tissue1,
        "telephone" to R.drawable.ic_telephone1,
        "wifi_signal" to R.drawable.ic_wifi1,
        "calculator" to R.drawable.ic_calculator1,

        // 医疗
        "hospital" to R.drawable.ic_hospital1,
        "stethoscope" to R.drawable.ic_stethoscope1,
        "first_aid_kit" to R.drawable.ic_first_aid_kit1,
        "ambulance" to R.drawable.ic_ambulance1,
        "cardio" to R.drawable.ic_cardio_electric1,
        "chinese_medicine" to R.drawable.ic_traditional_chinese_medicine1,
        "injection" to R.drawable.ic_needle1,
        "dental" to R.drawable.ic_teeth1,

        // 教育办公
        "book" to R.drawable.ic_book1,
        "textbook" to R.drawable.ic_book2,
        "school_building" to R.drawable.ic_school1,
        "printer" to R.drawable.ic_printer1,
        "folder" to R.drawable.ic_folder1,
        "paint_brush" to R.drawable.ic_brush1,

        // 娱乐运动
        "game_console" to R.drawable.ic_game_console1,
        "gamepad" to R.drawable.ic_game_pad1,
        "cinema" to R.drawable.ic_movie1,
        "music" to R.drawable.ic_music1,
        "microphone" to R.drawable.ic_microphone1,
        "dumbbell" to R.drawable.ic_dumbbell1,
        "fitness" to R.drawable.ic_fitness1,
        "chess" to R.drawable.ic_chess1,

        // 金融
        "cash" to R.drawable.ic_coupon1,
        "debit_card" to R.drawable.ic_bank_card1,
        "credit_card_alt" to R.drawable.ic_bank_card2,
        "bank" to R.drawable.ic_bank1,
        "dollar" to R.drawable.ic_dollar1,
        "money" to R.drawable.ic_money1,
        "salary" to R.drawable.ic_wage1,
        "bonus" to R.drawable.ic_bonus1,
        "interest" to R.drawable.ic_interest1,
        "invest" to R.drawable.ic_invest1,
        "stock" to R.drawable.ic_chart_stock1,
        "fund" to R.drawable.ic_funds1,

        // 社交人情
        "gift" to R.drawable.ic_gift1,
        "gift_alt" to R.drawable.ic_gift2,
        "red_packet" to R.drawable.ic_red_packet1,
        "personal_finance" to R.drawable.ic_user_money1,

        // 服饰美妆
        "lipstick" to R.drawable.ic_lipstick1,
        "glasses" to R.drawable.ic_glasses1,
        "pants" to R.drawable.ic_pants1,
        "shorts" to R.drawable.ic_pants_short1,
        "jacket" to R.drawable.ic_cardigan1,
        "tshirt" to R.drawable.ic_t_shirt1,
        "slippers" to R.drawable.ic_slippers1,
        "cosmetics" to R.drawable.ic_makeups1,

        // 动物
        "dog" to R.drawable.ic_dog1,
        "cat_food" to R.drawable.ic_cat_food1,
        "fish" to R.drawable.ic_fish1,
        "bird" to R.drawable.ic_bird1,
        "panda" to R.drawable.ic_panda1,
        "whale" to R.drawable.ic_whale1,

        // 品牌 / 账户
        "alipay" to R.drawable.ic_alipay1,
        "wechat" to R.drawable.ic_wechat1,
        "huabei" to R.drawable.ic_hua_bei1,
        "zhongguo_bank" to R.drawable.ic_zhongguo_bank1,
        "jianshe_bank" to R.drawable.ic_jianshe_bank1,
        "gongshang_bank" to R.drawable.ic_gongshang_bank1,
        "nongye_bank" to R.drawable.ic_nongye_bank1,
        "zhaoshang_bank" to R.drawable.ic_zhaoshang_bank1,
        "no_account" to R.drawable.ic_bank_card_no1,
        "housing_fund" to R.drawable.ic_first_aid_kit1,

        // 通用
        "no_category" to R.drawable.ic_forbid1,
        "more" to R.drawable.ic_more1,
        "help" to R.drawable.ic_help1,
        "expense_icon" to R.drawable.ic_expenses1,
        "income_icon" to R.drawable.ic_income1,
    )
    // endregion

    // region — 图标中文标签
    private val iconLabels = mapOf(
        // 旧 Material Icons 标签（兼容已有数据）
        "home" to "居家",
        "phone" to "电话",
        "block" to "无类别",
        "category" to "通用",
        "redeem" to "礼物",
        "emoji_events" to "奖励",
        "trending_up" to "增长",
        "work" to "工作",
        "payments" to "收付款",
        "restaurant" to "正餐",
        "fastfood" to "快餐",
        "local_cafe" to "咖啡",
        "local_bar" to "酒水",
        "bakery_dining" to "烘焙",
        "kitchen" to "厨房",
        "directions_bus" to "公交",
        "flight" to "飞机",
        "subway" to "地铁",
        "local_taxi" to "打车",
        "directions_bike" to "骑行",
        "local_gas_station" to "加油",
        "shopping_bag" to "购物",
        "shopping_cart" to "商超",
        "store" to "门店",
        "card_giftcard" to "礼卡",
        "water" to "水电",
        "wifi" to "网络",
        "pets" to "宠物",
        "child_care" to "育儿",
        "local_hospital" to "医院",
        "medication" to "药品",
        "vaccines" to "疫苗",
        "school" to "学习",
        "menu_book" to "书籍",
        "science" to "科研",
        "computer" to "电脑",
        "print" to "打印",
        "business_center" to "办公",
        "sports_esports" to "游戏",
        "movie" to "电影",
        "music_note" to "音乐",
        "sports_basketball" to "运动",
        "fitness_center" to "健身",
        "savings" to "储蓄",
        "currency_exchange" to "换汇",
        "account_balance" to "银行",
        "wallet" to "现金",
        "credit_card" to "银行卡",
        "account_balance_wallet" to "钱包",
        "phone_android" to "手机",
        "qr_code" to "扫码",
        "currency_yen" to "现钞",
        "cash_account" to "现金",
        "bank_card" to "银行卡",
        "credit_account" to "信用卡",
        "medical_insurance" to "医保",
        "bus_card" to "公交卡",
        "campus_card" to "校园卡",
        "shopping_card" to "购物卡",
        "stock_investment" to "股票",
        "fund_investment" to "基金",

        // 新自定义图标标签
        "chopsticks_fork" to "正餐",
        "bread" to "面包",
        "rice" to "米饭",
        "noodles" to "面条",
        "cocktail" to "酒水",
        "candy" to "糖果",
        "croissant" to "烘焙",
        "cooking_pot" to "做饭",
        "bottle" to "饮品",
        "bus" to "公交",
        "airplane" to "飞机",
        "subway_train" to "地铁",
        "taxi" to "打车",
        "bike" to "骑行",
        "gas_station" to "加油",
        "parking" to "停车",
        "car_repair" to "维修",
        "traffic_violation" to "违章",
        "road" to "路费",
        "shopping" to "购物",
        "cart" to "商超",
        "taobao" to "淘宝",
        "jd" to "京东",
        "house" to "居家",
        "utility_bill" to "水电费",
        "travel" to "旅游",
        "washing_machine" to "洗衣",
        "wristwatch" to "手表",
        "baby_bottle" to "育儿",
        "vegetable_basket" to "买菜",
        "watermelon" to "水果",
        "tissue" to "日用品",
        "telephone" to "电话",
        "wifi_signal" to "网络",
        "calculator" to "计算器",
        "hospital" to "医院",
        "stethoscope" to "问诊",
        "first_aid_kit" to "急救",
        "ambulance" to "救护",
        "cardio" to "体检",
        "chinese_medicine" to "中药",
        "injection" to "打针",
        "dental" to "牙科",
        "book" to "书籍",
        "textbook" to "教材",
        "school_building" to "学校",
        "printer" to "打印",
        "folder" to "文档",
        "paint_brush" to "画笔",
        "game_console" to "游戏机",
        "gamepad" to "游戏",
        "cinema" to "电影",
        "music" to "音乐",
        "microphone" to "唱歌",
        "dumbbell" to "健身",
        "fitness" to "锻炼",
        "chess" to "棋牌",
        "cash" to "现金",
        "debit_card" to "储蓄卡",
        "credit_card_alt" to "信用卡",
        "bank" to "银行",
        "dollar" to "外汇",
        "money" to "现钞",
        "salary" to "工资",
        "bonus" to "奖金",
        "interest" to "利息",
        "invest" to "投资",
        "stock" to "股票",
        "fund" to "基金",
        "gift" to "礼物",
        "gift_alt" to "送礼",
        "red_packet" to "红包",
        "personal_finance" to "借贷",
        "lipstick" to "口红",
        "glasses" to "眼镜",
        "pants" to "裤子",
        "shorts" to "短裤",
        "jacket" to "外套",
        "tshirt" to "T恤",
        "slippers" to "拖鞋",
        "cosmetics" to "化妆",
        "dog" to "狗",
        "cat_food" to "猫粮",
        "fish" to "鱼",
        "bird" to "鸟",
        "panda" to "熊猫",
        "whale" to "鲸鱼",
        "alipay" to "支付宝",
        "wechat" to "微信",
        "huabei" to "花呗",
        "zhongguo_bank" to "中国银行",
        "jianshe_bank" to "建设银行",
        "gongshang_bank" to "工商银行",
        "nongye_bank" to "农业银行",
        "zhaoshang_bank" to "招商银行",
        "no_account" to "无账户",
        "housing_fund" to "公积金",
        "no_category" to "无类别",
        "more" to "其他",
        "help" to "帮助",
        "expense_icon" to "支出",
        "income_icon" to "收入",
        "text:花" to "花呗",
        "text:JD" to "白条",
        "text:V" to "会员卡",
        "text:借" to "借入",
    )
    // endregion

    // region — 分类图标分组（新建分类时展示）
    private val categoryGroupSpecs = listOf(
        IconGroupSpec(
            title = "餐饮",
            subtitle = "吃喝、烘焙和厨房相关支出",
            iconNames = listOf("chopsticks_fork", "rice", "noodles", "bread", "croissant", "cooking_pot", "cocktail", "candy", "bottle"),
        ),
        IconGroupSpec(
            title = "交通",
            subtitle = "通勤、出差和出行费用",
            iconNames = listOf("bus", "subway_train", "taxi", "bike", "airplane", "gas_station", "parking", "car_repair", "traffic_violation", "road"),
        ),
        IconGroupSpec(
            title = "购物",
            subtitle = "门店、网购和日常消费",
            iconNames = listOf("shopping", "cart", "taobao", "jd"),
        ),
        IconGroupSpec(
            title = "生活",
            subtitle = "居家、网络、日用和育儿",
            iconNames = listOf("house", "utility_bill", "travel", "telephone", "wifi_signal", "tissue", "vegetable_basket", "watermelon", "baby_bottle", "washing_machine", "calculator", "wristwatch"),
        ),
        IconGroupSpec(
            title = "医疗健康",
            subtitle = "医院、药品和健康检查",
            iconNames = listOf("hospital", "stethoscope", "injection", "dental", "chinese_medicine", "first_aid_kit", "ambulance", "cardio"),
        ),
        IconGroupSpec(
            title = "教育办公",
            subtitle = "学习、教育、文档和办公",
            iconNames = listOf("book", "textbook", "school_building", "printer", "folder", "paint_brush"),
        ),
        IconGroupSpec(
            title = "娱乐运动",
            subtitle = "游戏、影音和体育运动",
            iconNames = listOf("game_console", "gamepad", "cinema", "music", "microphone", "dumbbell", "fitness", "chess"),
        ),
        IconGroupSpec(
            title = "服饰美妆",
            subtitle = "服装、配饰和化妆",
            iconNames = listOf("lipstick", "cosmetics", "glasses", "jacket", "tshirt", "pants", "shorts", "slippers"),
        ),
        IconGroupSpec(
            title = "社交人情",
            subtitle = "礼物、红包和人情往来",
            iconNames = listOf("gift", "gift_alt", "red_packet", "personal_finance"),
        ),
        IconGroupSpec(
            title = "动物宠物",
            subtitle = "宠物和动物相关",
            iconNames = listOf("dog", "cat_food", "fish", "bird", "panda", "whale"),
        ),
        IconGroupSpec(
            title = "金融收入",
            subtitle = "工资、理财和账户相关",
            iconNames = listOf("salary", "bonus", "interest", "invest", "stock", "fund", "money", "dollar", "cash"),
        ),
        IconGroupSpec(
            title = "通用",
            subtitle = "适合默认或兜底分类",
            iconNames = listOf("no_category", "more", "help", "expense_icon", "income_icon"),
        ),
    )
    // endregion

    // region — 账户图标分组
    private val accountGroupSpecs = listOf(
        IconGroupSpec(
            title = "普通账户",
            iconNames = listOf("cash", "debit_card", "alipay", "wechat"),
        ),
        IconGroupSpec(
            title = "信用账户",
            iconNames = listOf("credit_card_alt", "huabei", "text:JD"),
        ),
        IconGroupSpec(
            title = "银行账户",
            iconNames = listOf("zhongguo_bank", "jianshe_bank", "gongshang_bank", "nongye_bank", "zhaoshang_bank", "bank"),
        ),
        IconGroupSpec(
            title = "专用账户",
            iconNames = listOf("housing_fund"),
        ),
        IconGroupSpec(
            title = "充值账户",
            iconNames = listOf("text:V"),
        ),
        IconGroupSpec(
            title = "投资账户",
            iconNames = listOf("stock", "fund"),
        ),
        IconGroupSpec(
            title = "负债账户",
            iconNames = listOf("text:借"),
        ),
    )
    // endregion

    private val fallbackIcon = Icons.Filled.Category

    fun isTextIcon(iconName: String): Boolean = iconName.startsWith(TEXT_ICON_PREFIX)

    fun getTextIconGlyph(iconName: String): String? =
        iconName.removePrefix(TEXT_ICON_PREFIX).takeIf { isTextIcon(iconName) && it.isNotBlank() }

    fun createTextIcon(label: String): String {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return "${TEXT_ICON_PREFIX}?"
        val glyphEnd = trimmed.offsetByCodePoints(0, 1)
        val glyph = trimmed.substring(0, glyphEnd)
        val normalizedGlyph = if (glyph.any { it.isLetter() }) {
            glyph.uppercase(Locale.ROOT)
        } else {
            glyph
        }
        return TEXT_ICON_PREFIX + normalizedGlyph
    }

    fun getResolvedIcon(iconName: String): ResolvedIcon = when {
        drawableIconMap.containsKey(iconName) -> ResolvedIcon.Drawable(drawableIconMap.getValue(iconName))
        else -> ResolvedIcon.Vector(iconMap[iconName] ?: fallbackIcon)
    }

    fun getIcon(iconName: String): ImageVector = iconMap[iconName] ?: fallbackIcon

    fun getIconLabel(iconName: String): String {
        val explicitLabel = iconLabels[iconName]
        return when {
            explicitLabel != null -> explicitLabel
            isTextIcon(iconName) -> "首字图标"
            else -> formatFallbackLabel(iconName)
        }
    }

    fun getAvailableIconNames(): List<String> = drawableIconMap.keys.toList() + iconMap.keys.toList()

    fun getCategoryIconGroups(): List<IconGroup> = resolveGroups(categoryGroupSpecs)

    fun getAccountIconGroups(): List<IconGroup> = resolveGroups(accountGroupSpecs)

    fun getGroupedIcons(): Map<String, List<String>> = getCategoryIconGroups()
        .associate { group -> group.title to group.icons.map(IconOption::name) }

    private fun resolveGroups(specs: List<IconGroupSpec>): List<IconGroup> = specs.map { spec ->
        IconGroup(
            title = spec.title,
            subtitle = spec.subtitle,
            icons = spec.iconNames
                .distinct()
                .map { iconName -> IconOption(iconName, getIconLabel(iconName)) },
        )
    }

    private fun formatFallbackLabel(iconName: String): String = iconName
        .replace('_', ' ')
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { part ->
            part.replaceFirstChar { first ->
                if (first.isLowerCase()) first.titlecase(Locale.ROOT) else first.toString()
            }
        }
}
