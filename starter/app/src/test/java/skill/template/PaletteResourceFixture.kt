package skill.template

import androidx.compose.ui.graphics.Color
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

// Read actual resource values for local JVM tests; no hardcoded color values.
internal object PaletteResourceFixture {
    private val values: Map<String, String> by lazy {
        val path = requireNotNull(System.getProperty("palette.resource.file"))
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
        val nodes = root.getElementsByTagName("color")
        (0 until nodes.length).associate { index ->
            val element = nodes.item(index) as Element
            element.getAttribute("name") to element.textContent.trim()
        }
    }
    private val names by lazy {
        R.color::class.java.fields.associate { it.getInt(null) to it.name }
    }
    fun read(id: Int): Color {
        val raw = values.getValue(names.getValue(id)).removePrefix("#")
        require(raw.length == 8)
        return Color(raw.toLong(16))
    }
    val support by lazy { PaletteSupport.resolve(::read) }
    fun palette(value: AppPalette) = value.resolve(::read)
}
