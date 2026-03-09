package com.github.wadleeduhwan.favoritelinksplugin.services

import com.intellij.openapi.components.*
import com.intellij.openapi.project.Project
import com.intellij.util.xmlb.annotations.Tag
import com.intellij.util.xmlb.annotations.XCollection

@Service(Service.Level.PROJECT)
@State(name = "FavoriteLinks", storages = [Storage("favoriteLinks.xml")])
class FavoriteLinkService : PersistentStateComponent<FavoriteLinkService.State> {

    private var myState = State()

    class State {
        @XCollection(style = XCollection.Style.v2)
        var links: MutableList<LinkEntry> = mutableListOf()
    }

    @Tag("link")
    data class LinkEntry(
        var name: String = "",
        var url: String = ""
    )

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    fun getLinks(): List<LinkEntry> = myState.links.toList()

    fun addLink(name: String, url: String) {
        myState.links.add(LinkEntry(name, url))
    }

    fun updateLink(index: Int, name: String, url: String) {
        if (index in myState.links.indices) {
            myState.links[index] = LinkEntry(name, url)
        }
    }

    fun removeLink(index: Int) {
        if (index in myState.links.indices) {
            myState.links.removeAt(index)
        }
    }

    companion object {
        fun getInstance(project: Project): FavoriteLinkService =
            project.service<FavoriteLinkService>()
    }
}
