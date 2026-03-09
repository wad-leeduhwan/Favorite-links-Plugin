package com.github.wadleeduhwan.favoritelinksplugin.widget

import com.intellij.icons.AllIcons
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.ui.CollectionListModel
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.intellij.util.Consumer
import com.github.wadleeduhwan.favoritelinksplugin.services.FavoriteLinkService
import com.github.wadleeduhwan.favoritelinksplugin.toolWindow.LinkEditDialog
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.MouseMotionAdapter
import javax.swing.*

class FavoriteLinksWidgetFactory : StatusBarWidgetFactory {
    override fun getId() = WIDGET_ID
    override fun getDisplayName() = "Favorite Links"
    override fun createWidget(project: Project): StatusBarWidget = FavoriteLinksWidget(project)

    companion object {
        const val WIDGET_ID = "FavoriteLinks"
    }
}

private class FavoriteLinksWidget(private val project: Project) : StatusBarWidget, StatusBarWidget.IconPresentation {

    private var statusBar: StatusBar? = null

    override fun ID() = FavoriteLinksWidgetFactory.WIDGET_ID
    override fun getPresentation(): StatusBarWidget.WidgetPresentation = this
    override fun install(statusBar: StatusBar) { this.statusBar = statusBar }
    override fun dispose() {}

    override fun getIcon() = AllIcons.General.Web
    override fun getTooltipText() = "Favorite Links"

    override fun getClickConsumer() = Consumer<MouseEvent> { e -> showPopup(e.component) }

    private fun showPopup(component: Component) {
        val service = FavoriteLinkService.getInstance(project)
        val listModel = CollectionListModel(service.getLinks().toMutableList())
        val list = JBList(listModel)

        var hoveredIndex = -1

        list.emptyText.text = "No links yet"
        list.cellRenderer = object : DefaultListCellRenderer() {
            override fun getListCellRendererComponent(
                jList: JList<*>?, value: Any?, index: Int, isSelected: Boolean, cellHasFocus: Boolean
            ) = super.getListCellRendererComponent(jList, value, index, isSelected, cellHasFocus).also {
                val entry = value as? FavoriteLinkService.LinkEntry
                if (entry != null) {
                    text = "${entry.name}  —  ${entry.url}"
                }
                if (!isSelected && index == hoveredIndex) {
                    background = UIManager.getColor("List.hoverBackground")
                        ?: background.brighter()
                }
                border = BorderFactory.createEmptyBorder(4, 8, 4, 8)
            }
        }

        list.addMouseMotionListener(object : MouseMotionAdapter() {
            override fun mouseMoved(e: MouseEvent) {
                val idx = list.locationToIndex(e.point)
                val newHover = if (idx >= 0 && list.getCellBounds(idx, idx).contains(e.point)) idx else -1
                if (newHover != hoveredIndex) {
                    hoveredIndex = newHover
                    list.repaint()
                }
            }
        })

        list.addMouseListener(object : MouseAdapter() {
            override fun mouseExited(e: MouseEvent) {
                hoveredIndex = -1
                list.repaint()
            }
        })

        val addButton = JButton(AllIcons.General.Add)
        addButton.toolTipText = "Add Link"
        addButton.isBorderPainted = false
        addButton.isContentAreaFilled = false
        addButton.addActionListener {
            val dialog = LinkEditDialog("Add Link")
            if (dialog.showAndGet()) {
                service.addLink(dialog.linkName, dialog.linkUrl)
                listModel.replaceAll(service.getLinks())
            }
        }

        val toolbar = JPanel()
        toolbar.layout = BoxLayout(toolbar, BoxLayout.X_AXIS)
        toolbar.add(Box.createHorizontalGlue())
        toolbar.add(addButton)

        val panel = JPanel(BorderLayout())
        panel.add(toolbar, BorderLayout.NORTH)
        panel.add(JBScrollPane(list), BorderLayout.CENTER)
        panel.preferredSize = Dimension(350, 300)

        val popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(panel, list)
            .setTitle("Favorite Links")
            .setMovable(true)
            .setResizable(true)
            .setRequestFocus(true)
            .createPopup()

        list.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                val idx = list.locationToIndex(e.point)
                if (idx < 0 || !list.getCellBounds(idx, idx).contains(e.point)) return

                if (SwingUtilities.isLeftMouseButton(e)) {
                    val entry = listModel.getElementAt(idx)
                    BrowserUtil.browse(entry.url)
                }
            }

            override fun mousePressed(e: MouseEvent) {
                showContextMenu(e, list, listModel, service)
            }

            override fun mouseReleased(e: MouseEvent) {
                showContextMenu(e, list, listModel, service)
            }
        })

        popup.showUnderneathOf(component)
    }

    private fun showContextMenu(
        e: MouseEvent,
        list: JBList<FavoriteLinkService.LinkEntry>,
        listModel: CollectionListModel<FavoriteLinkService.LinkEntry>,
        service: FavoriteLinkService
    ) {
        if (!e.isPopupTrigger) return
        val idx = list.locationToIndex(e.point)
        if (idx < 0 || !list.getCellBounds(idx, idx).contains(e.point)) return

        list.selectedIndex = idx
        val entry = listModel.getElementAt(idx)

        val menu = JPopupMenu()
        menu.add(JMenuItem("Edit").apply {
            addActionListener {
                val dialog = LinkEditDialog("Edit Link", entry.name, entry.url)
                if (dialog.showAndGet()) {
                    service.updateLink(idx, dialog.linkName, dialog.linkUrl)
                    listModel.replaceAll(service.getLinks())
                }
            }
        })
        menu.add(JMenuItem("Delete").apply {
            addActionListener {
                service.removeLink(idx)
                listModel.replaceAll(service.getLinks())
            }
        })
        menu.show(list, e.x, e.y)
    }
}
