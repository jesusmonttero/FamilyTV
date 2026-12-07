package org.familytv.launcher
import org.junit.Assert.*
import org.junit.Test
class MenuModelTest {
    @Test fun defaultsAndFocus() { assertEquals(listOf("orange","netflix","tdt","youtube"),MenuModel.normalize(emptyList())); assertEquals("orange",MenuModel.initial(listOf("youtube","orange"))); assertEquals("youtube",MenuModel.initial(listOf("youtube"))) }
    @Test fun noDuplicatesOrInvalid() { assertEquals(listOf("netflix","orange"),MenuModel.normalize(listOf("netflix","invalid","netflix","orange"))); assertEquals(6,MenuModel.normalize(MenuModel.catalog.map{it.id}).size) }
    @Test fun rowsPreserveOrder() { for(n in 1..6) { val ids=MenuModel.catalog.take(n).map{it.id}; assertEquals(ids,MenuModel.rows(ids).flatten()); assertTrue(MenuModel.rows(ids).all{it.size in 1..3}) } }
    @Test fun approvedColors() { assertEquals("#FFFFFF",MenuModel.catalog.first{it.id=="netflix"}.bg); assertEquals("#E50914",MenuModel.catalog.first{it.id=="netflix"}.fg); assertEquals("#B91C1C",MenuModel.catalog.first{it.id=="youtube"}.bg) }
}
