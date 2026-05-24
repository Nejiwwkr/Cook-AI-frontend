package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.home

import androidx.lifecycle.ViewModel
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.HomeCardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel : ViewModel() {
    private val _recommend = MutableStateFlow(listOf(
        RecipeRecommend(R.drawable.recipe1),
        RecipeRecommend(R.drawable.recipe2),
        RecipeRecommend(R.drawable.recipe3),
        RecipeRecommend(R.drawable.recipe4),
        RecipeRecommend(R.drawable.recipe5),
    ))

    val recommend: StateFlow<List<RecipeRecommend>> = _recommend


    private val _cardList = MutableStateFlow(listOf(
        HomeCardData(
            id = 4,
            title = "清爽沙拉",
            imageUrl = "https://cdn.pixabay.com/photo/2024/05/20/12/59/food-8775158_1280.jpg",
            prepTime = "15分钟",
            cookTime = "0分钟",
            complexity = 1,
            ingredients = listOf(
                "苹果 1个",
                "香蕉 1根",
                "橙子 1个",
                "草莓 6颗",
                "酸奶 200克",
                "蜂蜜 1汤匙",
                "坚果碎 适量"
            ),
            steps = listOf(
                "所有水果洗净，苹果去核切块，香蕉切片，橙子剥瓣，草莓对半切",
                "将水果放入大碗中混合均匀",
                "酸奶和蜂蜜混合调成沙拉酱",
                "将沙拉酱淋在水果上，轻轻拌匀",
                "撒上坚果碎即可享用"
            )
        ),
        HomeCardData(
            id = 2,
            title = "蒜蓉西兰花",
            imageUrl = "https://ts1.tc.mm.bing.net/th/id/R-C.a7e843105440ccf5d6c5502951424c24?rik=XW6G%2fdgX2pgeow&riu=http%3a%2f%2fn.sinaimg.cn%2fsinakd20211106ac%2f533%2fw1280h853%2f20211106%2f6d40-74ee86bf3c6db196f80c58ed5aeed862.jpg&ehk=5IdQyygKluZWTiLr%2f0%2fRyT7dNBXyIT48972IyWprpxs%3d&risl=&pid=ImgRaw&r=0",
            prepTime = "10分钟",
            cookTime = "8分钟",
            complexity = 1,
            ingredients = listOf(
                "西兰花 1颗",
                "大蒜 4瓣",
                "盐 适量",
                "生抽 1汤匙",
                "食用油 适量"
            ),
            steps = listOf(
                "西兰花掰成小朵，用盐水浸泡10分钟后洗净",
                "大蒜剁成蒜末",
                "锅中烧水，水开后放入西兰花焯烫2分钟，捞出沥干",
                "热锅倒油，放入蒜末爆香",
                "加入西兰花快速翻炒，加入盐和生抽调味",
                "翻炒均匀后即可出锅"
            )
        ),
        HomeCardData(
            id = 1,
            title = "经典番茄炒蛋",
            imageUrl = "https://cdn2.egglandsbest.com/assets/images/recipes/_recipeImage/Brianna_Tang_107414744027808_1607009384606_9669353.jpg",
            prepTime = "10分钟",
            cookTime = "15分钟",
            complexity = 2,
            ingredients = listOf(
                "鸡蛋 3个",
                "番茄 2个",
                "葱 1根",
                "盐 适量",
                "糖 1茶匙",
                "食用油 适量"
            ),
            steps = listOf(
                "番茄洗净切块，葱切葱花，鸡蛋打散加少许盐",
                "热锅倒油，倒入蛋液炒至凝固后盛出备用",
                "锅中留底油，放入番茄块炒出汁水，加入糖和盐调味",
                "倒入炒好的鸡蛋，翻炒均匀",
                "撒上葱花即可出锅"
            )
        ),
        HomeCardData(
            id = 3,
            title = "红烧排骨",
            imageUrl = "https://materials.cdn.bcebos.com/images/44504288/f2d97d933272f174e3cabb13329bc33d.jpeg",
            prepTime = "20分钟",
            cookTime = "45分钟",
            complexity = 3,
            ingredients = listOf(
                "排骨 500克",
                "姜 3片",
                "葱 1根",
                "八角 2个",
                "冰糖 20克",
                "料酒 2汤匙",
                "生抽 2汤匙",
                "老抽 1汤匙",
                "盐 适量",
                "食用油 适量"
            ),
            steps = listOf(
                "排骨冷水下锅，加入姜片和料酒焯水，捞出洗净",
                "热锅倒油，放入冰糖小火炒出糖色",
                "倒入排骨翻炒上色",
                "加入葱姜、八角，倒入料酒、生抽、老抽炒香",
                "加入没过排骨的热水，大火烧开后转小火炖煮40分钟",
                "开盖加盐调味，转大火收汁至浓稠",
                "装盘后撒上葱花点缀"
            )
        ),
    ))

    val cardList: StateFlow<List<HomeCardData>> = _cardList

}