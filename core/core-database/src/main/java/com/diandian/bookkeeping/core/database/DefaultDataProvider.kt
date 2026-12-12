package com.diandian.bookkeeping.core.database

import com.diandian.bookkeeping.core.database.entity.AccountEntity

object DefaultDataProvider {

    data class DefaultSubcategorySeed(
        val name: String,
        val icon: String,
        val sortOrder: Int,
    )

    data class DefaultCategorySeed(
        val name: String,
        val icon: String,
        val type: Int,
        val sortOrder: Int,
        val children: List<DefaultSubcategorySeed> = emptyList(),
    )

    fun getDefaultCategorySeeds(): List<DefaultCategorySeed> = listOf(
        DefaultCategorySeed(
            name = "餐饮",
            icon = "restaurant",
            type = 0,
            sortOrder = 0,
            children = listOf(
                DefaultSubcategorySeed("早餐", "fastfood", 0),
                DefaultSubcategorySeed("午餐", "restaurant", 1),
                DefaultSubcategorySeed("晚餐", "restaurant", 2),
                DefaultSubcategorySeed("咖啡", "local_cafe", 3),
            ),
        ),
        DefaultCategorySeed(
            name = "交通",
            icon = "directions_bus",
            type = 0,
            sortOrder = 1,
            children = listOf(
                DefaultSubcategorySeed("公交", "directions_bus", 0),
                DefaultSubcategorySeed("地铁", "subway", 1),
                DefaultSubcategorySeed("打车", "local_taxi", 2),
                DefaultSubcategorySeed("加油", "local_gas_station", 3),
            ),
        ),
        DefaultCategorySeed(
            name = "购物",
            icon = "shopping_bag",
            type = 0,
            sortOrder = 2,
            children = listOf(
                DefaultSubcategorySeed("日用", "shopping_cart", 0),
                DefaultSubcategorySeed("服饰", "shopping_bag", 1),
                DefaultSubcategorySeed("礼物", "card_giftcard", 2),
                DefaultSubcategorySeed("线上购物", "store", 3),
            ),
        ),
        DefaultCategorySeed(
            name = "娱乐",
            icon = "sports_esports",
            type = 0,
            sortOrder = 3,
            children = listOf(
                DefaultSubcategorySeed("游戏", "sports_esports", 0),
                DefaultSubcategorySeed("电影", "movie", 1),
                DefaultSubcategorySeed("音乐", "music_note", 2),
                DefaultSubcategorySeed("运动", "fitness_center", 3),
            ),
        ),
        DefaultCategorySeed(
            name = "居住",
            icon = "home",
            type = 0,
            sortOrder = 4,
            children = listOf(
                DefaultSubcategorySeed("房租", "home", 0),
                DefaultSubcategorySeed("水电", "water", 1),
                DefaultSubcategorySeed("网络", "wifi", 2),
                DefaultSubcategorySeed("家居", "kitchen", 3),
            ),
        ),
        DefaultCategorySeed(
            name = "医疗",
            icon = "medication",
            type = 0,
            sortOrder = 5,
            children = listOf(
                DefaultSubcategorySeed("门诊", "local_hospital", 0),
                DefaultSubcategorySeed("药品", "medication", 1),
                DefaultSubcategorySeed("体检", "vaccines", 2),
            ),
        ),
        DefaultCategorySeed(
            name = "教育",
            icon = "menu_book",
            type = 0,
            sortOrder = 6,
            children = listOf(
                DefaultSubcategorySeed("书籍", "menu_book", 0),
                DefaultSubcategorySeed("课程", "school", 1),
                DefaultSubcategorySeed("培训", "science", 2),
            ),
        ),
        DefaultCategorySeed(
            name = "通讯",
            icon = "phone_android",
            type = 0,
            sortOrder = 7,
            children = listOf(
                DefaultSubcategorySeed("话费", "phone_android", 0),
                DefaultSubcategorySeed("配件", "phone", 1),
                DefaultSubcategorySeed("软件订阅", "computer", 2),
            ),
        ),
        DefaultCategorySeed(
            name = "工资",
            icon = "payments",
            type = 1,
            sortOrder = 0,
            children = listOf(
                DefaultSubcategorySeed("月薪", "payments", 0),
                DefaultSubcategorySeed("津贴", "work", 1),
                DefaultSubcategorySeed("加班费", "payments", 2),
            ),
        ),
        DefaultCategorySeed(
            name = "奖金",
            icon = "emoji_events",
            type = 1,
            sortOrder = 1,
            children = listOf(
                DefaultSubcategorySeed("绩效", "emoji_events", 0),
                DefaultSubcategorySeed("年终奖", "redeem", 1),
            ),
        ),
        DefaultCategorySeed(
            name = "投资",
            icon = "trending_up",
            type = 1,
            sortOrder = 2,
            children = listOf(
                DefaultSubcategorySeed("股票", "trending_up", 0),
                DefaultSubcategorySeed("基金", "savings", 1),
                DefaultSubcategorySeed("分红", "currency_exchange", 2),
            ),
        ),
        DefaultCategorySeed(
            name = "兼职",
            icon = "business_center",
            type = 1,
            sortOrder = 3,
            children = listOf(
                DefaultSubcategorySeed("外包", "business_center", 0),
                DefaultSubcategorySeed("咨询", "work", 1),
            ),
        ),
        DefaultCategorySeed(
            name = "红包",
            icon = "redeem",
            type = 1,
            sortOrder = 4,
            children = listOf(
                DefaultSubcategorySeed("亲友红包", "redeem", 0),
                DefaultSubcategorySeed("礼金", "card_giftcard", 1),
            ),
        ),
    )

    fun getDefaultAccounts(): List<AccountEntity> = emptyList()
}
