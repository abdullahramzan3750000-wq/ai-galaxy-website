package com.example.ui.navigation

import com.example.domain.model.LegalDocumentType

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val COMPARE = "compare"
    const val PRICING = "pricing"
    const val HUB = "hub"
    const val CATEGORIES = "categories"
    const val ADMIN = "admin"
    const val CONTACT = "contact"
    const val TOOL_DETAIL = "tool_detail/{toolId}"
    const val LEGAL = "legal/{docType}"

    fun toolDetail(toolId: String): String = "tool_detail/$toolId"
    fun legal(type: LegalDocumentType): String = "legal/${type.name}"
}
