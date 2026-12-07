package com.nexus.learning.domain.mistake

/** Reusable subject-aware mistake labels. They classify the cause, not the student's ability. */
object SubjectMistakeTaxonomy {
    fun categories(subject: String): List<String> = when {
        subject.contains("数学") -> listOf("概念不清", "公式定理误用", "建模设参", "分类讨论遗漏", "运算失误", "条件遗漏", "图像转化", "策略选择", "审题偏差")
        subject.contains("物理") -> listOf("研究对象选择", "受力分析", "过程划分", "物理模型选择", "方程建立", "方向正负", "边界条件", "单位量纲", "图像分析")
        subject.contains("化学") -> listOf("反应原理", "反应条件遗漏", "方程式书写", "氧化还原", "平衡判断", "实验操作", "守恒关系", "离子反应")
        subject.contains("生物") -> listOf("概念混淆", "过程顺序", "结构与功能", "实验变量", "遗传推理", "图表读取", "因果关系", "术语表达")
        subject.contains("语文") -> listOf("审题偏差", "文本依据不足", "结构组织", "术语使用", "要点遗漏", "表达不完整")
        subject.contains("英语") -> listOf("词义辨析", "语法结构", "句法分析", "上下文衔接", "定位偏差", "推断过度", "搭配错误")
        else -> emptyList()
    }
}
