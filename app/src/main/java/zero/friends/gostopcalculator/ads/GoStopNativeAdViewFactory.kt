package zero.friends.gostopcalculator.ads

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import zero.friends.gostopcalculator.R

/**
 * Builds and binds a programmatic `NativeAdView` styled to match GoStopCalculator cards,
 * keeping all native assets as direct Android Views for Active View and click tracking.
 */
internal object GoStopNativeAdViewFactory {
    private class ViewHolder(
        val iconView: ImageView,
        val textColumn: LinearLayout,
        val headlineView: TextView,
        val subtitleView: TextView,
        val ctaView: TextView,
        val adChoicesView: AdChoicesView,
        var boundNativeAd: NativeAd? = null,
    )

    fun create(context: Context): NativeAdView {
        val nativeAdView = NativeAdView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            clipToPadding = false
        }

        val iconView = ImageView(context).apply {
            val size = context.dp(40)
            layoutParams = LinearLayout.LayoutParams(size, size)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FFF5F5"))
                cornerRadius = context.dpFloat(10f)
            }
            clipToOutline = true
            contentDescription = null
        }

        val adBadgeView = TextView(context).apply {
            text = "AD"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#525C68"))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F1F3F5"))
                cornerRadius = context.dpFloat(4f)
            }
            gravity = Gravity.CENTER
            minWidth = context.dp(16)
            minHeight = context.dp(16)
            setPadding(context.dp(5), context.dp(1), context.dp(5), context.dp(1))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                marginEnd = context.dp(6)
            }
        }

        val headlineView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#191F28"))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            addView(adBadgeView)
            addView(headlineView)
        }

        val subtitleView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            setTextColor(Color.parseColor("#525C68"))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                topMargin = context.dp(2)
            }
        }

        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            ).apply {
                marginStart = context.dp(10)
                marginEnd = context.dp(10)
            }
            addView(topRow)
            addView(subtitleView)
        }

        val adChoicesView = AdChoicesView(context).apply {
            val minSize = context.dp(16)
            minimumWidth = minSize
            minimumHeight = minSize
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                bottomMargin = context.dp(4)
            }
        }

        val ctaView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#F04452"))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FFF1F1"))
                setStroke(context.dp(1), Color.parseColor("#FFD6D9"))
                cornerRadius = context.dpFloat(999f)
            }
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            minHeight = context.dp(34)
            maxWidth = context.dp(116)
            setPadding(context.dp(12), context.dp(6), context.dp(12), context.dp(6))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }

        val rightActionColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            addView(adChoicesView)
            addView(ctaView)
        }

        val contentRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            setPadding(context.dp(12), context.dp(8), context.dp(12), context.dp(10))
            addView(iconView)
            addView(textColumn)
            addView(rightActionColumn)
        }

        nativeAdView.addView(contentRow)

        nativeAdView.setTag(
            R.id.gostop_native_ad_view_holder,
            ViewHolder(
                iconView = iconView,
                textColumn = textColumn,
                headlineView = headlineView,
                subtitleView = subtitleView,
                ctaView = ctaView,
                adChoicesView = adChoicesView,
            ),
        )
        return nativeAdView
    }

    fun bind(nativeAdView: NativeAdView, nativeAd: NativeAd) {
        val holder = nativeAdView.getTag(R.id.gostop_native_ad_view_holder) as? ViewHolder ?: return
        if (holder.boundNativeAd === nativeAd) return

        val context = nativeAdView.context
        val iconDrawable = nativeAd.icon?.drawable
        if (iconDrawable != null) {
            holder.iconView.setImageDrawable(iconDrawable)
            holder.iconView.visibility = View.VISIBLE
            nativeAdView.iconView = holder.iconView
            (holder.textColumn.layoutParams as? LinearLayout.LayoutParams)?.marginStart = context.dp(10)
        } else {
            holder.iconView.setImageDrawable(null)
            holder.iconView.visibility = View.GONE
            nativeAdView.iconView = null
            (holder.textColumn.layoutParams as? LinearLayout.LayoutParams)?.marginStart = 0
        }

        holder.headlineView.text = nativeAd.headline.orEmpty()
        nativeAdView.headlineView = holder.headlineView

        val bodyText = nativeAd.body?.takeIf { it.isNotBlank() }
        val advertiserText = nativeAd.advertiser?.takeIf { it.isNotBlank() }
        when {
            bodyText != null -> {
                holder.subtitleView.text = bodyText
                holder.subtitleView.visibility = View.VISIBLE
                nativeAdView.bodyView = holder.subtitleView
                nativeAdView.advertiserView = null
            }
            advertiserText != null -> {
                holder.subtitleView.text = advertiserText
                holder.subtitleView.visibility = View.VISIBLE
                nativeAdView.bodyView = null
                nativeAdView.advertiserView = holder.subtitleView
            }
            else -> {
                holder.subtitleView.text = ""
                holder.subtitleView.visibility = View.GONE
                nativeAdView.bodyView = null
                nativeAdView.advertiserView = null
            }
        }

        val ctaText = nativeAd.callToAction?.takeIf { it.isNotBlank() }
        if (ctaText != null) {
            holder.ctaView.text = ctaText
            holder.ctaView.visibility = View.VISIBLE
            nativeAdView.callToActionView = holder.ctaView
        } else {
            holder.ctaView.text = ""
            holder.ctaView.visibility = View.GONE
            nativeAdView.callToActionView = null
        }

        nativeAdView.adChoicesView = holder.adChoicesView
        nativeAdView.registerNativeAd(nativeAd, null)
        holder.boundNativeAd = nativeAd
    }

    fun release(nativeAdView: NativeAdView) {
        (nativeAdView.getTag(R.id.gostop_native_ad_view_holder) as? ViewHolder)?.boundNativeAd = null
        nativeAdView.setTag(R.id.gostop_native_ad_view_holder, null)
        nativeAdView.destroy()
    }

    private fun Context.dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()

    private fun Context.dpFloat(value: Float): Float =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            resources.displayMetrics,
        )
}
