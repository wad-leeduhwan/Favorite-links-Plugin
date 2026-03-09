package com.github.wadleeduhwan.favoritelinksplugin.toolWindow

import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.builder.columns
import javax.swing.JComponent

class LinkEditDialog(
    private val dialogTitle: String,
    initialName: String = "",
    initialUrl: String = ""
) : DialogWrapper(true) {

    private val nameField = JBTextField(initialName)
    private val urlField = JBTextField(initialUrl)

    val linkName: String get() = nameField.text.trim()
    val linkUrl: String get() = urlField.text.trim()

    init {
        title = dialogTitle
        init()
    }

    override fun createCenterPanel(): JComponent = panel {
        row("Name:") {
            cell(nameField).columns(30).focused()
        }
        row("URL:") {
            cell(urlField).columns(30)
        }
    }

    override fun doValidate(): ValidationInfo? {
        if (nameField.text.isBlank()) return ValidationInfo("Name cannot be empty.", nameField)
        if (urlField.text.isBlank()) return ValidationInfo("URL cannot be empty.", urlField)
        return null
    }
}
