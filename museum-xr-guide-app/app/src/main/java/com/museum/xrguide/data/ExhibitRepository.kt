package com.museum.xrguide.data

import com.museum.xrguide.R
import java.util.Locale

class ExhibitRepository {

    private val exhibits: List<Exhibit> = listOf(
        Exhibit(
            id = "tsar_bell",
            title = "Царь-колокол",
            subtitle = "1735 · Московский Кремль",
            location = "Площадь Ивановская",
            tags = listOf("бронза", "1730-е", "монумент"),
            summary = "Самый крупный колокол в мире весом более 200 тонн, отлитый по указу Анны Иоанновны, так и не прозвучал ни разу.",
            facts = listOf(
                "Отлив длился 18 месяцев с четырьмя плавками металла",
                "Фрагмент весом 11 тонн откололся во время пожара 1737 года",
                "Сохранил оттиски орнаментов мастеров Моториных"
            ),
            keywords = setOf("tsar bell", "царь-колокол", "kolokol", "bell", "kremlin", "tsar"),
            audioRes = R.raw.tsar_bell,
            narrationScript = "Перед вами Царь-колокол — рекордный памятник литейного искусства XVIII века. Его создавали мастера Иван и Михаил Моторины, а богато украшенные рельефы рассказывают о триумфах империи."
        ),
        Exhibit(
            id = "faberge_coronation",
            title = "Коронационное яйцо Фаберже",
            subtitle = "1897 · Дом Романовых",
            location = "Оружейная палата",
            tags = listOf("ювелирное искусство", "Фаберже", "эмаль"),
            summary = "Одно из самых сложных императорских яиц, созданное к коронации Николая II и Александры Фёдоровны.",
            facts = listOf(
                "Содержит миниатюрную копию кареты Екатерины II",
                "Украшено жёлтой прозрачной эмалью, имитирующей ткань",
                "Заказано императрицей Марией Фёдоровной"
            ),
            keywords = setOf("faberge", "коронационное яйцо", "egg", "imperial", "романовы"),
            audioRes = null,
            narrationScript = "Коронационное яйцо — вершина мастерства Фаберже. Полупрозрачная эмаль скрывает золотой каркас, а внутри — точная модель торжественной кареты, символизирующей преемственность власти."
        ),
        Exhibit(
            id = "lunokhod",
            title = "Луноход-1",
            subtitle = "1970 · Советская лунная программа",
            location = "ВДНХ, павильон №34",
            tags = listOf("космос", "робототехника", "лаборатория"),
            summary = "Первый в мире планетоход, дистанционно управляемый с Земли и прошедший 10,5 километров по поверхности Луны.",
            facts = listOf(
                "Работал 301 лунный день, превзойдя расчёты втрое",
                "Передал более 20 тысяч панорам",
                "Развивал скорость до 2 км/ч"
            ),
            keywords = setOf("lunokhod", "луноход", "moon rover", "space", "roscosmos"),
            audioRes = null,
            narrationScript = "Луноход-1 стал подвижной лабораторией на Луне. Его шасси с восемью колёсами обеспечивали устойчивость, а панорамы помогали советским инженерам выбирать маршруты в прямом эфире."
        )
    )

    fun findByLabel(label: String): Exhibit? {
        val normalized = label.normalize()
        return exhibits.firstOrNull { exhibit ->
            exhibit.keywords.any { keyword -> keyword.normalize() == normalized || normalized.contains(keyword.normalize()) }
        }
    }

    fun all(): List<Exhibit> = exhibits

    private fun String.normalize(): String =
        trim().lowercase(Locale.ROOT).replace('ё', 'е')
}
