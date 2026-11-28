package skill.template

import android.content.Context

// Optional user-supplied, licensed font; no commercial binary in the starter.
internal object ArabicTypeface {
    fun resourceId(context: Context): Int =
        context.resources.getIdentifier("the_sans_plain", "font", context.packageName) // technical-literal: protocol-id
}
