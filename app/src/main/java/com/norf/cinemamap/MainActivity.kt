package com.norf.cinemamap
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.norf.cinemamap.databinding.ActivityMainBinding
import com.norf.cinemamap.data.MockCinemaData
class MainActivity : AppCompatActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  val binding=ActivityMainBinding.inflate(layoutInflater)
  setContentView(binding.root)
  ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v,insets ->
   val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
   v.setPadding(bars.left,bars.top,bars.right,bars.bottom)
   insets
  }
  binding.selectionSheet.background=com.norf.cinemamap.ui.TicketDrawable(
   resources.displayMetrics.density,
   resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
  )
  binding.cinemaMap.render(MockCinemaData.create())
 }
}
