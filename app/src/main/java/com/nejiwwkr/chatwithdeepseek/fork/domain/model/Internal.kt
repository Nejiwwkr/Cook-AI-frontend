package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import android.content.Context
import androidx.annotation.StringRes

data class InternalToolFunction(
    val name: String,
    @StringRes val description: Int,
    val parameters: InternalParameters
)

data class InternalParameters(
    val properties: Map<String, InternalPropertyDetail>,
    val required: List<String>
)


data class InternalPropertyDetail(
    val type: String,
    @StringRes val description: Int,
    val enumCandidates: List<String>? = null,
    val items: IPropertyDetail? = null
)

fun InternalToolFunction.toToolFunction(context: Context): ToolFunction {
    return ToolFunction(name, context.getString(description),parameters.toParameters(context))
}

fun InternalParameters.toParameters(context: Context): Parameters {
    return Parameters("object", properties.mapValues { it.value.toPropertyDetail(context) }, required)
}

fun InternalPropertyDetail.toPropertyDetail(context: Context): PropertyDetail {
    return PropertyDetail(type, context.getString(description), enumCandidates,items?.toPropertyDetail(context))
}

typealias IToolFunction = InternalToolFunction
typealias IParameters = InternalParameters
typealias IPropertyDetail = InternalPropertyDetail