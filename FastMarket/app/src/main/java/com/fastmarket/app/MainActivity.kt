package com.fastmarket.app

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.text.Spanned
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fastmarket.app.databinding.ActivityMainBinding

/** Models sent to/from the PocketBase collections; UI works in demo mode without a server. */
data class Product(val id: String, val title: String, val retail_price: Int, val wholesale_price: Int, val required_invites: Int, val image: String? = null)
data class GroupLock(val id: String, val user_phone: String, val product_id: String, val invite_code: String, val joined_count: Int, val is_unlocked: Boolean)
data class MarketUser(val phone: String, val full_name: String, val referral_code: String, val referred_by: String? = null, val successful_invites: Int = 0, val is_active: Boolean = true)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val product = Product("demo-product", "هدفون بی‌سیم مدل Air Pro", 3_200_000, 2_190_000, 3)
    private var lock = GroupLock("demo-lock", "09120000000", product.id, "FM-7K2P", 2, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.productTitle.text = product.title
        binding.retailPrice.text = "${product.retail_price.toPersianDigits()} تومان".strikeThrough()
        binding.wholesalePrice.text = "${product.wholesale_price.toPersianDigits()} تومان"
        binding.groupProgress.max = product.required_invites
        renderLock()
        binding.shareButton.setOnClickListener { shareInvite() }
    }

    private fun renderLock() {
        val count = lock.joined_count.coerceIn(0, product.required_invites)
        binding.groupProgress.progress = count
        binding.groupProgressText.text = getString(R.string.progress_template, count.toPersianDigits(), product.required_invites.toPersianDigits())
        if (count >= product.required_invites) {
            lock = lock.copy(is_unlocked = true)
            binding.joinHint.text = getString(R.string.unlocked_message)
            binding.shareButton.isEnabled = false
            binding.shareButton.text = "قیمت گروهی فعال شد"
        } else {
            binding.joinHint.text = getString(R.string.join_hint)
        }
    }

    private fun shareInvite() {
        val invite = "https://fastmarket.example/join/${lock.invite_code}"
        val message = getString(R.string.share_text, invite)
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_title))
            putExtra(Intent.EXTRA_TEXT, message)
        }, getString(R.string.share_title)))
        // Demo sync: a successful invite advances the local lock. Replace with POST to PocketBase.
        if (!lock.is_unlocked) {
            lock = lock.copy(joined_count = (lock.joined_count + 1).coerceAtMost(product.required_invites))
            renderLock()
            Toast.makeText(this, if (lock.is_unlocked) getString(R.string.unlocked_message) else getString(R.string.joined_message), Toast.LENGTH_SHORT).show()
        }
    }

    private fun Int.toPersianDigits(): String = toString().map { if (it in '0'..'9') ('۰'.code + (it - '0')).toChar() else it }.joinToString("")
    @Suppress("DEPRECATION")
    private fun String.strikeThrough(): Spanned = Html.fromHtml("<s>$this</s>", Html.FROM_HTML_MODE_LEGACY)
}
