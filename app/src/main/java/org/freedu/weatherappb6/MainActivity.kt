package org.freedu.weatherappb6

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import org.freedu.weatherappb6.Model.WeatherResponse
import org.freedu.weatherappb6.databinding.ActivityMainBinding
import org.freedu.weatherappb6.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val API_KEY="0681999b4795e012c58a6c45b807b370"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnFetch.setOnClickListener {
            val city=binding.etCity.text.toString().trim()
            // Check if city is empty
            if (city.isEmpty()) {
                Snackbar.make(
                    binding.root,
                    "Please enter a valid city",
                    Snackbar.LENGTH_SHORT
                ).setBackgroundTint(Color.DKGRAY)
                    .setTextColor(Color.WHITE)
                    .show()
                return@setOnClickListener
            }

            hideKeyboard()

            fetchWeather(city)


        }


    }

    private fun fetchWeather(city: String) {
        // Disable button and show fetching state
        binding.btnFetch.isEnabled = false
        binding.btnFetch.text = "Fetching data..."

        val call: Call<WeatherResponse> = ApiClient.apiService.getWeather(city, API_KEY)
        call.enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                // Re-enable button
                binding.btnFetch.isEnabled = true
                binding.btnFetch.text = "Get Weather"

                if (response.isSuccessful) {
                    val data = response.body()
                    if (data != null) {
                        updateUI(data)
                    } else {
                        showSnackbar("No data available for this city")
                    }
                } else {
                    showSnackbar("City not found")
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                // Re-enable button
                binding.btnFetch.isEnabled = true
                binding.btnFetch.text = "Get Weather"

                showSnackbar("Failed to fetch data: ${t.localizedMessage ?: "Unknown error"}")
            }
        })
    }

    @SuppressLint("SetTextI18n")
    private fun updateUI(data: WeatherResponse) {
        val cityName = data.name
        val tempCelsius = data.main.temp
       val condition = if (data.weather.isNotEmpty()) data.weather[0].main else "CLear"
        val description = if (data.weather.isNotEmpty()) data.weather[0].description else "N/A"

        // Update text
        binding.tvCity.text = "City: $cityName"
        binding.tvTemp.text = "Temperature: %.1f°C".format(tempCelsius)
        binding.tvCondition.text = "Condition: $description"
        binding.tvHumidity.text = "Humidity: ${data.main.humidity}%"

        // Update background image based on condition
        val weatherImageRes = when (condition.lowercase()) {
            "clear" -> R.drawable.sunny
            "clouds" -> R.drawable.sunny
            "rain" -> R.drawable.snowy
            "drizzle" -> R.drawable.sunny
            "thunderstorm" -> R.drawable.sunny
            "snow" -> R.drawable.snowy
            else -> R.drawable.sunny
        }

        binding.ivWeatherBg.setImageResource(weatherImageRes)
    }



    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(Color.DKGRAY)
            .setTextColor(Color.WHITE)
            .show()
    }

    @SuppressLint("ServiceCast")
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun enableEdgeToEdge() {
        // Optional: implement edge-to-edge if required
        WindowCompat.setDecorFitsSystemWindows(window, false)
    }
}